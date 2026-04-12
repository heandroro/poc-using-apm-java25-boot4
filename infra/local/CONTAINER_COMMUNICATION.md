# Comunicacao entre containers

Este documento descreve como a comunicacao acontece entre os componentes locais da aplicacao nos tres fluxos suportados:

- Docker Compose
- Kind (Kubernetes em Docker)
- Docker Desktop Kubernetes

## 1. Visao geral

A aplicacao backend (grafica-app) sempre conversa com o PostgreSQL pela rede interna do ambiente.

- No Compose: app -> postgres pelo nome do servico
- No Kubernetes: app -> postgres via Service DNS
- Para acesso externo: Ingress (Kind) ou port-forward (Docker Desktop Kubernetes)

### 1.1 Diagrama do fluxo

```mermaid
flowchart LR
	subgraph Compose
		C1[Cliente]
		C2[grafica-app container]
		C3[postgres container]
		C1 -->|HTTP :8080| C2
		C2 -->|JDBC postgres:5432| C3
	end

	subgraph Kind
		K1[Cliente]
		K2[Ingress NGINX]
		K3[Service grafica-app]
		K4a[Pod grafica-app 1]
		K4b[Pod grafica-app 2]
		K4n[Pod grafica-app n]
		K5[Service postgres]
		K6[Pod postgres]
		K1 -->|Host grafica.local| K2
		K2 --> K3
		K3 --> K4a
		K3 --> K4b
		K3 --> K4n
		K4a -->|JDBC postgres:5432| K5
		K4b -->|JDBC postgres:5432| K5
		K4n -->|JDBC postgres:5432| K5
		K5 --> K6
	end

	subgraph DockerDesktopK8s[Docker Desktop Kubernetes]
		D1[Cliente]
		D2[kubectl port-forward :18080]
		D3[Service grafica-app]
		D4a[Pod grafica-app 1]
		D4b[Pod grafica-app 2]
		D4n[Pod grafica-app n]
		D5[Service postgres]
		D6[Pod postgres]
		D1 -->|HTTP 127.0.0.1:18080| D2 --> D3
		D3 --> D4a
		D3 --> D4b
		D3 --> D4n
		D4a -->|JDBC postgres:5432| D5
		D4b -->|JDBC postgres:5432| D5
		D4n -->|JDBC postgres:5432| D5
		D5 --> D6
	end
```

## 2. Docker Compose

Arquivo base: infra/local/docker-compose.yml

### 2.1 Topologia de rede

Quando o Compose sobe, ele cria automaticamente:

- uma rede bridge dedicada ao projeto
- um container para grafica-app
- um container para postgres

Ambos entram na mesma rede e podem se resolver por nome.

### 2.2 Descoberta de servicos

No Compose, cada servico vira um hostname DNS interno.

- app acessa banco por hostname postgres
- conexao JDBC tipica: jdbc:postgresql://postgres:5432/grafica

### 2.3 Portas

- Host -> app: localhost:8080
- Host -> banco: localhost:5432
- App -> banco (interno): postgres:5432

### 2.4 Fluxo de requisicao

1. Cliente chama http://localhost:8080
2. Requisicao entra no container grafica-app
3. App chama o banco em postgres:5432
4. Resposta volta para o cliente

## 3. Kind (Kubernetes)

Arquivos base em infra/local/kind:

- app.yaml
- postgres.yaml
- ingress.yaml
- namespace.yaml

### 3.1 Topologia de rede

No Kind:

- Pods tem IPs efemeros
- Services fornecem endpoint estavel
- kube-dns resolve nomes de Service

A app nao chama o IP do Pod do banco. Ela chama o Service postgres.

### 3.2 Descoberta de servicos

No namespace grafica-local, estes nomes funcionam:

- postgres
- postgres.grafica-local
- postgres.grafica-local.svc

Na pratica, usa-se o curto: postgres:5432.

### 3.3 Entrada externa

No fluxo Kind, a entrada externa e via Ingress NGINX:

- Host configurado: grafica.local
- Rota para Service grafica-app (porta 80 -> target 8080 no container)

Fluxo externo:

1. Cliente chama grafica.local
2. Ingress NGINX recebe e roteia para Service grafica-app
3. Service encaminha para um Pod grafica-app
4. App consulta postgres via Service postgres

### 3.4 Balanceamento entre replicas

Com replicas > 1 no deployment grafica-app:

- Service grafica-app distribui as chamadas entre Pods prontos
- readinessProbe controla se o Pod entra ou sai do balanceamento

## 4. Docker Desktop Kubernetes

No cluster docker-desktop, a comunicacao interna e igual ao Kind:

- app -> postgres via Service DNS
- pods com IP efemero
- services com endpoint estavel

A diferenca principal e a entrada externa.

### 4.1 Sem Ingress por padrao

Sem instalar ingress-nginx, o acesso externo recomendado e:

- kubectl port-forward svc/grafica-app 18080:80

Fluxo:

1. Cliente chama 127.0.0.1:18080
2. kubectl tunela ate o Service grafica-app
3. Service encaminha para Pod da app
4. App chama postgres via Service postgres

### 4.2 Com Ingress opcional

Se ingress-nginx for instalado no docker-desktop:

- ingress.yaml passa a funcionar igual ao fluxo Kind
- host grafica.local pode ser usado com header Host

## 5. O que pode quebrar a comunicacao

### 5.1 App nao conecta no banco

Sinais:

- readiness da app fica DOWN
- logs com erro de conexao JDBC

Checagens:

1. kubectl get pods -n grafica-local
2. kubectl get svc -n grafica-local
3. kubectl logs -n grafica-local deployment/postgres
4. kubectl logs -n grafica-local deployment/grafica-app

### 5.2 Ingress nao responde no Kind

Sinais:

- curl grafica.local falha

Checagens:

1. entrada em /etc/hosts com 127.0.0.1 grafica.local
2. kubectl get pods -n ingress-nginx
3. kubectl get ingress -n grafica-local

### 5.3 Port-forward falha

Sinais:

- erro service not found ou connection refused

Checagens:

1. contexto correto: kubectl config current-context
2. namespace existe: kubectl get ns
3. service existe: kubectl get svc -n grafica-local

## 6. Comandos uteis para observar a rede

Compose:

- docker compose ps
- docker compose logs grafica-app
- docker compose logs postgres

Kubernetes:

- kubectl get pods,svc,endpoints -n grafica-local
- kubectl describe svc grafica-app -n grafica-local
- kubectl describe svc postgres -n grafica-local
- kubectl get ingress -n grafica-local

k9s:

- abrir com k9s -n grafica-local
- usar :svc para ver services
- usar :pod para ver pods
- usar l para logs
- usar d para describe

## 7. Resumo pratico

- Comunicacao interna app -> banco sempre deve usar nome de Service ou servico, nunca IP de Pod.
- Ingress e ponto de entrada HTTP no Kind.
- Em Docker Desktop Kubernetes, port-forward e a forma mais simples de acesso externo sem instalar Ingress.
- readiness/liveness sao essenciais para manter apenas pods saudaveis no roteamento.
