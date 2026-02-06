# movie-microservices

电影资料与影评系统（微服务版）。

## 技术栈

- Frontend: Bootstrap 5
- Backend: Java 17 + Spring Boot 3
- DB: PostgreSQL + MongoDB + Neo4j
- Cache/Auth State: Redis
- Gateway: Spring Cloud Gateway

## 快速启动

```bash
docker compose up --build
```

如果本机没有安装 PostgreSQL / MongoDB / Neo4j / Redis（macOS + Homebrew）：

```bash
./scripts/install-deps-macos.sh
```

启动后：

- Frontend: http://localhost:8080
- Gateway API: http://localhost:8081

## 目录结构

- `services/gateway-service`
- `services/auth-service`
- `services/movie-service`
- `services/review-service`
- `services/recommend-service`
- `frontend`
- `docs/system-design.md`
