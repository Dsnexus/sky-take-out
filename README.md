# sky-take-out

苍穹外卖后端（Spring Boot 2.7.3 + MyBatis + MySQL + Redis），Maven 多模块：

- `sky-common`：通用工具、常量、异常、结果封装
- `sky-pojo`：entity / DTO / VO
- `sky-server`：Controller、Service、Mapper、配置

## 本地启动

前置：JDK 8/11/17、Maven、MySQL 8、Redis。

```bash
# 1. 初始化数据库（建库、建表、默认管理员 admin/123456）
mysql -uroot -p < db/sky_take_out.sql

# 2. 配置环境变量（推荐），或直接改 application-dev.yml
export SKY_DB_PASSWORD=你的数据库密码
export SKY_REDIS_PASSWORD=
export SKY_JWT_ADMIN_SECRET=随机长串
export SKY_JWT_USER_SECRET=随机长串

# 3. 编译 & 运行
mvn -DskipTests clean package
java -jar sky-server/target/sky-server-1.0-SNAPSHOT.jar
```

默认端口 `8080`，管理端接口前缀 `/admin`，用户端 `/user`。

## Docker 一键启动

```bash
docker compose up -d --build
```

启动后自动拉起 MySQL、Redis 和应用，数据库首次启动时会执行 `db/sky_take_out.sql`。

- 应用：`http://localhost:8080`
- 管理端默认账号：`admin / 123456`
- 修改密码等参数可通过环境变量覆盖，例如 `SKY_DB_PASSWORD=xxx docker compose up -d`

## 配置说明

所有敏感配置都支持环境变量覆盖，默认值仅用于本地开发：

| 变量 | 说明 |
| --- | --- |
| `SKY_DB_HOST` / `SKY_DB_PORT` / `SKY_DB_NAME` / `SKY_DB_USERNAME` | MySQL 连接信息 |
| `SKY_DB_PASSWORD` | MySQL 密码 |
| `SKY_REDIS_HOST` / `SKY_REDIS_PORT` | Redis 连接信息 |
| `SKY_REDIS_PASSWORD` | Redis 密码 |
| `SKY_JWT_ADMIN_SECRET` / `SKY_JWT_USER_SECRET` | JWT 签名密钥 |
| `SKY_WECHAT_APPID` / `SKY_WECHAT_SECRET` | 微信小程序 |
| `SKY_BAIDU_AK` | 百度地图 AK |
| `SKY_UPLOAD_PATH` | 图片上传目录，默认 `./uploads/` |

> ⚠️ 历史提交中曾包含真实密钥（JWT、微信、百度、数据库口令）。如果这个仓库曾经公开过，请到各平台**重新生成**这些密钥，不要只依赖代码里的替换。

## 已知待改进

- [x] 密码使用 BCrypt 存储（兼容历史 MD5，登录后自动升级）
- [x] 接口入参校验（`spring-boot-starter-validation`）
- [ ] 缺少单元测试，`.gitignore` 曾把测试目录一并忽略（已修正）
- [ ] 部分 SQL 使用 `select *`，建议显式列名
- [x] 数据库初始化脚本（`db/sky_take_out.sql`）
- [x] 容器化（`Dockerfile` + `docker-compose.yml`）
