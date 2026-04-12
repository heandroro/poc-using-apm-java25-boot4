# Kubernetes local: uso pratico, comandos e k9s

Este guia cobre a operacao do Kubernetes local para este projeto em dois cenarios:

- **Kind** (`kind-grafica-local`): cluster local para simular ambiente orquestrado com Ingress.
- **Docker Desktop Kubernetes** (`docker-desktop`): cluster embutido no Docker Desktop.

Para detalhes de rede e fluxo de chamadas entre app, banco, service e ingress, consulte [CONTAINER_COMMUNICATION.md](CONTAINER_COMMUNICATION.md).

## 0) Cheat sheet rapido

| Quero fazer | Comando |
|---|---|
| Ver contexto atual | `kubectl config current-context` |
| Trocar para Kind | `kubectl config use-context kind-grafica-local` |
| Trocar para Docker Desktop | `kubectl config use-context docker-desktop` |
| Ver recursos da app | `kubectl get pods,svc,ingress -n grafica-local` |
| Ver logs da app | `kubectl logs -n grafica-local deployment/grafica-app` |
| Escalar app para 1 replica | `kubectl scale deployment/grafica-app -n grafica-local --replicas=1` |
| Escalar app para 3 replicas | `kubectl scale deployment/grafica-app -n grafica-local --replicas=3` |
| Port-forward para acessar localmente | `kubectl -n grafica-local port-forward svc/grafica-app 18080:80` |
| Abrir k9s no namespace da app | `k9s -n grafica-local` |
| Limpar tudo | `cd infra/local/kind && ./teardown.sh --all` |

## 1) Conceitos rapidos

- **Contexto**: cluster alvo atual no `kubectl`.
- **Namespace**: agrupamento logico de recursos. Neste projeto: `grafica-local`.
- **Deployment**: define replicas e estrategia de rollout para app e banco.
- **Service**: exposicao interna da aplicacao (`grafica-app`) e banco (`postgres`).
- **Ingress**: roteamento HTTP por host (`grafica.local`) no fluxo Kind.

## 2) Contextos e troca de cluster

Listar contextos:

```bash
kubectl config get-contexts
```

Ver contexto atual:

```bash
kubectl config current-context
```

Trocar para Kind:

```bash
kubectl config use-context kind-grafica-local
```

Trocar para Docker Desktop:

```bash
kubectl config use-context docker-desktop
```

## 3) Fluxo Kind (com Ingress)

Subir cluster e app:

```bash
cd infra/local/kind
./bootstrap.sh
```

O que o bootstrap faz:

1. cria cluster Kind (se nao existir)
2. instala/valida Ingress NGINX
3. builda a imagem `grafica-backend:kind`
4. carrega imagem no node Kind
5. aplica namespace, postgres, app e ingress
6. aguarda rollout completo

Validar recursos:

```bash
kubectl get ns
kubectl get pods,svc,ingress -n grafica-local
kubectl rollout status deployment/grafica-app -n grafica-local
```

Validar endpoints:

```bash
curl -H "Host: grafica.local" http://127.0.0.1/actuator/health/readiness
curl -H "Host: grafica.local" http://127.0.0.1/api/system/ping
```

Se preferir, use host direto (requer `/etc/hosts`):

```bash
curl http://grafica.local/actuator/health/readiness
curl http://grafica.local/api/system/ping
```

## 4) Fluxo Docker Desktop Kubernetes (sem Kind)

Aplicar manifests:

```bash
kubectl config use-context docker-desktop
kubectl apply -f infra/local/kind/namespace.yaml
kubectl apply -f infra/local/kind/postgres.yaml
kubectl apply -f infra/local/kind/app.yaml
```

Validar rollout:

```bash
kubectl rollout status deployment/postgres -n grafica-local
kubectl rollout status deployment/grafica-app -n grafica-local
kubectl get pods,svc -n grafica-local
```

Acesso recomendado (port-forward):

```bash
kubectl -n grafica-local port-forward svc/grafica-app 18080:80
```

Em outro terminal:

```bash
curl -fsS http://127.0.0.1:18080/actuator/health/readiness
curl -fsS http://127.0.0.1:18080/api/system/ping
```

## 5) Comandos kubectl mais usados no dia a dia

Visao geral:

```bash
kubectl get all -n grafica-local
kubectl get events -n grafica-local --sort-by=.lastTimestamp
```

Inspecao detalhada:

```bash
kubectl describe deployment grafica-app -n grafica-local
kubectl describe pod -n grafica-local -l app=grafica-app
kubectl logs -n grafica-local deployment/grafica-app
kubectl logs -n grafica-local deployment/postgres
```

Escalar replicas:

```bash
kubectl scale deployment/grafica-app -n grafica-local --replicas=1
kubectl scale deployment/grafica-app -n grafica-local --replicas=3
kubectl rollout status deployment/grafica-app -n grafica-local
```

Restart controlado da app:

```bash
kubectl rollout restart deployment/grafica-app -n grafica-local
kubectl rollout status deployment/grafica-app -n grafica-local
```

## 6) k9s: operacao visual no terminal

Abrir k9s no namespace do projeto:

```bash
k9s -n grafica-local
```

Abrir k9s no contexto Kind:

```bash
k9s --context kind-grafica-local -n grafica-local
```

Abrir k9s no Docker Desktop:

```bash
k9s --context docker-desktop -n grafica-local
```

Atalhos uteis no k9s:

- `?` mostra ajuda
- `:pod` lista pods
- `:svc` lista services
- `:deploy` lista deployments
- `l` abre logs do recurso selecionado
- `d` abre describe do recurso selecionado
- `p` inicia port-forward do recurso selecionado
- `ctrl-d` deleta recurso selecionado
- `:ctx` troca contexto
- `:ns` troca namespace
- `q` sai do k9s

## 7) Limpeza de recursos

Use o script unico de teardown:

```bash
cd infra/local/kind
./teardown.sh --help
```

Exemplos:

```bash
./teardown.sh --kind
./teardown.sh --compose
./teardown.sh --docker-desktop
./teardown.sh --all
```

## 8) Troubleshooting rapido

Erro de webhook de ingress (`validate.nginx.ingress.kubernetes.io`):

- causa comum: Ingress aplicado antes do admission webhook ficar pronto
- acao: reexecutar `./bootstrap.sh` (o script ja aguarda jobs e endpoint do webhook)

Nao consegue acessar `grafica.local`:

```bash
grep grafica.local /etc/hosts
```

Se nao existir, adicionar:

```bash
echo "127.0.0.1 grafica.local" | sudo tee -a /etc/hosts
```

Port-forward falha com "service not found":

```bash
kubectl get svc -n grafica-local
kubectl get pods -n grafica-local
```

Sem recursos no Docker Desktop:

- confirme o contexto: `kubectl config current-context`
- aplique novamente os manifests no contexto `docker-desktop`
