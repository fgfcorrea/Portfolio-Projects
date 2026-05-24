#!/bin/bash

set -e

echo "🧪 Testing deployment locally with Docker..."

# Configuration
PROJECT_ID="asymmetric-rite-454214-n4"
IMAGE_NAME="techcycle-api"

# Build image locally
echo "📦 Building Docker image locally..."
docker build -t $IMAGE_NAME:local-test .

# Stop any existing test container
echo "🧹 Cleaning up existing containers..."
docker stop techcycle-local-test || true
docker rm techcycle-local-test || true

# Run container locally
echo "🚀 Starting container locally..."
docker run -d \
  --name techcycle-local-test \
  -p 4002:4000 \
  -e NODE_ENV=production \
  -e MONGODB_URI='mongodb://localhost:27017/techcycle_test' \
  -e JWT_SECRET='test-secret' \
  $IMAGE_NAME:local-test

# Wait for container to start
echo "⏳ Waiting for container to start..."
sleep 10

# Test health endpoint
echo "🏥 Testing health endpoint..."
for i in {1..10}; do
    if curl -f -s "http://localhost:4002/api/health" > /dev/null; then
        echo "✅ Local deployment test passed!"
        echo "🌐 Local app running at: http://localhost:4002"
        echo "🏥 Health check: http://localhost:4002/api/health"
        break
    else
        echo "⏳ Attempt $i/10 failed, retrying..."
        sleep 5
    fi
    
    if [ $i -eq 10 ]; then
        echo "❌ Local deployment test failed"
        docker logs techcycle-local-test
        exit 1
    fi
done

echo "🧹 Cleaning up..."
docker stop techcycle-local-test
docker rm techcycle-local-test

echo "✅ Local deployment test completed successfully!"