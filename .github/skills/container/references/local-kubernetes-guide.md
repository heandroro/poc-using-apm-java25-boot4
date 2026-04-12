# Operacao local: Docker Desktop Kubernetes e Kind

Guia objetivo para executar, validar e desmontar ambiente local Kubernetes.

## 1) Contextos

Listar contextos:

```bash
kubectl config get-contexts
```

Trocar para Docker Desktop:

```bash
kubectl config use-context docker-desktop
```

Trocar para Kind:

```bash
kubectl config use-context kind-grafica-local
```

## 2) Docker Desktop Kubernetes

Aplicar manifests do projeto:

```bash
kubectl config use-context docker-desktop
kubectl apply -f infra/local/kind/namespace.yaml
kubectl apply -f infra/local/kind/postgres.yaml
kubectl apply -f infra/local/kind/app.yaml
```

Aguardar rollout:

```bash
kubectl rollout status deployment/postgres -n grafica-local
kubectl rollout status deployment/grafica-app -n grafica-local
```

Acesso externo recomendado (sem ingress):

```bash
kubectl -n grafica-local port-forward svc/grafica-app 18080:80
```

Validar em outro terminal:

```bash
curl -fsS http://127.0.0.1:18080/actuator/health/readiness
curl -fsS http://127.0.0.1:18080/api/system/ping
```

## 3) Kind

Subir ambiente completo:

```bash
cd infra/local/kind
./bootstrap.sh
```

Validar recursos:

```bash
kubectl get pods,svc,ingress -n grafica-local
kubectl rollout status deployment/grafica-app -n grafica-local
```

Acesso externo via Ingress:

```bash
curl -H "Host: grafica.local" http://127.0.0.1/actuator/health/readiness
curl -H "Host: grafica.local" http://127.0.0.1/api/system/ping
```

## 4) Escala e observabilidade

Escalar app:

```bash
kubectl scale deployment/grafica-app -n grafica-local --replicas=1
kubectl scale deployment/grafica-app -n grafica-local --replicas=3
```

Logs:

```bash
kubectl logs -n grafica-local deployment/grafica-app
kubectl logs -n grafica-local deployment/postgres
```

## 5) Limpeza

Script recomendado:

```bash
cd infra/local/kind
./teardown.sh --help
```

Exemplos:

```bash
./teardown.sh --kind
./teardown.sh --docker-desktop
./teardown.sh --all
```

## 6) Erros comuns

Webhook de ingress falhando no bootstrap:

- Reexecutar `./bootstrap.sh` (o script aguarda admission webhook).

Sem recursos no cluster esperado:

- Verificar contexto atual com `kubectl config current-context`.

Falha de acesso por `grafica.local`:

- Confirmar entrada em `/etc/hosts`: `127.0.0.1 grafica.local`.
