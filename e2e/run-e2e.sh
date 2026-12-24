#!/usr/bin/env bash
set -euo pipefail

IMAGE="$1"
NAME="shout-e2e"
BASE="http://localhost:8080"

cleanup() {
  docker logs "$NAME" > e2e-container.log 2>&1 || true
  docker rm -f "$NAME" > /dev/null 2>&1 || true
}
trap cleanup EXIT

docker run -d --name "$NAME" -p 8080:8080 "$IMAGE"

for i in $(seq 1 30); do
  curl -fs "$BASE/health" > /dev/null && break
  sleep 1
done

echo "== health"
curl -fs "$BASE/health" | grep -q '"status":"UP"'

echo "== ui page"
curl -fs "$BASE/" | grep -q '<form'

echo "== shout hello"
RESPONSE=$(curl -fs "$BASE/api/shout?word=hello")
echo "$RESPONSE" | grep -q '"text":"HELLOHELLOHELLO"'
COUNT=$(echo "$RESPONSE" | grep -o '"letter"' | wc -l)
[ "$COUNT" -eq 15 ]

echo "== invalid input"
CODE=$(curl -s -o /dev/null -w '%{http_code}' "$BASE/api/shout?word=123")
[ "$CODE" = "400" ]

echo "E2E passed"