# Infra Local

## Objetivo

Esta pasta concentra a arquitetura de execucao local do backend em dois modos complementares:

- `docker-compose.yml` para bootstrap rapido de desenvolvimento com PostgreSQL e uma instancia da aplicacao.
- `kind/` para simulacao mais fiel de um ambiente orquestrado com Kubernetes, Ingress NGINX e operacao de replicas via `kubectl scale`.

Documentacao complementar:

- instalacao de dependencias: [PREREQUISITES.md](PREREQUISITES.md)
- operacao Kubernetes e k9s: [KUBERNETES.md](KUBERNETES.md)
- comunicacao entre containers e servicos: [CONTAINER_COMMUNICATION.md](CONTAINER_COMMUNICATION.md)

## Atalhos rapidos

| Quero fazer | Comando |
|---|---|
| Subir stack simples (Compose) | `cd infra/local && docker compose up --build` |
| Subir cluster Kind completo | `cd infra/local/kind && ./bootstrap.sh` |
| Subir no Docker Desktop Kubernetes | `kubectl config use-context docker-desktop && kubectl apply -f infra/local/kind/namespace.yaml && kubectl apply -f infra/local/kind/postgres.yaml && kubectl apply -f infra/local/kind/app.yaml` |
| Ver pods da aplicacao | `kubectl get pods -n grafica-local` |
| Ver services e ingress | `kubectl get svc,ingress -n grafica-local` |
| Escalar app para 3 replicas | `kubectl scale deployment/grafica-app -n grafica-local --replicas=3` |
| Acessar app por port-forward | `kubectl -n grafica-local port-forward svc/grafica-app 18080:80` |
| Validar readiness via port-forward | `curl -fsS http://127.0.0.1:18080/actuator/health/readiness` |
| Limpar apenas Kind | `cd infra/local/kind && ./teardown.sh --kind` |
| Limpar tudo (Kind + Compose + Docker Desktop) | `cd infra/local/kind && ./teardown.sh --all` |

## Quando usar cada fluxo

Use `docker compose` quando o objetivo for:

- validar rapidamente que a aplicacao sobe com PostgreSQL local
- depurar a aplicacao em um fluxo simples
- executar smoke tests HTTP locais sem cluster Kubernetes

Use `kind` quando o objetivo for:

- validar probes de `startup`, `readiness` e `liveness`
- exercitar a aplicacao atras de `Service` e `Ingress`
- testar operacao com multiplas replicas
- aproximar o comportamento do ambiente local ao modelo de execucao orquestrado

Use `Docker Desktop Kubernetes` quando o objetivo for:

- usar o cluster Kubernetes embutido no Docker Desktop, sem necessidade de instalar `kind`
- validar probes e replicas de forma similar ao fluxo Kind
- acessar a aplicacao via `kubectl port-forward` (sem necessidade de Ingress NGINX)

## Arquitetura local

### Compose topology

Topologia:

- `postgres` exposto em `localhost:5432`
- `grafica-app` exposto em `localhost:8080`
- rede interna padrao do Compose para a comunicacao app -> banco

Caracteristicas:

- persistencia do PostgreSQL via volume nomeado `grafica-postgres-data`
- uma instancia da aplicacao por padrao
- healthcheck da aplicacao baseado em `readiness`
- `stop_grace_period` alinhado com o graceful shutdown configurado no Spring Boot

### Kind topology

Topologia:

- cluster local `grafica-local`
- namespace `grafica-local`
- `postgres` rodando dentro do cluster e acessado por DNS interno `postgres:5432`
- `grafica-app` publicada por `Service`
- `Ingress NGINX` expondo a aplicacao em `http://grafica.local`

Caracteristicas:

- foco em operacao de cluster, nao em persistencia local duradoura
- banco com armazenamento efemero via `emptyDir`
- probes separadas de `startup`, `readiness` e `liveness`
- escala operacional via `kubectl scale`

### Docker Desktop Kubernetes topology

Topologia:

- cluster embutido do Docker Desktop (contexto `docker-desktop`)
- namespace `grafica-local`
- `postgres` dentro do cluster com acesso por DNS interno `postgres:5432`
- `grafica-app` publicada por `Service`
- acesso externo via `kubectl port-forward` (Ingress NGINX nao instalado por padrao)

Caracteristicas:

- nao requer instalacao de `kind`, usa o cluster integrado ao Docker Desktop
- banco com armazenamento efemero via `emptyDir`
- probes separadas de `startup`, `readiness` e `liveness`
- sem resolucao de `grafica.local` por padrao; acesso via porta local com `port-forward`

