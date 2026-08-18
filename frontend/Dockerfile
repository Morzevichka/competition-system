# BUILD
FROM node:26-alpine AS build
WORKDIR /app
COPY package*.json .
RUN npm ci
COPY . .
RUN npm run build

# STAGE
FROM alpine:3.24
RUN apk add --no-cache nodejs
ARG APPLICATION_USER=appuser
RUN adduser -HD -u 1000 ${APPLICATION_USER} 
WORKDIR /app 
COPY --from=build /app/.output /app
RUN chown ${APPLICATION_USER} /app \
    && chmod 755 -R /app
USER 1000
EXPOSE 3000
CMD ["node", "server/index.mjs"]
