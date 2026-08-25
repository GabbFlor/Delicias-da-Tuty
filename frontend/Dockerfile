FROM node:20-alpine AS build

WORKDIR /app

COPY package*.json ./

# Instala dependências
RUN npm ci

COPY . .

# Compila o projeto para a pasta dist
RUN npm run build

# Servidor Web levinho
FROM nginx:alpine

COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]