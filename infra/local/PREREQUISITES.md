# Pre-requisitos para execucao local

Este guia cobre a instalacao de todas as dependencias necessarias para rodar os tres fluxos locais do projeto:

- **Docker Compose** — bootstrap rapido com PostgreSQL
- **Kind** — cluster Kubernetes local com Ingress NGINX
- **Docker Desktop Kubernetes** — cluster embutido no Docker Desktop

---

## Sumario

- [Docker Desktop](#docker-desktop)
- [kubectl](#kubectl)
- [kind](#kind)
- [k9s](#k9s)
- [Maven](#maven)
- [Java 25](#java-25)
- [Entrada no /etc/hosts](#entrada-no-etchosts)
- [Verificacao final](#verificacao-final)

---

## Docker Desktop

Docker Desktop inclui o daemon do Docker e, opcionalmente, um cluster Kubernetes embutido.

### macOS

Baixar e instalar via Homebrew:

```bash
brew install --cask docker
```

Ou baixar o instalador oficial em https://docs.docker.com/desktop/install/mac-install

Apos instalar, abra o Docker Desktop pela primeira vez para concluir a configuracao.

Para habilitar o Kubernetes embutido:

1. Abra Docker Desktop
2. Va em `Settings > Kubernetes`
3. Marque `Enable Kubernetes`
4. Clique em `Apply & Restart`

### Linux

No Linux, instale o Docker Engine diretamente (Docker Desktop tambem esta disponivel, mas o Engine e suficiente para Compose e Kind):

```bash
# Ubuntu / Debian
sudo apt-get update
sudo apt-get install -y ca-certificates curl gnupg

sudo install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg \
  | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg

echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] \
  https://download.docker.com/linux/ubuntu \
  $(. /etc/os-release && echo "$VERSION_CODENAME") stable" \
  | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin
```

Adicionar seu usuario ao grupo `docker` para nao precisar de `sudo`:

```bash
sudo usermod -aG docker "$USER"
newgrp docker
```

Para usar **Docker Desktop Kubernetes no Linux**, instale o Docker Desktop:
https://docs.docker.com/desktop/install/linux-install

### Windows

Baixar e instalar o Docker Desktop para Windows em:
https://docs.docker.com/desktop/install/windows-install

Requisitos:
- Windows 10/11 64-bit (Build 19041 ou superior)
- WSL 2 habilitado (recomendado) ou Hyper-V

Habilitar WSL 2 antes de instalar (se necessario):

```powershell
# PowerShell como administrador
wsl --install
wsl --set-default-version 2
```

Apos instalar o Docker Desktop, habilitar Kubernetes:

1. Abra Docker Desktop
2. Va em `Settings > Kubernetes`
3. Marque `Enable Kubernetes`
4. Clique em `Apply & Restart`

---

## kubectl

Ferramenta de linha de comando para interagir com clusters Kubernetes.

### macOS

```bash
brew install kubectl
```

### Linux

```bash
# Baixar a versao estavel
KUBECTL_VERSION="$(curl -L -s https://dl.k8s.io/release/stable.txt)"
curl -LO "https://dl.k8s.io/release/${KUBECTL_VERSION}/bin/linux/amd64/kubectl"
sudo install -o root -g root -m 0755 kubectl /usr/local/bin/kubectl
rm kubectl
```

Para ARM64 (ex: Raspberry Pi, AWS Graviton):

```bash
KUBECTL_VERSION="$(curl -L -s https://dl.k8s.io/release/stable.txt)"
curl -LO "https://dl.k8s.io/release/${KUBECTL_VERSION}/bin/linux/arm64/kubectl"
sudo install -o root -g root -m 0755 kubectl /usr/local/bin/kubectl
rm kubectl
```

### Windows

Via `winget`:

```powershell
winget install Kubernetes.kubectl
```

Ou via `chocolatey`:

```powershell
choco install kubernetes-cli
```

Verificar instalacao:

```bash
kubectl version --client
```

---

## kind

Kind (Kubernetes IN Docker) cria clusters Kubernetes locais usando containers Docker como nos.

> **Nota**: O script `infra/local/kind/bootstrap.sh` detecta automaticamente o binario `kind` em `.tools/kind` (relativo a raiz do repositorio). Se o `kind` nao estiver no PATH, ele baixa o binario automaticamente. Nao e necessario adicionar ao PATH do sistema se voce usar apenas o bootstrap.

### macOS

```bash
brew install kind
```

Ou instalacao manual (ARM64):

```bash
[ -d .tools ] || mkdir .tools
curl -Lo .tools/kind \
  "https://kind.sigs.k8s.io/dl/v0.23.0/kind-darwin-arm64"
chmod +x .tools/kind
```

Para Intel (amd64):

```bash
[ -d .tools ] || mkdir .tools
curl -Lo .tools/kind \
  "https://kind.sigs.k8s.io/dl/v0.23.0/kind-darwin-amd64"
chmod +x .tools/kind
```

### Linux

```bash
[ -d .tools ] || mkdir .tools
curl -Lo .tools/kind \
  "https://kind.sigs.k8s.io/dl/v0.23.0/kind-linux-amd64"
chmod +x .tools/kind
```

Para ARM64:

```bash
[ -d .tools ] || mkdir .tools
curl -Lo .tools/kind \
  "https://kind.sigs.k8s.io/dl/v0.23.0/kind-linux-arm64"
chmod +x .tools/kind
```

Para instalar no PATH do sistema:

```bash
sudo mv .tools/kind /usr/local/bin/kind
```

### Windows

Via `winget`:

```powershell
winget install Kubernetes.kind
```

Ou via `chocolatey`:

```powershell
choco install kind
```

Ou instalacao manual (WSL 2 — recomendado para este projeto):

```bash
# Dentro do terminal WSL 2
mkdir -p .tools
curl -Lo .tools/kind \
  "https://kind.sigs.k8s.io/dl/v0.23.0/kind-linux-amd64"
chmod +x .tools/kind
```

Verificar instalacao:

```bash
kind version
# ou, se instalado localmente:
.tools/kind version
```

---

## k9s

`k9s` e uma interface de terminal para inspecionar clusters Kubernetes de forma interativa.

### macOS

```bash
brew install k9s
```

### Linux

Via Homebrew Linux:

```bash
brew install k9s
```

Ou instalacao manual:

```bash
K9S_VERSION="v0.50.18"
ARCH="$(uname -m)"
if [ "${ARCH}" = "x86_64" ]; then ARCH="amd64"; fi
if [ "${ARCH}" = "aarch64" ]; then ARCH="arm64"; fi
curl -LO "https://github.com/derailed/k9s/releases/download/${K9S_VERSION}/k9s_Linux_${ARCH}.tar.gz"
tar -xzf "k9s_Linux_${ARCH}.tar.gz"
sudo install -m 0755 k9s /usr/local/bin/k9s
rm -f k9s k9s_Linux_${ARCH}.tar.gz LICENSE README.md
```

### Windows

Via `winget`:

```powershell
winget install derailed.k9s
```

Ou via `chocolatey`:

```powershell
choco install k9s
```

Verificar instalacao:

```bash
k9s version
```

---

## Maven

Maven e necessario para buildar o backend dentro do fluxo Kind e para executar testes localmente.

> O `Dockerfile` do backend usa uma imagem Maven no stage de build, entao para o fluxo Compose e Docker Desktop Kubernetes voce **nao precisa** do Maven instalado localmente. Ele so e necessario para rodar `mvn test` / `mvn verify` diretamente ou para o bootstrap do Kind (que pode buildar via Docker).

### macOS

```bash
brew install maven
```

### Linux

```bash
# Ubuntu / Debian
sudo apt-get update
sudo apt-get install -y maven
```

### Windows

Via `winget`:

```powershell
winget install Apache.Maven
```

Ou via `chocolatey`:

```powershell
choco install maven
```

Verificar instalacao:

```bash
mvn --version
```

---

## Java 25

Necessario para rodar `mvn test` / `mvn verify` localmente. Para apenas subir a aplicacao via Docker, nao e obrigatorio.

### macOS

Via SDKMAN (recomendado — permite gerenciar multiplas versoes):

```bash
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"
sdk install java 25-tem
sdk use java 25-tem
```

Ou via Homebrew:

```bash
brew install --cask temurin@25
```

### Linux

Via SDKMAN (recomendado):

```bash
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"
sdk install java 25-tem
sdk use java 25-tem
```

Ou via APT (Ubuntu):

```bash
sudo apt-get update
sudo apt-get install -y wget apt-transport-https
wget -q -O - https://packages.adoptium.net/artifactory/api/gpg/key/public \
  | sudo gpg --dearmor -o /etc/apt/trusted.gpg.d/adoptium.gpg
echo "deb https://packages.adoptium.net/artifactory/deb \
  $(awk -F= '/^VERSION_CODENAME/{print$2}' /etc/os-release) main" \
  | sudo tee /etc/apt/sources.list.d/adoptium.list
sudo apt-get update
sudo apt-get install -y temurin-25-jdk
```

### Windows

Via `winget`:

```powershell
winget install EclipseAdoptium.Temurin.25.JDK
```

Ou baixar o instalador em: https://adoptium.net/

Verificar instalacao:

```bash
java -version
```

---

## Entrada no /etc/hosts

Necessaria apenas para o fluxo **Kind**, que usa Ingress NGINX com o host `grafica.local`.

### macOS e Linux

```bash
echo "127.0.0.1 grafica.local" | sudo tee -a /etc/hosts
```

Verificar:

```bash
grep grafica.local /etc/hosts
```

### Windows

Abrir o Notepad como administrador e editar o arquivo:

```
C:\Windows\System32\drivers\etc\hosts
```

Adicionar ao final:

```
127.0.0.1 grafica.local
```

Ou via PowerShell como administrador:

```powershell
Add-Content -Path "C:\Windows\System32\drivers\etc\hosts" `
  -Value "127.0.0.1 grafica.local"
```

---

## Verificacao final

Rode o checklist abaixo para confirmar que tudo esta instalado corretamente antes de rodar qualquer fluxo:

```bash
# Docker
docker version

# Docker Compose (plugin)
docker compose version

# kubectl
kubectl version --client

# kind (system)
kind version
# ou, se instalado localmente no repositorio:
.tools/kind version

# k9s
k9s version

# Maven
mvn --version

# Java
java -version

# Hosts (Kind flow)
grep grafica.local /etc/hosts
```

Saidas esperadas (versoes podem variar):

| Ferramenta | Versao minima |
|---|---|
| Docker | 24.x |
| Docker Compose | 2.x (plugin) |
| kubectl | 1.28+ |
| kind | 0.23.0 |
| Maven | 3.9.x |
| Java | 25 |

---

## Proximos passos

Com os pre-requisitos instalados, consulte [infra/local/README.md](README.md) para os fluxos de execucao local.

Para operacao Kubernetes (kubectl, contextos, port-forward, debug e uso do k9s), consulte [KUBERNETES.md](KUBERNETES.md).
