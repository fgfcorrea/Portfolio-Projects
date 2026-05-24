#!/bin/bash

set -e  # Exit on any error

echo "🚀 Starting deployment..."

# Configuration
PROJECT_ID="asymmetric-rite-454214-n4"
IMAGE_NAME="techcycle-api"
ZONE_1="europe-west1-d"
INSTANCE_1="web-server-1"
INSTANCE_2="web-server-2"

# Build Docker image
echo "📦 Building Docker image..."
docker build -t gcr.io/$PROJECT_ID/$IMAGE_NAME:latest .

# Push to Google Container Registry
echo "📤 Pushing to Google Container Registry..."
docker push gcr.io/$PROJECT_ID/$IMAGE_NAME:latest

# Deploy to web-server-1
echo "🔄 Deploying to $INSTANCE_1..."
gcloud compute ssh $INSTANCE_1 --zone=$ZONE_1 --command="
  sudo docker pull gcr.io/$PROJECT_ID/$IMAGE_NAME:latest
  sudo docker stop techcycle-api || true
  sudo docker rm techcycle-api || true
  sudo docker run -d \
    --name techcycle-api \
    --restart unless-stopped \
    -p 4000:4000 \
    -e NODE_ENV=production \
    -e MONGODB_URI='$MONGODB_URI_PROD' \
    -e JWT_SECRET='$JWT_SECRET' \
    -e PAYPAL_CLIENT_ID='$PAYPAL_CLIENT_ID' \
    -e PAYPAL_CLIENT_SECRET='$PAYPAL_CLIENT_SECRET' \
    -e RESEND_API_KEY='$RESEND_API_KEY' \
    gcr.io/$PROJECT_ID/$IMAGE_NAME:latest
"

# Deploy to web-server-2
echo "🔄 Deploying to $INSTANCE_2..."
gcloud compute ssh $INSTANCE_2 --zone=$ZONE_1 --command="
  sudo docker pull gcr.io/$PROJECT_ID/$IMAGE_NAME:latest
  sudo docker stop techcycle-api || true
  sudo docker rm techcycle-api || true
  sudo docker run -d \
    --name techcycle-api \
    --restart unless-stopped \
    -p 4000:4000 \
    -e NODE_ENV=production \
    -e MONGODB_URI='$MONGODB_URI_PROD' \
    -e JWT_SECRET='$JWT_SECRET' \
    -e PAYPAL_CLIENT_ID='$PAYPAL_CLIENT_ID' \
    -e PAYPAL_CLIENT_SECRET='$PAYPAL_CLIENT_SECRET' \
    -e RESEND_API_KEY='$RESEND_API_KEY' \
    gcr.io/$PROJECT_ID/$IMAGE_NAME:latest
"

echo "✅ Deployment completed successfully!"