## Pre-requisitos

Guia completo de instalacao para macOS, Linux e Windows: [PREREQUISITES.md](PREREQUISITES.md)

### Compose

- Docker Desktop ativo

### Kind

- Docker Desktop ativo
- `kubectl` instalado
- `kind` instalado
- entrada em `/etc/hosts` apontando `127.0.0.1 grafica.local`

### Docker Desktop Kubernetes

- Docker Desktop ativo com Kubernetes habilitado (`Settings > Kubernetes > Enable Kubernetes`)
- `kubectl` instalado
- contexto ativo: `kubectl config use-context docker-desktop`

## Como funciona o build da imagem

O `Dockerfile` faz build multi-stage do backend com Maven e copia automaticamente o jar gerado para `/app/app.jar`. O fluxo nao depende mais do nome versionado do artefato no `pom.xml`, o que reduz manutencao quando a versao muda.

## Fluxo Docker Compose

Subir ambiente:

```bash
cd infra/local
docker compose up --build
```

Parar mantendo dados do banco:

```bash
cd infra/local
docker compose down
```

Parar removendo tambem o volume do banco:

```bash
cd infra/local
docker compose down -v
```

Validacoes uteis:

```bash
curl http://localhost:8080/actuator/health/readiness
curl http://localhost:8080/actuator/health/liveness
curl http://localhost:8080/api/system/ping
docker compose ps
```

## Fluxo Kind

Subir cluster, buildar a imagem local, carregar no Kind e aplicar manifests:

```bash
cd infra/local/kind
./bootstrap.sh
```

Validacoes uteis:

```bash
kubectl get pods,svc,ingress -n grafica-local
kubectl rollout status deployment/grafica-app -n grafica-local
curl http://grafica.local/actuator/health/startup
curl http://grafica.local/actuator/health/readiness
curl http://grafica.local/api/system/ping
```

Remover cluster e stack:

```bash
cd infra/local/kind

# Remover apenas o cluster Kind
./teardown.sh --kind

# Remover apenas o stack Docker Compose
./teardown.sh --compose

# Remover apenas o namespace Docker Desktop Kubernetes
./teardown.sh --docker-desktop

# Remover tudo (Kind + Compose + Docker Desktop)
./teardown.sh --all
```

## Operacao de replicas no Kind

O manifesto mantem um baseline simples. A escala operacional deve ser feita apos o deploy com `kubectl scale`.

Scale down para uma replica:

```bash
kubectl scale deployment/grafica-app -n grafica-local --replicas=1
kubectl rollout status deployment/grafica-app -n grafica-local
```

Scale up para tres replicas:

```bash
kubectl scale deployment/grafica-app -n grafica-local --replicas=3
kubectl rollout status deployment/grafica-app -n grafica-local
```

Voltar ao baseline do manifesto:

```bash
kubectl scale deployment/grafica-app -n grafica-local --replicas=2
kubectl rollout status deployment/grafica-app -n grafica-local
```

## Probes e acesso

O backend expõe probes de health do Spring Boot:

- `/actuator/health/startup`
- `/actuator/health/readiness`
- `/actuator/health/liveness`

Esses endpoints sao usados diretamente pelo Kind e continuam acessiveis sem autenticacao para suportar verificacoes operacionais.

## Fluxo Docker Desktop Kubernetes

Garanta que o contexto ativo seja `docker-desktop`:

```bash
kubectl config use-context docker-desktop
```

Aplicar namespace e manifests:

```bash
kubectl apply -f infra/local/kind/namespace.yaml
kubectl apply -f infra/local/kind/postgres.yaml
kubectl apply -f infra/local/kind/app.yaml
```

Aguardar pods estarem prontos:

```bash
kubectl rollout status deployment/postgres -n grafica-local
kubectl rollout status deployment/grafica-app -n grafica-local
```

Acessar a aplicacao via port-forward (nao requer Ingress):

```bash
kubectl -n grafica-local port-forward svc/grafica-app 18080:80
```

Em outro terminal, validar:

```bash
curl -fsS http://127.0.0.1:18080/actuator/health/readiness
curl -fsS http://127.0.0.1:18080/actuator/health/liveness
curl -fsS http://127.0.0.1:18080/api/system/ping
```

Operacao de replicas:

```bash
kubectl scale deployment/grafica-app -n grafica-local --replicas=1
kubectl scale deployment/grafica-app -n grafica-local --replicas=3
```

Remover os recursos:

```bash
kubectl delete namespace grafica-local
```

