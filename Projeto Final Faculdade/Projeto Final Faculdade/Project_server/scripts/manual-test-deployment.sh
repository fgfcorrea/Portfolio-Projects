#!/bin/bash

echo "🔧 Manual Test Deployment Script"
echo "================================"

TEST_BASE_URL="http://35.205.57.34:4001"

echo "1. Testing health endpoint..."
curl -v "$TEST_BASE_URL/api/health"
echo -e "\n"

echo "2. Testing search endpoint..."
curl -v "$TEST_BASE_URL/api/search?query=smartphone"
echo -e "\n"

echo "3. Testing product catalog..."
curl -v "$TEST_BASE_URL/api/getAllProductsInCatalogue" | head -c 200
echo -e "\n..."

echo "4. Testing registration validation..."
curl -X POST "$TEST_BASE_URL/api/register" \
  -H "Content-Type: application/json" \
  -d '{}' \
  -v
echo -e "\n"

echo "5. Container status check..."
gcloud compute ssh teste-deploy-vm --zone=europe-west1-b --command="
  echo 'Container status:'
  sudo docker ps | grep techcycle-api-test
  echo ''
  echo 'Container logs (last 10 lines):'
  sudo docker logs techcycle-api-test --tail=10
"

echo "✅ Manual testing completed!"