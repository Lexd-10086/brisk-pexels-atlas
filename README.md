# ImgHub · 个人图片素材站

一个仿 Unsplash 的个人图片素材站：瀑布流浏览、关键词搜索、分类筛选、多规格下载，
后台管理图片/分类/用户/下载记录，并从 Pexels 定时同步素材。

前端 Vue 3 + Element Plus，后端 Spring Boot 3 + MyBatis + Spring Security(JWT)，
数据存 MySQL，热点数据走 Redis 缓存。

![首页](assets/home.jpg)

## 功能

**前台（用户端）**

- 首页瀑布流（JS 分列 Masonry，滚动到底自动加载下一页，不跳动、不重影）
- 关键词搜索、9 个分类筛选、按最新/下载最多/浏览最多排序
- 图片详情：摄影者、分辨率、色值、标签、相关图片推荐
- 多规格下载（原图 / 大图 / 中图），**下载前必须注册并登录**
- 用户注册 / 登录 / 修改密码（密码 BCrypt 加盐存储，接口永不返回密码字段）

**后台（管理端）**

- 仪表盘：图片、分类、用户、今日注册、今日下载、总下载量
- 图片管理：查询、启用/禁用、删除（改完立即清缓存，前台立即可见）
- 分类管理：新增/编辑/删除，删除前校验分类下是否还有图片
- 用户管理：查询、禁用/启用、删除
- 下载记录：谁在什么时候下载了哪张图、什么规格
- 数据同步：维护 Pexels 同步配置，**断点续抓**（记录抓到第几页，下次接着往后抓），
  实时进度条（轮询任务进度）
- 登录：可以用管理员密码，也可以用**当天密钥**；首页点 10 次 Logo 再敲管理员用户名 `somni` 就能看到当天密钥

![后台](assets/dashboard.jpg)

## 隐藏入口：每日密钥

前台页面上没有任何"进入后台"的按钮。要进管理端有两条路：

1. 直接打开 <http://localhost:3001>，用管理员账号登录；
2. 用**当天的入口密钥**登录——在首页 20 秒内连续点 Logo **10 次**（图标会反色），
   然后在键盘上**按顺序**敲出管理员用户名里的几个字符 `s` `o` `m` `n` `i`（模糊匹配，中间夹别的键也算，停顿超过 10 秒重新计），就会弹出当天的密钥，复制后粘到后台登录页的密码栏即可。

密钥怎么来的：

- 不存数据库，由 `HMAC-SHA256(app.key-secret + ":" + 当天日期, "imghub-access")` 取前 10 字节，
  映射到去掉了 `0/O/1/I` 的字母表，得到 10 位大写密钥；
- 每天 0 点自动换新；服务端在次日 **02:00** 之前仍然接受前一天的密钥，方便跨零点演示；
- 想换一套密钥，改环境变量 `APP_KEY_SECRET` 即可，改完当天立即生效。

前端触发逻辑在 `frontend/src/utils/secret.js`（20 秒内数满 10 次点亮、键盘缓冲 3 秒清空），
服务端校验在 `backend/src/main/java/com/imghub/util/DailyKeyUtil.java`，接口是 `GET /api/access-key/today` 与 `POST /api/admin/login-by-key`。

> 这是给演示/答辩用的便捷入口，不是后门：密钥每天变、校验在后端，泄露也只影响当天。

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 前台 | Vue 3.4、Vue Router 4、Element Plus 2.6、Axios、Vite 5 |
| 后台 | Vue 3.4、Element Plus、Vite 5 |
| 后端 | Java 17、Spring Boot 3.2.3、Spring Security + JWT（jjwt 0.11.5）、MyBatis 3.0.3、OkHttp 4.12 |
| 存储 | MySQL 8.0、Redis |
| 文档 | springdoc-openapi（Swagger UI） |
| 工具 | Maven、Lombok |

## 目录结构

```
img/
├── frontend/             # 前台 Vue 应用（默认 3000）
│   └── admin/            # 后台 Vue 应用（默认 3001）
├── backend/              # Spring Boot 服务（默认 8080）
│   └── src/main/java/com/imghub/
│       ├── controller/   # 接口层：Image / Category / Admin / User / Sync / AccessKey
│       ├── service/      # 业务层，缓存读写都在这里
│       ├── mapper/       # MyBatis 注解式 SQL
│       ├── entity/ dto/  # 实体与出入参
│       ├── config/       # 安全、跨域、Swagger
│       ├── util/         # JWT、每日密钥、Pexels 客户端
│       └── task/         # 每日 2 点的定时同步
├── database/
│   └── init.sql          # 建库建表 + 9 个分类 + 默认管理员
├── assets/               # README 截图
├── docker-compose.yml
└── .github/workflows/ci.yml
```

## 快速开始

### 1. 准备环境

JDK 17、Maven 3.8+、Node.js 18+、MySQL 8.0、Redis 6+。

```bash
mysql -uroot -p < database/init.sql
```

`init.sql` 会建库 `img_hub`、5 张表、9 个分类，并写入默认管理员 **somni / admin123**
（BCrypt 哈希，登录后请立刻改密码；不要用这套账号对外部署）。

### 2. 配置后端

敏感配置不写进代码。复制示例文件后填入自己的值：

```bash
cd backend
cp application-local.example.yml application-local.yml
```

