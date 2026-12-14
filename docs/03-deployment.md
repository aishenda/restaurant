# 中餐餐饮系统 — 部署说明 & 上线检查清单

---

## 一、环境要求

| 组件 | 版本要求 |
|------|----------|
| JDK | 1.8+ |
| Maven | 3.6+ |
| MySQL | 8.0+（5.7 兼容，需调整 SQL 时间函数） |
| Redis | 5.0+ |
| Node / 无 | 小程序无需 Node |
| 微信开发者工具 | 最新稳定版 |

---

## 二、数据库部署

```bash
# 1. 登录 MySQL
mysql -u root -p

# 2. 执行初始化脚本（自动建库建表 + 种子数据）
source /path/to/sql/init.sql
```

或命令行：

```bash
mysql -u root -p < sql/init.sql
```

验证：

```sql
USE restaurant_db;
SHOW TABLES;
SELECT COUNT(*) FROM biz_dish;   -- 应为 22
SELECT COUNT(*) FROM biz_category; -- 应为 6
```

---

## 三、后端部署

### 3.1 修改配置

编辑 `backend/src/main/resources/application.yml`，替换以下占位：

```yaml
spring:
  datasource:
    url: jdbc:mysql://你的数据库地址:3306/restaurant_db?...   # ← 替换
    username: 你的数据库账号                                   # ← 替换
    password: 你的数据库密码                                   # ← 替换
  redis:
    host: 你的Redis地址                                       # ← 替换
    password: 你的Redis密码（无密码留空）                      # ← 替换

restaurant:
  wx:
    app-id: 你的小程序AppID                                   # ← 替换
    app-secret: 你的小程序AppSecret                           # ← 替换
```

### 3.2 编译打包

```bash
cd backend
mvn clean package -DskipTests
```

生成 `target/restaurant-server-1.0.0.jar`

### 3.3 本地运行

```bash
java -jar target/restaurant-server-1.0.0.jar
```

启动成功后访问：`http://localhost:8080/api/config/store`

### 3.4 服务器部署（systemd）

```bash
# 上传 jar
scp target/restaurant-server-1.0.0.jar user@server:/opt/restaurant/

# 创建服务
sudo tee /etc/systemd/system/restaurant.service <<EOF
[Unit]
Description=Restaurant Server
After=network.target mysql.service redis.service

[Service]
User=www
WorkingDirectory=/opt/restaurant
ExecStart=/usr/bin/java -jar restaurant-server-1.0.0.jar --spring.profiles.active=prod
Restart=always
RestartSec=5

[Install]
WantedBy=multi-user.target
EOF

sudo systemctl daemon-reload
sudo systemctl enable restaurant
sudo systemctl start restaurant
```

### 3.5 Nginx 反向代理（HTTPS）

```nginx
server {
    listen 443 ssl http2;
    server_name api.yourdomain.com;

    ssl_certificate     /etc/ssl/certs/api.yourdomain.com.pem;
    ssl_certificate_key /etc/ssl/private/api.yourdomain.com.key;

    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}

# 强制跳转 HTTPS
server {
    listen 80;
    server_name api.yourdomain.com;
    return 301 https://$host$request_uri;
}
```

---

## 四、小程序部署

### 4.1 修改配置

1. `miniapp/project.config.json` → `appid` 改为你的小程序 AppID
2. `miniapp/utils/config.js` → `BASE_URL` 改为你的后端 HTTPS 地址

```js
BASE_URL: 'https://api.yourdomain.com/api'
```

### 4.2 微信后台配置

