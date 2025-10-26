#!/bin/bash

# Script para push da imagem Docker para Docker Hub
# Uso: ./push.sh

set -e

# Nome da imagem
IMAGE_NAME="eduardoassis/rinha-api"
TAG="latest"

echo "📤 Fazendo push da imagem para Docker Hub..."
echo "📦 Imagem: ${IMAGE_NAME}:${TAG}"
echo ""

# Faz login no Docker Hub (se necessário)
# docker login

# Push da imagem
docker push ${IMAGE_NAME}:${TAG}

echo ""
echo "✅ Push concluído com sucesso!"
echo "🌐 Imagem disponível em: https://hub.docker.com/r/eduardoassis/rinha-api"