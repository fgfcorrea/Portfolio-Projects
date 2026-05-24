#!/bin/bash

set -e

echo "🔄 Rolling back deployment..."

# Configuration
PROJECT_ID="asymmetric-rite-454214-n4"
IMAGE_NAME="techcycle-api"
ZONE="europe-west1-d"

# Rollback web-server-1
echo "🔄 Rolling back web-server-1..."
gcloud compute ssh web-server-1 --zone=$ZONE --command="
  sudo docker stop techcycle-api || true
  sudo docker rm techcycle-api || true
  
  # Use previous stable image (you should tag stable versions)
  sudo docker run -d \
    --name techcycle-api \
    --restart unless-stopped \
    -p 4000:4000 \
    -e NODE_ENV=production \
    -e MONGODB_URI='${{ secrets.MONGODB_URI_PROD }}' \
    -e JWT_SECRET='${{ secrets.JWT_SECRET }}' \
    -e PAYPAL_CLIENT_ID='${{ secrets.PAYPAL_CLIENT_ID }}' \
    -e PAYPAL_CLIENT_SECRET='${{ secrets.PAYPAL_CLIENT_SECRET }}' \
    -e RESEND_API_KEY='${{ secrets.RESEND_API_KEY }}' \
    gcr.io/$PROJECT_ID/$IMAGE_NAME:stable
"

# Rollback web-server-2
echo "🔄 Rolling back web-server-2..."
gcloud compute ssh web-server-2 --zone=$ZONE --command="
  sudo docker stop techcycle-api || true
  sudo docker rm techcycle-api || true
  
  sudo docker run -d \
    --name techcycle-api \
    --restart unless-stopped \
    -p 4000:4000 \
    -e NODE_ENV=production \
    -e MONGODB_URI='${{ secrets.MONGODB_URI_PROD }}' \
    -e JWT_SECRET='${{ secrets.JWT_SECRET }}' \
    -e PAYPAL_CLIENT_ID='${{ secrets.PAYPAL_CLIENT_ID }}' \
    -e PAYPAL_CLIENT_SECRET='${{ secrets.PAYPAL_CLIENT_SECRET }}' \
    -e RESEND_API_KEY='${{ secrets.RESEND_API_KEY }}' \
    gcr.io/$PROJECT_ID/$IMAGE_NAME:stable
"

echo "✅ Rollback completed!"