登录 [微信公众平台](https://mp.weixin.qq.com/)：

1. **开发 → 开发管理 → 开发设置 → 服务器域名**
   - request 合法域名：`https://api.yourdomain.com`
   - uploadFile 合法域名：（如需上传图片）
   - downloadFile 合法域名：图片 CDN 域名

2. **开发 → 开发管理 → 开发设置 → AppSecret**
   - 重置并保存到后端 `application.yml`

3. **设置 → 服务内容声明 → 用户隐私保护指引**
   - 填写收集的信息：微信昵称、头像、手机号（如有）
   - 必须先填写隐私协议才能上线审核

### 4.3 预览与上传

1. 打开微信开发者工具，导入 `miniapp` 目录
2. 填入 AppID
3. 预览 / 真机调试
4. 点击「上传」→ 填写版本号
5. 微信后台 → 版本管理 → 提交审核 → 发布

### 4.4 TabBar 图标

`miniapp/images/tab-*.png` 为占位图标（圆形色块），请替换为你的设计图标（81×81px，透明底 PNG）。

---

## 五、验证清单

```bash
# 后端接口连通性
curl https://api.yourdomain.com/api/config/store
# 应返回 code:200 与门店信息

curl https://api.yourdomain.com/api/dish/list
# 应返回菜品列表

# 微信登录（需真实 code）
curl -X POST https://api.yourdomain.com/api/user/login \
  -H "Content-Type: application/json" \
  -d '{"code":"wx_login_code"}'
```

---

## 六、项目风险点

| 风险 | 等级 | 说明 | 缓解措施 |
|------|------|------|----------|
| **AppSecret 泄露** | 高 | Secret 硬编码在 yml 中 | 使用环境变量/配置中心；定期重置 |
| **接口未限流** | 中 | 高并发下可能被打爆 | Nginx limit_req / 网关限流 |
| **越权访问** | 中 | 所有数据查询已按 userId 过滤 | 已实现；仍需渗透测试 |
| **模拟支付** | 高 | `POST /order/pay` 为假支付 | 上线前必须接入微信支付 |
| **无库存/座位控制** | 中 | 预约时段可超量 | 后续加 Redis 库存计数 |
| **图片 CDN 不稳定** | 低 | 当前使用 Unsplash 占位图 | 替换为自有 OSS/CDN |
| **无后台管理系统** | 中 | 菜品上下架只能改数据库 | 后续增加管理端 |
| **SQL 注入** | 低 | MyBatis-Plus 参数化查询 | 保持不用 ${} 拼接 |
| **日志含敏感信息** | 低 | 打印 SQL/手机号 | 生产关闭 MyBatis stdout，脱敏手机号 |
| **微信审核** | 中 | 餐饮类需食品经营许可类目 | 提前准备资质，类目选「生活服务-餐饮」 |

---

## 七、上线前检查清单

### 域名与证书
- [ ] 已购买并备案域名（微信要求 ICP 备案）
- [ ] HTTPS 证书有效（微信小程序仅支持 HTTPS）
- [ ] TLS 版本 ≥ 1.2
- [ ] 证书到期监控

### 微信小程序后台
- [ ] AppID / AppSecret 已配置且无泄露
- [ ] request 合法域名已配置
- [ ] downloadFile / uploadFile 域名已配置（如需）
- [ ] 业务域名已配置（如需 web-view）
- [ ] 隐私保护指引已填写并生效
- [ ] 服务类目正确（生活服务-餐饮）
- [ ] 食品经营许可证已上传（如类目要求）

### 后端服务
- [ ] 数据库密码强密码，仅内网访问
- [ ] Redis 设置密码，仅内网访问
- [ ] 生产日志级别 info，不打印敏感数据
- [ ] 数据库定期备份（每日全量 + binlog）
- [ ] 服务器防火墙仅开放 80/443/22
- [ ] JVM 内存参数合理（-Xms1g -Xmx2g）

### 功能验证
- [ ] 微信一键登录正常
- [ ] 菜品浏览、加购正常
- [ ] 预约提交正常
- [ ] 下单、支付流程正常
- [ ] 订单/预约列表分页正常
- [ ] 空状态、错误提示正常
- [ ] iOS / Android 真机兼容测试
- [ ] 弱网 / 断网提示正常

### 法务合规
- [ ] 用户协议页面已配置
- [ ] 隐私政策页面已配置
- [ ] 收集信息明示（昵称/头像/手机号）
- [ ] 未成年人保护说明（如需要）

---

## 八、常见问题

**Q：登录报 401？**
A：检查 AppID/AppSecret 是否正确，服务器能否访问 `https://api.weixin.qq.com`。

**Q：跨域报错？**
A：后端已开启 CORS；生产建议统一走 Nginx 同域代理。

**Q：图片不显示？**
A：种子数据使用 Unsplash 图片，需外网访问；请替换为自有图片地址。

**Q：如何加管理员后台？**
A：本期数据通过 SQL 维护。建议后续基于 RBAC 增加 admin 模块。
