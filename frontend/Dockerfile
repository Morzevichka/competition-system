ARG NODE_VERSION=26.13.1
ARG ALPINE_VERSION=3.24

FROM node:${NODE_VERSION}-alpine${ALPINE_VERSION} AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM alpine:${ALPINE_VERSION} AS runtime

RUN apk upgrade --no-cache

RUN apk add --no-cache libstdc++ libatomic \
    && addgroup -g 1000 node \
    && adduser -HD -u 1000 -G node -s /bin/sh node

COPY --from=build /usr/local/bin/node /usr/local/bin/node

WORKDIR /app

COPY --from=build --chown=node:node /app/.output/ ./

ENV NODE_OPTIONS="--no-global-search-paths"

USER node

EXPOSE 3000

CMD [ "/usr/local/bin/node", "server/index.mjs" ]
