#!/bin/bash
set -euo pipefail

STACK_NAME="arka-core"
TEMPLATE_FILE="/opt/code/localstack/cloudformation/arka-core.yaml"
REGION="${AWS_DEFAULT_REGION:-us-east-1}"

echo "[localstack-init] Deploying ${STACK_NAME} from ${TEMPLATE_FILE}"
awslocal --region "${REGION}" cloudformation deploy \
  --stack-name "${STACK_NAME}" \
  --template-file "${TEMPLATE_FILE}"

echo "[localstack-init] Resources available:"
awslocal --region "${REGION}" s3api list-buckets
awslocal --region "${REGION}" secretsmanager list-secrets
