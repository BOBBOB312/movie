# 电影资料与影评系统设计文档（V1.0）

## 1. 项目目标

构建一个基于微服务架构的电影资料与影评系统，支持：

- 电影资料查询与筛选
- 用户注册登录与权限控制
- 影评发布、评论、点赞、评分
- 管理员审核内容
- 基于图谱关系的个性化推荐

## 2. 技术栈

- 前端：Bootstrap 5 + 原生 JavaScript
- 后端：Java 17 + Spring Boot 3（微服务）
- 网关：Spring Cloud Gateway
- 数据库：PostgreSQL、MongoDB、Neo4j
- 缓存与认证状态：Redis
- 容器编排：Docker Compose
- 版本管理：Git（至少 6 次提交）

## 3. 微服务拆分

- `gateway-service`：统一入口与转发
- `auth-service`：注册、登录、刷新、注销、权限校验
- `movie-service`：电影资料、评分聚合
- `review-service`：影评、评论、点赞
- `recommend-service`：基于 Neo4j 的推荐
- `frontend`：Bootstrap 页面与 API 调用

## 4. 架构说明

客户端请求统一进入 `gateway-service`：

1. 网关按路径路由到对应服务
2. 需要登录的接口由业务服务做 JWT 校验
3. `auth-service` 负责发放/刷新 Token，并在 Redis 管理 refresh token 与黑名单
4. `review-service` 写入 MongoDB；`movie-service` 写入 PostgreSQL；`recommend-service` 查询 Neo4j

## 5. 数据库设计

### 5.1 PostgreSQL（结构化核心数据）

数据库：`movie`

#### users

- `id BIGSERIAL PK`
- `username VARCHAR(64) UNIQUE NOT NULL`
- `email VARCHAR(128) UNIQUE NOT NULL`
- `password_hash VARCHAR(255) NOT NULL`
- `role VARCHAR(32) NOT NULL DEFAULT 'USER'`
- `created_at TIMESTAMP NOT NULL`

#### movies

- `id BIGSERIAL PK`
- `title VARCHAR(255) NOT NULL`
- `release_year INT`
- `genre VARCHAR(128)`
- `director VARCHAR(255)`
- `actors TEXT`
- `description TEXT`
- `poster_url VARCHAR(512)`

#### ratings

- `id BIGSERIAL PK`
- `user_id BIGINT NOT NULL`
- `movie_id BIGINT NOT NULL`
- `score INT NOT NULL CHECK(score >= 1 AND score <= 10)`
- `created_at TIMESTAMP NOT NULL`
- `UNIQUE(user_id, movie_id)`

### 5.2 MongoDB（影评与互动）

数据库：`movie_review`

#### reviews 集合

- `reviewId`（字符串 UUID）
- `movieId`（Long）
- `userId`（Long）
- `username`（String）
- `title`（String）
- `content`（String）
- `tags`（Array<String>）
- `spoiler`（Boolean）
- `likeCount`（Number）
- `createdAt`（Date）

索引建议：

- `{movieId: 1, createdAt: -1}`
- `{userId: 1, createdAt: -1}`

### 5.3 Neo4j（推荐图谱）

节点：

- `(:User {userId})`
- `(:Movie {movieId, title, genre})`

关系：

- `(:User)-[:RATED {score}]->(:Movie)`
- `(:User)-[:LIKED]->(:Movie)`
- `(:Movie)-[:SIMILAR {weight}]->(:Movie)`

推荐查询示例：

```cypher
MATCH (u:User {userId: $userId})-[:LIKED|RATED]->(m:Movie)-[:SIMILAR]->(rec:Movie)
WHERE NOT (u)-[:LIKED|RATED]->(rec)
RETURN rec.movieId AS movieId, rec.title AS title, count(*) AS score
ORDER BY score DESC
LIMIT 20
```

### 5.4 Redis（安全认证）

Key 设计：

- `auth:refresh:{userId}:{deviceId}` -> refresh token，TTL 7 天
- `auth:blacklist:{jti}` -> 已注销 access token，TTL 到 token 过期
- `auth:login_fail:{username}` -> 登录失败次数，TTL 15 分钟

## 6. 接口设计

统一前缀：`/api/v1`

统一响应：

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

### 6.1 Auth Service

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`
- `POST /api/v1/auth/logout`
- `GET /api/v1/auth/me`

### 6.2 Movie Service

- `GET /api/v1/movies`（分页+关键字）
- `GET /api/v1/movies/{id}`
- `POST /api/v1/movies`（管理员）
- `POST /api/v1/movies/{id}/ratings`
- `GET /api/v1/movies/{id}/ratings/summary`

### 6.3 Review Service

- `POST /api/v1/movies/{movieId}/reviews`
- `GET /api/v1/movies/{movieId}/reviews`
- `GET /api/v1/reviews/{reviewId}`
- `POST /api/v1/reviews/{reviewId}/like`

### 6.4 Recommend Service

- `GET /api/v1/recommendations?userId={userId}`

## 7. 页面设计（Bootstrap）

- `index.html`：首页（热门电影、推荐入口）
- `login.html`：登录
- `register.html`：注册
- `movies.html`：电影列表与搜索
- `movie-detail.html`：电影详情、评分、影评发布与列表
- `review-detail.html`：影评详情
- `profile.html`：我的信息与我的影评
- `admin.html`：管理员添加电影

## 8. 安全设计

- JWT + Redis refresh token
- 注销即拉黑 access token 的 jti
- `ROLE_USER` / `ROLE_ADMIN` 权限模型
- 密码使用 BCrypt
- 简单限流与登录失败计数（Redis）

## 9. Git 提交计划（示例）

1. `chore: initialize project skeleton and compose stack`
2. `feat(auth): implement jwt auth with redis token store`
3. `feat(movie): add movie and rating APIs with postgres`
4. `feat(review): add review APIs with mongodb`
5. `feat(recommend): add neo4j recommendation API`
6. `feat(frontend): implement bootstrap pages and api integration`
7. `docs: add architecture and deployment guide`

## 10. 本地部署

1. 安装 Docker Desktop
2. 在项目根目录执行：

```bash
docker compose up --build
```

3. 访问前端：`http://localhost:8080`
