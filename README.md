# 悦味轩 · 中餐餐饮系统

微信小程序 + Java SpringBoot 的中餐门店线上点单 / 预约系统。

---

## 项目结构

```
order/
├── sql/
│   └── init.sql                  # 数据库建表 + 种子数据
├── backend/                      # Java SpringBoot 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/restaurant/
│       │   ├── common/           # Result 统一返回、全局异常
│       │   ├── config/           # Redis / MyBatis-Plus / WebMvc / 鉴权拦截器
│       │   ├── controller/       # 接口层
│       │   ├── service/          # 业务层
│       │   ├── mapper/           # 数据访问层
│       │   ├── entity/           # 实体
│       │   ├── dto/              # 请求对象
│       │   ├── vo/               # 响应对象
│       │   └── util/             # Token / 微信登录 / 防重 / 单号
│       └── resources/
│           └── application.yml
├── miniapp/                      # 微信原生小程序
│   ├── app.js / app.json / app.wxss
│   ├── utils/                    # request / auth / config / util
│   ├── components/               # nav-bar / empty / popup / stepper / dish-card / load-more
│   ├── pages/                    # 首页 / 点单 / 购物车 / 预约 / 订单 / 我的 / 登录
│   └── images/                   # TabBar 图标（占位，请替换）
└── docs/
    ├── 01-product-features.md    # 产品功能清单
    ├── 02-api.md                 # 接口文档
    └── 03-deployment.md          # 部署说明 + 风险 + 上线清单
```

---

## 快速开始

### 1. 数据库

```bash
mysql -u root -p < sql/init.sql
```

### 2. 后端

```bash
# 修改 backend/src/main/resources/application.yml
# - 数据库地址 / 账号 / 密码
# - Redis 地址 / 密码
# - 微信小程序 AppID / AppSecret

cd backend
mvn clean package -DskipTests
java -jar target/restaurant-server-1.0.0.jar
```

### 3. 小程序

```bash
# 修改 miniapp/project.config.json → appid
# 修改 miniapp/utils/config.js → BASE_URL

# 微信开发者工具导入 miniapp/ 目录即可预览
```

---

## 必须替换的配置

| 位置 | 替换项 |
|------|--------|
| `backend/src/main/resources/application.yml` | `spring.datasource.url/username/password` |
| `backend/src/main/resources/application.yml` | `spring.redis.host/password` |
| `backend/src/main/resources/application.yml` | `restaurant.wx.app-id` |
| `backend/src/main/resources/application.yml` | `restaurant.wx.app-secret` |
| `miniapp/project.config.json` | `appid` |
| `miniapp/utils/config.js` | `BASE_URL` |
| `miniapp/images/tab-*.png` | TabBar 图标 |

---

## 核心特性

- **统一返回**：`Result<T>` 全局封装，状态码规范
- **全局异常**：业务异常 / 参数校验 / 系统异常统一捕获
- **参数校验**：JSR-303 `@Valid` + 友好提示
- **Token 鉴权**：Redis 存储会话，7 天有效期，自动续期
- **防重复提交**：Redis SETNX 幂等锁，60 秒窗口
- **越权防护**：所有数据查询强制校验 userId
- **现代 UI**：大圆角、柔和阴影、陶土色主色、清晰文字层级

---

## 技术栈

| 端 | 技术 |
|----|------|
| 后端 | Java 8 · SpringBoot 2.7 · MyBatis-Plus 3.5 · MySQL 8 · Redis · Druid · Hutool |
| 前端 | 微信原生小程序 · 自定义组件 · rpx 自适应 |

---

## 功能清单

| 模块 | 功能 |
|------|------|
| 用户 | 微信一键登录、个人信息、退出登录 |
| 首页 | 轮播、门店信息、公告、快捷入口、推荐菜品 |
| 点单 | 分类浏览、菜品规格、购物车、底部购物车条 |
| 购物车 | 数量增减、删除、清空、结算 |
| 预约 | 日期/时间段/人数、提交、预约记录、取消 |
| 订单 | 堂食/预点单、确认下单、列表筛选、详情、取消、模拟支付 |
| 我的 | 订单入口、预约入口、客服、门店信息 |

---

## 文档

- [产品功能清单](docs/01-product-features.md)
- [接口文档](docs/02-api.md)
- [部署说明 & 上线清单](docs/03-deployment.md)

---

## 安全说明

- 密码不落库（微信登录无密码），预留 BCrypt 扩展点
- 敏感接口（下单、预约）内置防重校验
- 所有业务查询强制 userId 过滤，防横向越权
- Token 存 Redis，不暴露用户敏感信息

---

## License

仅供学习与商用二次开发参考。