`application-local.yml` 已被 `.gitignore` 忽略，内容示例：

```yaml
spring:
  datasource:
    password: 你的数据库密码
jwt:
  secret: 至少32位的随机字符串
app:
  key-secret: 每日密钥的盐
pexels:
  secret-key: Pexels 同步用的标识
```

也可以不建文件，直接用环境变量覆盖同名配置：

| 环境变量 | 说明 | 默认值 |
| --- | --- | --- |
| `SERVER_PORT` | 后端端口 | `8080` |
| `DB_URL` | JDBC 地址 | `jdbc:mysql://localhost:3306/img_hub?...` |
| `DB_USERNAME` / `DB_PASSWORD` | 数据库账号 | `root` / 空 |
| `REDIS_HOST` / `REDIS_PORT` | Redis 地址 | `localhost` / `6379` |
| `JWT_SECRET` | JWT 签名密钥，≥32 位 | 无（未配置启动失败） |
| `APP_KEY_SECRET` | 每日密钥的盐 | 无（未配置启动失败） |
| `PEXELS_SECRET_KEY` | Pexels 同步标识 | 空（同步时提示未配置） |
| `CORS_ALLOWED_ORIGINS` | 允许的前端来源，逗号分隔 | `http://localhost:3000,http://localhost:3001` |

### 3. 启动

```bash
# 后端
cd backend && mvn spring-boot:run

# 前台（另开一个终端）
cd frontend && npm install && npm run dev

# 后台
cd frontend/admin && npm install && npm run dev
```

打开 <http://localhost:3000>，后台在 <http://localhost:3001>。
接口文档：<http://localhost:8080/swagger-ui.html>。

前端的接口地址默认是 `http://localhost:8080/api`，部署时用 `VITE_API_BASE` 覆盖
（见 `frontend/.env.example`）。

## 接口速览

| 分类 | 方法 | 路径 | 鉴权 |
| --- | --- | --- | --- |
| 图片 | GET | `/api/images`、`/api/images/random`、`/api/images/search`、`/api/images/{id}`、`/api/images/{id}/related` | 公开 |
| 图片 | POST | `/api/images/{id}/download?quality=original\|large\|medium` | 登录用户 |
| 分类 | GET | `/api/categories` | 公开 |
| 用户 | POST | `/api/user/register`、`/api/user/login` | 公开 |
| 用户 | GET | `/api/user/me` | 登录用户 |
| 用户 | PUT | `/api/user/password` | 登录用户 |
| 后台 | POST | `/api/admin/login`、`/api/admin/login-by-key` | 公开 |
| 后台 | GET | `/api/admin/stats`、`/api/admin/images`、`/api/admin/users`、`/api/admin/downloads` | 管理员 |
| 后台 | PUT/DELETE | `/api/admin/images/{id}/status`、`/api/admin/images/{id}`、`/api/admin/categories/**` | 管理员 |
| 后台 | GET/POST | `/api/admin/sync/config`、`/api/admin/sync/trigger`、`/api/admin/sync/progress/{taskId}` | 管理员 |
| 密钥 | GET | `/api/access-key/today`、`/api/access-key/verify?key=` | 公开 |

响应体统一为 `{ code, msg, data }`，HTTP 状态码与 `code` 一致（401 未登录、403 无权限、
404 接口不存在、400 参数或业务校验失败、500 服务端异常）。

## 几个实现细节

- **Redis 缓存**：`images:list:*`（列表快照，10 分钟）、`images:detail:{id}`（30 分钟）、
  `categories:all`（1 小时）。任何写操作后用 `SCAN` 游标分批清理，不用 `KEYS` 阻塞 Redis。
- **随机图**：`id >= FLOOR(RAND()*MAX(id))` 取近似随机，避免全表 `ORDER BY RAND()`。
- **每日密钥**：`HMAC-SHA256(key-secret + 日期, "imghub-access")` 取前 10 字节映射到
  安全字母表，不落库、不用定时任务；当天有效，次日凌晨 2 点前昨天的那串还认。
- **断点续抓**：`t_sync_config.last_page` 记录已抓到的页码，同步时从下一页开始，
  翻到底再回到第 1 页；重复图片靠 `pexels_id` 唯一索引 + `INSERT IGNORE` 去重。
- **进度条**：后台任务把进度写进内存（`ConcurrentHashMap`），前端每 0.8 秒轮询一次。

## 用 Docker 部署

```bash
cp .env.example .env      # 填好 DB_PASSWORD / JWT_SECRET / APP_KEY_SECRET
docker compose up -d --build
```

启动后前台 <http://localhost:3000>、后台 <http://localhost:3001>、后端 <http://localhost:8080>。
MySQL 容器首次启动会自动执行 `database/init.sql`。

## 测试与 CI

```bash
cd backend && mvn test
```

单元测试覆盖 JWT 签发/校验/篡改拒绝、每日密钥的生成规则与有效期。
`.github/workflows/ci.yml` 会跑：后端 `mvn test` + 打包、前台与后台的 `npm run build`。

## 许可

代码以 MIT 许可开源，详见 [LICENSE](LICENSE)。
演示图片来自 [Pexels](https://www.pexels.com)，遵循 Pexels License（可免费商用，需署名），
版权归原作者，不在 MIT 许可范围内。