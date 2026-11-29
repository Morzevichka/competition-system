FROM node:26.13.1-alpine3.24 AS build
WORKDIR /app
COPY package*.json .
RUN npm ci
COPY . .
RUN npm run build

FROM alpine:3.24 AS runtime
RUN apk add --no-cache libstdc++ libatomic dump-init \
    && addgroup -g 1000 appuser \
    && adduser -D -H -u 1000 -G appuser appuser

WORKDIR /app
COPY --from=build /usr/local/bin/node /usr/local/bin/node
COPY --from=build --chown=1000:1000 /app/.output /app

USER 1000
EXPOSE 3000
CMD ["node", "server/index.mjs"]