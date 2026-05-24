#!/bin/bash

set -e

echo "🧪 Deploying to test environment..."

# Configuration
PROJECT_ID="asymmetric-rite-454214-n4"
IMAGE_NAME="techcycle-api"
TEST_ZONE="europe-west1-b"
TEST_INSTANCE="teste-deploy-vm"

# Determine container name and image tag based on branch
if [ "$BRANCH_NAME" = "main" ]; then
    CONTAINER_NAME="techcycle-api-test"
    IMAGE_TAG="test-latest"
    PORT=4001
    echo "📦 Deploying MAIN branch to test environment..."
else
    CONTAINER_NAME="techcycle-api-test-feature"
    IMAGE_TAG="test-feature-latest"
    PORT=4002
    echo "📦 Deploying FEATURE branch ($BRANCH_NAME) to test environment..."
fi

echo "Container: $CONTAINER_NAME"
echo "Image: gcr.io/$PROJECT_ID/$IMAGE_NAME:$IMAGE_TAG"
echo "Port: $PORT"

# Deploy to test VM
gcloud compute ssh $TEST_INSTANCE --zone=$TEST_ZONE --command="
  echo '🔐 Configuring Docker authentication...'
  gcloud auth configure-docker --quiet
  
  echo '🛑 Stopping existing container...'
  sudo docker stop $CONTAINER_NAME || true
  sudo docker rm $CONTAINER_NAME || true
  
  echo '🧹 Cleaning up old images...'
  sudo docker image prune -f || true
  
  echo '📥 Pulling latest image...'
  sudo -E docker pull gcr.io/$PROJECT_ID/$IMAGE_NAME:$IMAGE_TAG
  
  echo '🚀 Starting new container...'
  sudo docker run -d \
    --name $CONTAINER_NAME \
    --restart unless-stopped \
    -p $PORT:4000 \
    -e NODE_ENV=production \
    -e MONGODB_URI='$MONGODB_URI_PROD' \
    -e JWT_SECRET='$JWT_SECRET' \
    -e PAYPAL_CLIENT_ID='$PAYPAL_CLIENT_ID' \
    -e PAYPAL_CLIENT_SECRET='$PAYPAL_CLIENT_SECRET' \
    -e RESEND_API_KEY='$RESEND_API_KEY' \
    -e PORT=4000 \
    gcr.io/$PROJECT_ID/$IMAGE_NAME:$IMAGE_TAG
  
  echo 'Container started successfully!'
  echo 'Waiting for container to be ready...'
  sleep 20
  
  echo '📊 Container status:'
  sudo docker ps | grep $CONTAINER_NAME || echo 'Container not found in running state'
  
  echo '📋 Recent container logs:'
  sudo docker logs $CONTAINER_NAME --tail=30 || echo 'No logs available yet'
  
  echo '🔍 Testing local connectivity (wait a bit more)...'
  sleep 10
  curl -f http://localhost:$PORT/api/health || echo 'Local health check failed - app might still be starting'
  
  echo '🌐 Testing external connectivity...'
  curl -f http://35.205.57.34:$PORT/api/health || echo 'External health check failed - firewall or app issue'
"

if [ "$BRANCH_NAME" = "main" ]; then
    echo "✅ Main branch test deployment completed!"
    echo "🌐 Test application available at: http://35.205.57.34:4001"
    echo "🏥 Test health check: http://35.205.57.34:4001/api/health"
else
    echo "✅ Feature branch test deployment completed!"
    echo "🌐 Feature test application available at: http://35.205.57.34:4002"
    echo "🏥 Feature health check: http://35.205.57.34:4002/api/health"
    echo "🔗 Branch: $BRANCH_NAME"
fi