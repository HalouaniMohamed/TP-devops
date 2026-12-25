#!/usr/bin/env bash
# Checks the running shop from the outside, as a visitor sees it.
#   scripts/smoke-test.sh http://localhost:8010             all services work
#   scripts/smoke-test.sh http://localhost:8010 degraded    stockmanager is stopped
set -euo pipefail

url="${1:-http://localhost:8010}"
mode="${2:-normal}"

case "$mode" in
  normal)   expected='"amountAvailable":5' ;;
  degraded) expected='"amountAvailable":null' ;;
  *) echo "Unknown mode: $mode" >&2; exit 2 ;;
esac

# The services need some seconds to start, so try for 60 seconds before failing.
for _ in $(seq 30); do
  products="$(curl --silent --fail --max-time 5 "$url/products" || true)"
  if [[ "$products" == *'"name":"Widget"'* && "$products" == *"$expected"* ]]; then
    curl --silent --fail --max-time 5 "$url/" | grep "Widget" > /dev/null
    echo "OK ($mode): the shop shows its products"
    exit 0
  fi
  sleep 2
done

echo "FAILED ($mode): $expected not found. Last answer: ${products:-none}" >&2
exit 1
