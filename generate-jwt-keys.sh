#!/bin/bash
# Generates RSA-2048 key pair for JWT signing (RS256).
# Run once: bash generate-jwt-keys.sh >> .env
set -e

openssl genrsa -out /tmp/yoevent_private.pem 2048 2>/dev/null
openssl pkcs8 -topk8 -inform PEM -outform PEM -nocrypt -in /tmp/yoevent_private.pem -out /tmp/yoevent_pkcs8.pem
openssl rsa -in /tmp/yoevent_private.pem -pubout -out /tmp/yoevent_public.pem 2>/dev/null

PRIVATE_KEY=$(grep -v "BEGIN\|END" /tmp/yoevent_pkcs8.pem | tr -d '\n')
PUBLIC_KEY=$(grep -v "BEGIN\|END" /tmp/yoevent_public.pem | tr -d '\n')

echo "JWT_PRIVATE_KEY=${PRIVATE_KEY}"
echo "JWT_PUBLIC_KEY=${PUBLIC_KEY}"

rm -f /tmp/yoevent_private.pem /tmp/yoevent_pkcs8.pem /tmp/yoevent_public.pem

echo "Keys generated and appended to .env" >&2
