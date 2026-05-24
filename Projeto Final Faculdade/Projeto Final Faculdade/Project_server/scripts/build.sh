#!/bin/bash
# filepath: c:\Faculdade\3ano\2semestre\ptr\ptr-project-group10JUNTO\scripts\build.sh

set -e

echo "🔨 Building application locally..."

# Install dependencies
echo "📦 Installing dependencies..."
cd server && npm install

# Run tests with --passWithNoTests flag to prevent failure
echo "🧪 Running tests..."
npm test -- --passWithNoTests

# Build application
echo "🏗️ Building application..."
# Add any additional build steps here (transpilation, etc.)

echo "✅ Build completed successfully!"