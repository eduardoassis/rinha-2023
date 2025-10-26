#!/bin/bash

# Script para build da imagem Docker
# Uso: ./build.sh

set -e

echo "🔨 Iniciando build da imagem Docker..."

# Nome da imagem
IMAGE_NAME="eduardoassis/rinha-api"
TAG="latest"

# Build da imagem
docker build -t ${IMAGE_NAME}:${TAG} .

echo "✅ Build concluído com sucesso!"
echo "📦 Imagem: ${IMAGE_NAME}:${TAG}"
echo ""
echo "Para testar localmente:"
echo "  docker-compose up -d"
echo ""
echo "Para fazer push para o Docker Hub:"
echo "  ./push.sh"