# ---------- Etape 1 : compiler l'application Angular ----------
FROM node:22-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

# ---------- Etape 2 : servir les fichiers avec nginx (+ proxy vers la Gateway et Keycloak) ----------
FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/aide-don-frontend/browser /usr/share/nginx/html
EXPOSE 80
