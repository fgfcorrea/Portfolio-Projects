#!/bin/bash

set -e

echo "🔍 Verifying test deployment..."

if [ "$BRANCH_NAME" = "main" ]; then
    TEST_PORT=4001
    CONTAINER_NAME="techcycle-api-test"
    echo "Verifying MAIN branch deployment..."
else
    TEST_PORT=4002
    CONTAINER_NAME="techcycle-api-test-feature"
    echo "Verifying FEATURE branch deployment ($BRANCH_NAME)..."
fi

TEST_BASE_URL="http://35.205.57.34:$TEST_PORT"
MAX_RETRIES=60  # Increased retries
RETRY_INTERVAL=5  # Shorter intervals

echo "Testing URL: $TEST_BASE_URL"
echo "Container: $CONTAINER_NAME"

# Function to check container status
check_container_status() {
    gcloud compute ssh teste-deploy-vm --zone=europe-west1-b --command="
        echo '=== Container Status ==='
        sudo docker ps | grep $CONTAINER_NAME || echo 'Container not running'
        echo ''
        echo '=== Container Logs (last 20 lines) ==='
        sudo docker logs $CONTAINER_NAME --tail=20 || echo 'No logs available'
    "
}

# Function to check if service is responding
check_health() {
    curl -f -s --max-time 10 "$TEST_BASE_URL/api/health" > /dev/null
    return $?
}

# Wait for service to be ready
echo "⏳ Waiting for service to be ready..."
for i in $(seq 1 $MAX_RETRIES); do
    if check_health; then
        echo "✅ Service is responding after $((i * RETRY_INTERVAL)) seconds"
        break
    else
        if [ $i -eq 5 ] || [ $i -eq 15 ] || [ $i -eq 30 ]; then
            echo "🔍 Checking container status at attempt $i..."
            check_container_status
        fi
        
        if [ $i -eq $MAX_RETRIES ]; then
            echo "❌ Service failed to respond after $((MAX_RETRIES * RETRY_INTERVAL)) seconds"
            echo "🔍 Final container status check..."
            check_container_status
            exit 1
        fi
        echo "⏳ Attempt $i/$MAX_RETRIES failed, retrying in $RETRY_INTERVAL seconds..."
        sleep $RETRY_INTERVAL
    fi
done

# Quick health test
echo "🏥 Quick health test..."
HEALTH_RESPONSE=$(curl -s "$TEST_BASE_URL/api/health" || echo "FAILED")
echo "Health response: $HEALTH_RESPONSE"

if [ "$HEALTH_RESPONSE" = "OK" ]; then
    echo "✅ Test deployment verification completed successfully!"
    echo "🌐 Test application is ready at: $TEST_BASE_URL"
    if [ "$BRANCH_NAME" != "main" ]; then
        echo "🔗 Branch: $BRANCH_NAME"
        echo "📝 This is a feature branch deployment for testing purposes"
    fi
else
    echo "❌ Health check failed. Response: $HEALTH_RESPONSE"
    exit 1
fi