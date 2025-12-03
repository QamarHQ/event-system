#!/bin/bash

# Event Management System - Standalone Launcher
# This runs the application with all dependencies

# Get the directory where this script is located
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed or not in PATH"
    echo "Please install Java 21 or higher from https://adoptium.net"
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 21 ]; then
    echo "Error: Java 21 or higher is required (found Java $JAVA_VERSION)"
    exit 1
fi

# Run using Maven (includes all JavaFX dependencies properly)
cd "$SCRIPT_DIR"
echo "Starting Event Management System..."
mvn javafx:run
