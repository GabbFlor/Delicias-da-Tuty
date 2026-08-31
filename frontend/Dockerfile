FROM node:20-alpine AS build

WORKDIR /app

COPY package*.json ./

# Instala dependências
RUN npm install

COPY . .

# da permissão de acesso aos arquivos (erro do next)
RUN chmod -R +x /app/node_modules/.bin

# Compila o projeto para a pasta dist
RUN npm run build

# Servidor Web levinho
FROM nginx:alpine

COPY --from=build /app/out /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]