> **Nota**: o manifest de Ingress (`infra/local/kind/ingress.yaml`) pode ser aplicado, mas so funciona com o Ingress NGINX instalado.
> Para instalar o Ingress NGINX no cluster do Docker Desktop:
> ```bash
> kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/controller-v1.12.1/deploy/static/provider/cloud/deploy.yaml
> kubectl wait --namespace ingress-nginx --for=condition=available deployment/ingress-nginx-controller --timeout=180s
> ```
> Apos isso, aplique o ingress e acesse via `curl -H "Host: grafica.local" http://127.0.0.1/...`

## Persistencia e limites conhecidos

### Docker Compose

- o banco persiste no volume nomeado enquanto ele nao for removido
- o fluxo prioriza simplicidade, nao simulacao completa de orquestracao

### Kind

- o banco usa `emptyDir`, entao os dados podem ser perdidos em reinicio do pod ou recriacao do cluster
- o fluxo depende de `grafica.local` resolvendo localmente para `127.0.0.1`
- a escala valida comportamento de replicas no cluster, nao persistencia do banco

### Docker Desktop Kubernetes

- o banco usa `emptyDir`, mesmos limites de persistencia do fluxo Kind
- acesso externo depende de `port-forward`; Ingress NGINX requer instalacao separada
- a imagem da aplicacao deve estar no registry local ou acessivel pelo cluster (use `docker build` antes de aplicar os manifests)

## Limpeza e destruicao

Use o script `teardown.sh` em `infra/local/kind/` para destruir os recursos:

```bash
cd infra/local/kind
./teardown.sh --help
```

**Opcoes disponiveis:**

| Flag | O que faz |
|---|---|
| `--kind` | Deleta o cluster Kind `grafica-local` |
| `--compose` | Para e remove Docker Compose stack (containers, rede e volumes) |
| `--docker-desktop` | Deleta o namespace `grafica-local` do cluster Docker Desktop |
| `--all` | Executa os tres acima simultaneamente |

**Exemplos:**

```bash
# Destruir apenas o Kind
./teardown.sh --kind

# Destruir apenas o Compose
./teardown.sh --compose

# Destruir tudo de uma vez
./teardown.sh --all
```

> **Nota**: O script detecta o `kind` automaticamente no PATH ou em `.tools/kind`, sem necessidade de configuracoes extras.

## Troubleshooting rapido

Compose:

```bash
docker compose ps
docker compose logs grafica-app
docker compose logs postgres
```

Kind:

```bash
kubectl get pods -n grafica-local
kubectl describe pod -n grafica-local -l app=grafica-app
kubectl logs -n grafica-local deployment/grafica-app
kubectl logs -n grafica-local deployment/postgres
```

Docker Desktop Kubernetes:

```bash
kubectl config current-context              # deve retornar docker-desktop
kubectl get pods,svc,ingress -n grafica-local
kubectl describe pod -n grafica-local -l app=grafica-app
kubectl logs -n grafica-local deployment/grafica-app
```

Se `grafica.local` nao responder no fluxo Kind, valide:

- Docker Desktop ativo
- cluster Kind criado
- Ingress NGINX pronto
- entrada correta em `/etc/hosts`

Se o acesso via Ingress nao funcionar no Docker Desktop Kubernetes:

- verifique se o Ingress NGINX esta instalado: `kubectl get pods -n ingress-nginx`
- se nao estiver, use `port-forward` como alternativa imediata
- `kubectl get ingressclass` deve retornar ao menos uma entrada

Se o bootstrap falhar em `kind load docker-image` com erro de snapshotter, o script agora tenta fallback automatico por import direto no containerd do no control-plane.

### Retry rapido

Quando Docker Desktop, Kind ou o bootstrap ficarem instaveis, use este fluxo curto:

```bash
# 1) Limpar Compose antigo e orfaos
cd infra/local
docker compose down --remove-orphans -v

# 2) Subir Compose e validar app
docker compose up --build -d
curl -fsS http://localhost:8080/actuator/health/readiness
curl -fsS http://localhost:8080/api/system/ping

# 3) Bootstrap Kind com binario local (se necessario)
cd kind
PATH="$(cd ../.. && pwd)/.tools:$PATH" ./bootstrap.sh

# 4) Validar ingress do Kind sem depender de DNS local
kubectl get pods,svc,ingress -n grafica-local
curl -fsS -H "Host: grafica.local" http://127.0.0.1/actuator/health/readiness
curl -fsS -H "Host: grafica.local" http://127.0.0.1/api/system/ping
```
