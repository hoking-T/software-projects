#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"

echo "[1/3] 构建前端静态资源"
cd "$ROOT/frontend"
npm ci --registry=https://registry.npmmirror.com
npm run build

echo "[2/3] 构建后端镜像并启动三容器"
cd "$ROOT/deploy"
cp -n "$ROOT/.env.example" "$ROOT/.env" || true
docker compose up -d --build

echo "[3/3] 等待服务就绪"
for i in $(seq 1 30); do
  if curl -fsS http://127.0.0.1:8080/actuator/health >/dev/null 2>&1; then
    echo "后端就绪：http://127.0.0.1:8080/actuator/health"
    echo "前端入口：http://127.0.0.1:${WEB_PORT:-80}"
    echo "OpenAPI 文档：http://127.0.0.1:8080/swagger-ui/index.html"
    exit 0
  fi
  sleep 2
done
echo "后端启动超时，请执行 docker compose logs -f backend 排查" >&2
exit 1
