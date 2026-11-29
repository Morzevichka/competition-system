FROM node:26.13.1-alpine3.24 AS build
WORKDIR /app
COPY package*.json .
RUN npm ci
COPY . .
RUN npm run build

FROM node:26.13.1-alpine3.24 AS runtime 
# ENV NODE_ENV=production
WORKDIR /app 
COPY --from=build /app/.output /app
USER node 
EXPOSE 3000
CMD ["node", "server/index.mjs"]