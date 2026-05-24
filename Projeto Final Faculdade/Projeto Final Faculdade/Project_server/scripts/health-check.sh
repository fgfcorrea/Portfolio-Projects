#!/bin/bash

set -e

# Configuration
LOAD_BALANCER_IP="34.22.203.183"
MAX_RETRIES=30
RETRY_INTERVAL=10

echo "🏥 Starting health check..."

for i in $(seq 1 $MAX_RETRIES); do
    echo "Attempt $i/$MAX_RETRIES..."
    
    if curl -f -s "http://$LOAD_BALANCER_IP:4000/api/health" > /dev/null; then
        echo "✅ Health check passed!"
        
        # Test a simple API endpoint
        if curl -f -s "http://$LOAD_BALANCER_IP:4000/api/getAllProductsInCatalogue" > /dev/null; then
            echo "✅ API endpoint test passed!"
            exit 0
        else
            echo "❌ API endpoint test failed"
            exit 1
        fi
    else
        echo "⏳ Health check failed, retrying in $RETRY_INTERVAL seconds..."
        sleep $RETRY_INTERVAL
    fi
done

echo "❌ Health check failed after $MAX_RETRIES attempts"
exit 1