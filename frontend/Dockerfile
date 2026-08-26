# ============================================================================
# Etapa 1: build — compila os assets estaticos com Vite.
#
# VITE_API_URL precisa ser passado como build-arg porque o Vite "assa" as
# variaveis de ambiente VITE_* dentro do bundle JS em tempo de build (elas
# nao existem mais em runtime, diferente de uma variavel de ambiente de
# back-end). Exemplo:
#   docker build --build-arg VITE_API_URL=https://minha-api.onrender.com -t agenda-frontend .
# ============================================================================
FROM node:20-alpine AS build
WORKDIR /app

ARG VITE_API_URL=http://localhost:8080
ENV VITE_API_URL=$VITE_API_URL

COPY package.json ./
RUN npm install

COPY . .
RUN npm run build

# ============================================================================
# Etapa 2: runtime — serve os arquivos estaticos com nginx, com fallback de
# rota para index.html (necessario para o React Router funcionar em rotas
# como /agendamentos ao dar F5 no navegador).
# ============================================================================
FROM nginx:1.27-alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
