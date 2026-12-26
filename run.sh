#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_DIR="$ROOT_DIR/backend"
FRONTEND_DIR="$ROOT_DIR/frontend"
DATA_DIR="$BACKEND_DIR/data"

for tool in bash java npm; do
  if ! command -v "$tool" >/dev/null 2>&1; then
    printf 'Erro: %s precisa estar instalado e disponível no PATH.\n' "$tool" >&2
    exit 1
  fi
done

if [[ ! -x "$FRONTEND_DIR/node_modules/.bin/vite" ]]; then
  echo 'Instalando dependências do frontend...'
  npm --prefix "$FRONTEND_DIR" install
fi

mkdir -p "$DATA_DIR"
export APP_AUTH_USERNAME="${APP_AUTH_USERNAME:-admin}"
export APP_AUTH_PASSWORD="${APP_AUTH_PASSWORD:-123}"
export APP_JWT_EXPIRATION_SECONDS="${APP_JWT_EXPIRATION_SECONDS:-3600}"
export SPRING_DATASOURCE_URL="${SPRING_DATASOURCE_URL:-jdbc:h2:file:./data/extintores-runtime}"
export SERVER_ADDRESS=127.0.0.1
if [[ -z "${GRADLE_USER_HOME:-}" ]]; then
  GRADLE_USER_HOME="$BACKEND_DIR/.gradle-review"
  if command -v cygpath >/dev/null 2>&1; then
    GRADLE_USER_HOME="$(cygpath -w "$GRADLE_USER_HOME")"
  fi
  export GRADLE_USER_HOME
fi

if [[ -z "${APP_JWT_SECRET:-}" ]]; then
  if command -v openssl >/dev/null 2>&1; then
    APP_JWT_SECRET="$(openssl rand -base64 32 | tr -d '\r\n')"
  elif [[ -r /dev/urandom ]] && command -v base64 >/dev/null 2>&1; then
    APP_JWT_SECRET="$(head -c 32 /dev/urandom | base64 | tr -d '\r\n')"
  else
    echo 'Erro: defina APP_JWT_SECRET com pelo menos 32 bytes ou instale openssl.' >&2
    exit 1
  fi
fi
export APP_JWT_SECRET

BACKEND_LOG="$DATA_DIR/backend.log"
FRONTEND_LOG="$DATA_DIR/frontend.log"

(
  cd "$BACKEND_DIR"
  bash ./gradlew bootRun --no-daemon
) >"$BACKEND_LOG" 2>&1 &
BACKEND_PID=$!

(
  cd "$FRONTEND_DIR"
  npm run dev -- --host 127.0.0.1
) >"$FRONTEND_LOG" 2>&1 &
FRONTEND_PID=$!

stop_services() {
  trap - INT TERM EXIT
  kill "$FRONTEND_PID" "$BACKEND_PID" 2>/dev/null || true
  wait "$FRONTEND_PID" "$BACKEND_PID" 2>/dev/null || true
}
trap stop_services INT TERM EXIT

echo 'Previx iniciando:'
echo '  Frontend: http://127.0.0.1:5173'
echo '  Backend:  http://127.0.0.1:8080'
echo "  Login local: ${APP_AUTH_USERNAME} (senha configurada pelo ambiente ou padrão de teste)"
echo "Logs: $DATA_DIR/frontend.log e $DATA_DIR/backend.log"
echo 'Pressione Ctrl+C para encerrar os dois serviços.'

set +e
wait -n "$BACKEND_PID" "$FRONTEND_PID"
status=$?
set -e
exit "$status"
