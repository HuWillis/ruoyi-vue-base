# 安装锁文件中的依赖，仅向 Vite 传递公开的前端配置。
# @since 1.0.0
FROM node:24-bookworm-slim AS build
WORKDIR /build
COPY frontend/package.json frontend/pnpm-lock.yaml frontend/pnpm-workspace.yaml ./
RUN npm install --global pnpm@11.25.0 --no-fund --no-audit
RUN --mount=type=cache,id=ruoyi-vue-base-pnpm,target=/pnpm/store \
    pnpm install --frozen-lockfile --store-dir=/pnpm/store
COPY frontend/ ./
ARG VITE_APP_CAPTCHA_ENABLE
ARG VITE_APP_TENANT_ENABLE=true
RUN pnpm build
FROM nginx:1.28.0-alpine
COPY docker/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /build/dist/ /usr/share/nginx/html/
