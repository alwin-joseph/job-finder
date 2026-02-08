#!/bin/bash

echo "========================================="
echo "Job Finder Multi-Agent System"
echo "Quick Start Script"
echo "========================================="
echo ""

# Check Java
echo "Checking Java installation..."
if ! command -v java &> /dev/null; then
    echo "❌ Java not found. Please install Java 17 or higher."
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "❌ Java version must be 17 or higher. Current: $JAVA_VERSION"
    exit 1
fi
echo "✅ Java $JAVA_VERSION found"

# Check Maven
echo "Checking Maven installation..."
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven not found. Please install Maven 3.6+"
    exit 1
fi
echo "✅ Maven found"

# Check .env file
echo "Checking configuration..."
if [ ! -f .env ]; then
    echo "⚠️  .env file not found. Creating from template..."
    cp .env.example .env
    echo "📝 Please edit .env and add your API credentials:"
    echo "   - ADZUNA_APP_ID"
    echo "   - ADZUNA_APP_KEY"
    echo "   - GOOGLE_MAPS_API_KEY"
    echo "   - MAIL_USERNAME"
    echo "   - MAIL_PASSWORD"
    echo ""
    read -p "Press Enter when done..."
fi

# Load environment variables
if [ -f .env ]; then
    export $(cat .env | grep -v '^#' | xargs)
fi

# Check if credentials are set
if [ -z "$ADZUNA_APP_ID" ] || [ "$ADZUNA_APP_ID" = "your_adzuna_app_id" ]; then
    echo "❌ Please set ADZUNA_APP_ID in .env file"
    exit 1
fi

echo "✅ Configuration looks good"

# Build
echo ""
echo "Building project..."
mvn clean install -DskipTests

if [ $? -ne 0 ]; then
    echo "❌ Build failed"
    exit 1
fi

echo "✅ Build successful"

# Run
echo ""
echo "Starting application..."
echo "========================================="
mvn spring-boot:run
