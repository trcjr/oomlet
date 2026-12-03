#!/bin/bash

# OOMlet GitHub Pages Local Development with Docker
# This script helps you serve the GitHub Pages site locally using Docker

set -e

echo "🥚 OOMlet GitHub Pages Local Development (Docker)"
echo "=================================================="

# Check if we're in the right directory
if [ ! -f "pom.xml" ]; then
    echo "❌ Error: Please run this script from the project root directory"
    exit 1
fi

# Check if docs directory exists
if [ ! -d "docs" ]; then
    echo "❌ Error: docs directory not found"
    exit 1
fi

# Check if Docker is available
if ! command -v docker &> /dev/null; then
    echo "❌ Error: Docker is not installed or not available"
    echo "Please install Docker first: https://docs.docker.com/get-docker/"
    exit 1
fi

# Build the project to generate coverage reports
echo "🔨 Building project to generate coverage reports..."
./mvnw clean verify

# Check if coverage reports were generated
if [ ! -d "target/site/jacoco" ]; then
    echo "❌ Error: Coverage reports not generated. Check the build output."
    exit 1
fi

# Copy coverage reports to docs directory
echo "📊 Copying coverage reports to docs directory..."
rm -rf docs/jacoco
cp -r target/site/jacoco docs/

echo "🚀 Starting Hugo server in Docker..."
echo "📱 Site will be available at: http://localhost:4000/oomlet/"
echo "🛑 Press Ctrl+C to stop the server"
echo ""

# Run the Hugo container
docker run --rm -p 127.0.0.1:4000:4000 -v "$(pwd)/docs:/project" \
    -w /project ghcr.io/gohugoio/hugo:v0.171.0 \
    server --bind 0.0.0.0 --port 4000 --baseURL http://localhost:4000/oomlet/ --appendPort=false
