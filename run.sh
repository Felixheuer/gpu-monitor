#!/bin/bash

# GPU Monitor - Start Script
echo "Starting GPU Monitor..."

# Check if Java 21 is installed
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed or not in PATH"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 21 ]; then
    echo "Warning: Java 21 or higher is recommended. Found Java $JAVA_VERSION"
fi

# Run with javafx-maven-plugin
mvn clean javafx:run

