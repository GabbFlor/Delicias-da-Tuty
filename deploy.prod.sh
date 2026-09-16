#!/bin/bash
set -e

APP_DIR="/home/ubuntu/Delicias-da-Tuty"

echo "Indo para o projeto..."
cd $APP_DIR

echo "Parando containers..."
docker compose -f docker-compose.prod.yml down

echo "Removendo pasta nginx com permissões travadas..."
rm -rf nginx

echo "Atualizando código... (forçando estado do repo)"
git fetch origin
git reset --hard origin/main

echo "Subindo containers..."
if ! docker compose -f docker-compose.prod.yml up -d --build; then
echo "Falha ao subir os containers Docker"
docker compose logs --tail=50
exit 1
fi

echo "Deploy finalizado com sucesso"