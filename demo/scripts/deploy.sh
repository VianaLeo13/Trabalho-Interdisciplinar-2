#!/usr/bin/env bash
# -----------------------------------------------------------------------------
# Implanta (ou atualiza) a Elite Construções a partir da imagem publicada no
# GitHub Container Registry pelo pipeline.
#
#   ./scripts/deploy.sh                 # última versão (latest)
#   ./scripts/deploy.sh 1.0.0-b7        # versão específica (também serve de rollback)
#
# Requisitos: Docker com o plugin compose. Executar na pasta demo/ (onde está o
# docker-compose.yml) ou informar COMPOSE_FILE.
# -----------------------------------------------------------------------------
set -euo pipefail

VERSAO="${1:-latest}"
IMAGEM_BASE="ghcr.io/paulooassis/trabalho-interdisciplinar-2"
URL_HEALTH="${URL_HEALTH:-http://localhost:8080/actuator/health}"
COMPOSE_FILE="${COMPOSE_FILE:-$(dirname "$0")/../docker-compose.yml}"

export APP_IMAGE="${IMAGEM_BASE}:${VERSAO}"
echo ">> Implantando ${APP_IMAGE}"

docker compose -f "$COMPOSE_FILE" pull app
docker compose -f "$COMPOSE_FILE" up -d

echo ">> Aguardando o sistema ficar saudável em ${URL_HEALTH}"
for tentativa in $(seq 1 60); do
  if curl -fsS "$URL_HEALTH" 2>/dev/null | grep -q '"status":"UP"'; then
    echo ">> Implantação concluída: ${APP_IMAGE} está UP (tentativa ${tentativa})"
    curl -fsS "${URL_HEALTH%/health}/info" || true
    echo
    exit 0
  fi
  sleep 5
done

echo "!! O sistema não ficou saudável a tempo. Últimos logs:" >&2
docker compose -f "$COMPOSE_FILE" logs app --tail 100 >&2
exit 1
