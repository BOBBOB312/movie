# MovieHub

电影资料与影评系统（微服务版），覆盖注册登录、电影浏览、评分、影评评论与推荐。

## 技术栈

- 前端：Bootstrap 5 + 原生 JS
- 后端：Java 17 + Spring Boot 3
- 网关：Spring Cloud Gateway
- 数据库：PostgreSQL 16（电影/评分等结构化数据）、MongoDB 7（影评/评论）
- 缓存与认证状态：Redis 7
- 部署：Docker + Docker Compose

## 服务架构

- `gateway-service`（`8081`）：统一入口与路由转发
- `auth-service`（`8082`）：用户注册、登录、JWT 签发
- `movie-service`（`8083`）：电影列表/详情、评分、收藏、观看历史等
- `review-service`（`8084`）：影评、评论、审核相关接口
- `recommend-service`（`8085`）：推荐与热门电影接口
- `frontend`（`8080`）：页面与交互

## 快速启动（推荐）

```bash
docker compose up --build
```

启动后访问：

- 前端：`http://localhost:8080`
- API 网关：`http://localhost:8081`

停止：

```bash
docker compose down
```

## 本地开发启动（macOS）

1) 安装依赖（首次）

```bash
./scripts/install-deps-macos.sh
```

2) 启动全部服务

```bash
./scripts/start.sh
```

3) 停止全部服务

```bash
./scripts/stop.sh
```

日志与 PID 文件：`.logs/`、`.pids/`。

## 默认测试账号

- 管理员：`admin / admin123`
- 普通用户：`alice / 123456`、`bob / 123456`、`charlie / 123456`、`diana / 123456`

## 常用 API（经网关）

- `POST /api/v1/auth/register` 注册
- `POST /api/v1/auth/login` 登录
- `GET /api/v1/movies` 电影列表
- `GET /api/v1/movies/{id}` 电影详情
- `POST /api/v1/movies/{id}/ratings` 电影评分
- `GET /api/v1/movies/{id}/reviews` 电影影评
- `GET /api/v1/recommendations?userId={id}` 个性化推荐

## 目录结构

- `frontend/`
- `services/auth-service/`
- `services/movie-service/`
- `services/review-service/`
- `services/recommend-service/`
- `services/gateway-service/`
- `scripts/`
