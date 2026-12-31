# Multi-stage production build for Nuxt 3 Wedding Gift Frontend
FROM node:22-alpine AS builder
WORKDIR /app

ENV NUXT_TELEMETRY_DISABLED=1

COPY package.json package-lock.json ./
RUN npm ci

COPY . .
RUN npm run build

FROM node:22-alpine
WORKDIR /app

RUN apk add --no-cache curl \
    && addgroup -S wedding \
    && adduser -S wedding -G wedding

ENV NODE_ENV=production
ENV HOST=0.0.0.0
ENV PORT=3000
ENV NUXT_TELEMETRY_DISABLED=1

COPY --from=builder --chown=wedding:wedding /app/.output /app/.output

USER wedding

EXPOSE 3000

HEALTHCHECK --interval=15s --timeout=5s --start-period=15s --retries=5 \
  CMD curl -fsS http://localhost:3000/ >/dev/null || exit 1

CMD ["node", ".output/server/index.mjs"]
