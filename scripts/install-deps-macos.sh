#!/usr/bin/env bash
set -euo pipefail

echo "Installing databases via Homebrew..."

brew update
brew install postgresql@16 redis neo4j
brew tap mongodb/brew
brew install mongodb-community@7.0

echo "Starting services..."
brew services start postgresql@16
brew services start redis
brew services start neo4j
brew services start mongodb-community@7.0

echo "Done. Check status with:"
echo "  brew services list"
