#!/usr/bin/env bash

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/../../.." && pwd)"
CLUSTER_NAME="${KIND_CLUSTER_NAME:-grafica-local}"
NAMESPACE="grafica-local"

DESTROY_KIND=false
DESTROY_COMPOSE=false
DESTROY_DDKUBE=false

usage() {
  echo "Usage: $0 [--kind] [--compose] [--docker-desktop] [--all]"
  echo ""
  echo "  --kind            Remove o cluster Kind e todos os recursos"
  echo "  --compose         Para e remove containers, rede e volume do Docker Compose"
  echo "  --docker-desktop  Remove o namespace grafica-local do cluster docker-desktop"
  echo "  --all             Executa os tres acima"
  echo ""
  echo "Se nenhuma flag for passada, exibe este help."
  exit 0
}

[[ $# -eq 0 ]] && usage

for arg in "$@"; do
  case "${arg}" in
    --kind)           DESTROY_KIND=true ;;
    --compose)        DESTROY_COMPOSE=true ;;
    --docker-desktop) DESTROY_DDKUBE=true ;;
    --all)            DESTROY_KIND=true; DESTROY_COMPOSE=true; DESTROY_DDKUBE=true ;;
    *) echo "Unknown option: ${arg}" >&2; usage ;;
  esac
done

# --- Kind ---
if [[ "${DESTROY_KIND}" == "true" ]]; then
  KIND_CMD=""
  if command -v kind >/dev/null 2>&1; then
    KIND_CMD="kind"
  elif [[ -x "${REPO_ROOT}/.tools/kind" ]]; then
    KIND_CMD="${REPO_ROOT}/.tools/kind"
  else
    echo "WARNING: kind not found, skipping Kind cluster teardown." >&2
  fi

  if [[ -n "${KIND_CMD}" ]]; then
    if "${KIND_CMD}" get clusters | grep -qx "${CLUSTER_NAME}"; then
      echo "Removing Kind cluster: ${CLUSTER_NAME}"
      "${KIND_CMD}" delete cluster --name "${CLUSTER_NAME}"
    else
      echo "Kind cluster '${CLUSTER_NAME}' not found, nothing to remove."
    fi
  fi
fi

# --- Docker Compose ---
if [[ "${DESTROY_COMPOSE}" == "true" ]]; then
  COMPOSE_DIR="${REPO_ROOT}/infra/local"
  if [[ -f "${COMPOSE_DIR}/docker-compose.yml" ]]; then
    echo "Stopping Docker Compose stack (removing containers, network and volumes)..."
    docker compose -f "${COMPOSE_DIR}/docker-compose.yml" down --remove-orphans -v
  else
    echo "docker-compose.yml not found at ${COMPOSE_DIR}, skipping."
  fi
fi

# --- Docker Desktop Kubernetes ---
if [[ "${DESTROY_DDKUBE}" == "true" ]]; then
  if kubectl config get-contexts docker-desktop >/dev/null 2>&1; then
    CURRENT_CTX="$(kubectl config current-context)"
    kubectl config use-context docker-desktop >/dev/null 2>&1 || true
    if kubectl get namespace "${NAMESPACE}" >/dev/null 2>&1; then
      echo "Removing namespace '${NAMESPACE}' from docker-desktop cluster..."
      kubectl delete namespace "${NAMESPACE}"
    else
      echo "Namespace '${NAMESPACE}' not found in docker-desktop, nothing to remove."
    fi
    kubectl config use-context "${CURRENT_CTX}" >/dev/null 2>&1 || true
  else
    echo "Context 'docker-desktop' not available, skipping."
  fi
fi

echo "Done."