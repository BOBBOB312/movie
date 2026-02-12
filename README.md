# MovieHub

电影资料与影评系统（微服务版），覆盖注册登录、电影浏览、评分、影评评论与推荐。

## 技术栈

- **前端**：Bootstrap 5 + 原生 JavaScript (ES6+)
- **后端**：Java 17 + Spring Boot 3 + Spring Cloud Gateway
- **数据库**：
  - PostgreSQL 16：电影、用户、评分、收藏等结构化数据
  - MongoDB 7：影评、评论等文档型数据
  - Redis 7：缓存、Token、登录失败计数、限流
- **部署**：Docker + Docker Compose

## 服务架构

| 服务 | 端口 | 功能 |
|------|------|------|
| `gateway-service` | 8081 | API 网关，统一入口与路由转发 |
| `auth-service` | 8082 | 用户注册、登录、JWT 签发与验证 |
| `movie-service` | 8083 | 电影列表/详情、评分、收藏、观看历史 |
| `review-service` | 8084 | 影评发布、评论、审核管理 |
| `recommend-service` | 8085 | 个性化推荐与热门电影 |
| `frontend` | 8080 | Web 前端页面 |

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

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | `admin` | `admin123` | 可访问管理后台，审核影评 |
| 普通用户 | `alice` | `123456` | 可评分、发布影评 |
| 普通用户 | `bob` | `123456` | - |
| 普通用户 | `charlie` | `123456` | - |
| 普通用户 | `diana` | `123456` | - |

> ⚠️ **安全提示**：登录失败 5 次后账号将被锁定 15 分钟。

## 前端页面

| 页面 | 路径 | 功能 |
|------|------|------|
| 首页 | `/index.html` | 热门电影、个性化推荐 |
| 电影列表 | `/movies.html` | 搜索、分页浏览电影 |
| 电影详情 | `/movie-detail.html?id={id}` | 电影信息、评分、发布影评、影评列表 |
| 登录 | `/login.html` | 用户登录 |
| 注册 | `/register.html` | 用户注册 |
| 个人中心 | `/profile.html` | 我的影评、统计数据、为你推荐 |
| 管理后台 | `/admin.html` | 影评审核（仅管理员） |

## 常用 API（经网关 `http://localhost:8081`）

### 认证相关
- `POST /api/v1/auth/register` - 用户注册
- `POST /api/v1/auth/login` - 用户登录
- `POST /api/v1/auth/refresh` - 刷新 Token
- `POST /api/v1/auth/logout` - 退出登录
- `GET /api/v1/auth/me` - 获取当前用户信息

### 电影相关
- `GET /api/v1/movies` - 电影列表（支持 keyword、page、size 参数）
- `GET /api/v1/movies/{id}` - 电影详情
- `POST /api/v1/movies` - 创建电影（管理员）
- `POST /api/v1/movies/{id}/ratings` - 电影评分（1-10分）
- `GET /api/v1/movies/{id}/ratings/summary` - 评分统计
- `GET /api/v1/movies/{id}/reviews` - 获取电影的影评列表
- `POST /api/v1/movies/{movieId}/reviews` - 发布影评

### 用户相关
- `GET /api/v1/users/favorites` - 获取收藏列表
- `POST /api/v1/users/favorites/{movieId}` - 添加收藏
- `DELETE /api/v1/users/favorites/{movieId}` - 取消收藏
- `GET /api/v1/users/history` - 获取观看历史
- `POST /api/v1/users/history/{movieId}` - 记录观看历史
- `GET /api/v1/users/profile/stats` - 获取用户统计

### 影评相关
- `GET /api/v1/reviews/{reviewId}` - 影评详情
- `GET /api/v1/reviews/me` - 我的影评列表
- `POST /api/v1/reviews/{reviewId}/like` - 点赞影评
- `GET /api/v1/reviews/{reviewId}/comments` - 获取评论列表
- `POST /api/v1/reviews/{reviewId}/comments` - 发表评论

### 管理相关（需管理员权限）
- `GET /api/v1/admin/reviews/pending` - 获取待审核影评
- `POST /api/v1/admin/reviews/{reviewId}/approve` - 审核通过
- `POST /api/v1/admin/reviews/{reviewId}/reject` - 审核拒绝

### 推荐相关
- `GET /api/v1/recommendations?userId={id}` - 个性化推荐
- `GET /api/v1/recommendations/popular` - 热门电影
- `POST /api/v1/recommendations/events` - 记录用户行为

## 数据库设计

### PostgreSQL（关系型数据）
- `users` - 用户表
- `movies` - 电影表
- `ratings` - 评分表
- `favorites` - 收藏表
- `watch_history` - 观看历史表
- `categories` - 分类表
- `tags` - 标签表

### MongoDB（文档型数据）
- `reviews` - 影评文档
- `comments` - 评论文档

### Redis（缓存与状态）
- `auth:login_fail:{username}` - 登录失败计数
- `auth:refresh:{userId}:{deviceId}` - Refresh Token
- `auth:blacklist:{jti}` - Token 黑名单
- `rate_limit:{userId}:{path}` - 接口限流计数

## 目录结构

```
MovieHub/
├── frontend/                    # 前端页面
│   ├── index.html               # 首页
│   ├── movies.html              # 电影列表
│   ├── movie-detail.html        # 电影详情
│   ├── login.html / register.html # 登录注册
│   ├── profile.html             # 个人中心
│   ├── admin.html               # 管理后台
│   └── assets/                  # 静态资源
│       ├── app.css              # 全局样式
│       └── app.js               # API 封装、认证逻辑
│
├── services/                    # 微服务
│   ├── gateway-service/         # API 网关
│   ├── auth-service/            # 认证服务
│   ├── movie-service/           # 电影服务
│   ├── review-service/          # 影评服务
│   └── recommend-service/       # 推荐服务
│
├── docs/                        # 文档
├── scripts/                     # 启动脚本
└── docker-compose.yml           # Docker 编排
```

## 安全特性

- JWT Token 认证（accessToken + refreshToken）
- 登录失败 5 次后自动锁定账号 15 分钟
- 接口限流（每分钟 100 次）
- Token 黑名单机制
- 影评审核机制（发布后为 PENDING 状态，管理员审核后显示）
