#!/usr/bin/env bash

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/../../.." && pwd)"
CLUSTER_NAME="${KIND_CLUSTER_NAME:-grafica-local}"
IMAGE_NAME="${GRAFICA_IMAGE_NAME:-grafica-backend:kind}"
NAMESPACE="grafica-local"
INGRESS_HOST="${GRAFICA_INGRESS_HOST:-grafica.local}"
INGRESS_MANIFEST="https://raw.githubusercontent.com/kubernetes/ingress-nginx/controller-v1.12.1/deploy/static/provider/kind/deploy.yaml"

require_command() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "Missing required command: $1" >&2
    exit 1
  fi
}

require_command docker
require_command kubectl

detect_or_install_kind() {
  if command -v kind >/dev/null 2>&1; then
    KIND_CMD="kind"
    return
  fi
  local tools_dir="${REPO_ROOT}/.tools"
  local kind_bin="${tools_dir}/kind"
  if [[ -x "${kind_bin}" ]]; then
    KIND_CMD="${kind_bin}"
    return
  fi
  echo "kind not found in PATH or .tools/. Downloading to ${kind_bin}..." >&2
  mkdir -p "${tools_dir}"
  local os arch
  os="$(uname -s | tr '[:upper:]' '[:lower:]')"
  arch="$(uname -m)"
  case "${arch}" in
    x86_64)        arch="amd64" ;;
    aarch64|arm64) arch="arm64" ;;
    *) echo "Unsupported architecture: ${arch}" >&2; exit 1 ;;
  esac
  curl -fsSL -o "${kind_bin}" \
    "https://kind.sigs.k8s.io/dl/v0.23.0/kind-${os}-${arch}"
  chmod +x "${kind_bin}"
  KIND_CMD="${kind_bin}"
}
detect_or_install_kind

load_image_into_kind() {
  local node_name
  node_name="${CLUSTER_NAME}-control-plane"

  if "${KIND_CMD}" load docker-image "${IMAGE_NAME}" --name "${CLUSTER_NAME}"; then
    return
  fi

  echo "kind load docker-image failed, trying direct containerd import on ${node_name}..." >&2

  if ! docker ps --format '{{.Names}}' | grep -qx "${node_name}"; then
    echo "Kind node container not found: ${node_name}" >&2
    exit 1
  fi

  docker save "${IMAGE_NAME}" | docker exec -i "${node_name}" ctr -n k8s.io images import -
}

if ! grep -q "${INGRESS_HOST}" /etc/hosts 2>/dev/null; then
  echo "WARNING: '${INGRESS_HOST}' not found in /etc/hosts." >&2
  echo "  Add it with: echo '127.0.0.1 ${INGRESS_HOST}' | sudo tee -a /etc/hosts" >&2
fi

if ! "${KIND_CMD}" get clusters | grep -qx "${CLUSTER_NAME}"; then
  "${KIND_CMD}" create cluster --name "${CLUSTER_NAME}" --config "${SCRIPT_DIR}/kind-config.yaml"
fi

kubectl config use-context "kind-${CLUSTER_NAME}" >/dev/null
kubectl apply -f "${INGRESS_MANIFEST}"
kubectl wait --namespace ingress-nginx --for=condition=available deployment/ingress-nginx-controller --timeout=180s
kubectl wait --namespace ingress-nginx --for=condition=complete job/ingress-nginx-admission-create --timeout=180s
kubectl wait --namespace ingress-nginx --for=condition=complete job/ingress-nginx-admission-patch --timeout=180s

# Avoid transient webhook "connection refused" when ingress is created too early.
for _ in {1..30}; do
  if kubectl get endpoints ingress-nginx-controller-admission -n ingress-nginx \
    -o jsonpath='{.subsets[0].addresses[0].ip}' 2>/dev/null | grep -q .; then
    break
  fi
  sleep 2
done

pushd "${REPO_ROOT}/backend" >/dev/null
docker build -t "${IMAGE_NAME}" .
popd >/dev/null

load_image_into_kind

kubectl apply -f "${SCRIPT_DIR}/namespace.yaml"
kubectl apply -f "${SCRIPT_DIR}/postgres.yaml"
kubectl wait --namespace "${NAMESPACE}" --for=condition=available deployment/postgres --timeout=180s
kubectl wait --namespace "${NAMESPACE}" --for=condition=ready pod -l app=postgres --timeout=180s
kubectl apply -f "${SCRIPT_DIR}/app.yaml"
kubectl apply -f "${SCRIPT_DIR}/ingress.yaml"
kubectl rollout status deployment/grafica-app --namespace "${NAMESPACE}" --timeout=180s

echo
echo "Cluster ready. If needed, add this hosts entry locally:"
echo "127.0.0.1 ${INGRESS_HOST}"
echo
echo "Validate with:"
echo "  kubectl get pods -n ${NAMESPACE}"
echo "  kubectl get svc,ingress -n ${NAMESPACE}"
echo "  curl http://${INGRESS_HOST}/actuator/health/readiness"
echo "  curl http://${INGRESS_HOST}/api/system/ping"
echo
echo "Manual scaling examples:"
echo "  kubectl scale deployment/grafica-app -n ${NAMESPACE} --replicas=1"
echo "  kubectl scale deployment/grafica-app -n ${NAMESPACE} --replicas=3"