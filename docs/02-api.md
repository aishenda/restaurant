# 中餐餐饮系统 — 接口文档

> Base URL：`http://localhost:8080/api`（生产替换为 HTTPS 域名）
> 鉴权：需登录接口在 Header 携带 `token: xxx`
> 统一返回：

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": { }
}
```

**状态码说明**

| code | 含义 |
|------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 未登录/登录过期 |
| 403 | 无权限 |
| 500 | 系统异常 |
| 5001+ | 业务错误 |

---

## 1. 用户模块

### 1.1 微信一键登录 `POST /user/login`（公开）

**请求体**
```json
{
  "code": "wx.login() 获取的 code",
  "nickname": "小明",
  "avatar": "https://...",
  "gender": 1
}
```

**响应**
```json
{
  "code": 200,
  "data": {
    "token": "a1b2c3...",
    "userId": 1,
    "newUser": true,
    "nickname": "小明",
    "avatar": "https://..."
  }
}
```

### 1.2 获取用户信息 `GET /user/info`（需登录）

**响应**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "nickname": "小明",
    "avatar": "https://...",
    "phone": "138xxxx0000",
    "gender": 1
  }
}
```

### 1.3 更新用户资料 `PUT /user/profile`（需登录）

```json
{
  "nickname": "新昵称",
  "avatar": "https://...",
  "phone": "13800138000",
  "gender": 1
}
```

### 1.4 退出登录 `POST /user/logout`（需登录）

Header 携带 token，后端删除 Redis 会话。

---

## 2. 公共数据（公开接口）

### 2.1 轮播图 `GET /banner/list`

```json
{
  "code": 200,
  "data": [
    { "id": 1, "title": "招牌菜推荐", "image": "https://...", "link": "/pages/menu/menu" }
  ]
}
```

### 2.2 菜品分类 `GET /category/list`

```json
{
  "code": 200,
  "data": [
    { "id": 1, "name": "招牌热菜", "icon": "" }
  ]
}
```

### 2.3 菜品列表 `GET /dish/list?categoryId=1`

categoryId 可选，为空返回全部。

```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "categoryId": 1,
      "name": "宫保鸡丁",
      "description": "鸡丁滑嫩...",
      "image": "https://...",
      "price": 38.00,
      "sales": 328,
      "isRecommend": 1,
      "specs": [
        { "id": 1, "name": "小份", "price": 38.00 },
        { "id": 2, "name": "大份", "price": 58.00 }
      ]
    }
  ]
}
```

### 2.4 推荐菜品 `GET /dish/recommend`

返回最多 6 个推荐菜品，结构同上。

### 2.5 菜品详情 `GET /dish/detail?id=1`

### 2.6 门店信息 `GET /config/store`

```json
{
  "code": 200,
  "data": {
    "storeName": "悦味轩·家常中餐",
    "storePhone": "400-888-6688",
    "storeAddress": "上海市静安区...",
    "businessHours": "10:30-21:30",
    "notice": "堂食满100减10",
    "timeSlots": ["11:00-11:30", "11:30-12:00", "..."],
    "minBookingDays": 0,
    "maxBookingDays": 30
  }
}
```

---

## 3. 购物车（需登录）

### 3.1 加入购物车 `POST /cart/add`

```json
{ "dishId": 1, "specId": 1, "quantity": 2 }
```

specId 可为 null。同菜品同规格自动累加数量。

### 3.2 更新数量 `PUT /cart/update`

```json
{ "id": 10, "quantity": 3 }
```

quantity=0 时删除该条。

### 3.3 删除 `DELETE /cart/delete?id=10`

### 3.4 清空 `DELETE /cart/clear`

### 3.5 购物车列表 `GET /cart/list`

```json
{
  "code": 200,
  "data": [
    {
      "id": 10,
      "dishId": 1,
      "specId": 1,
      "dishName": "宫保鸡丁",
      "specName": "小份",
      "image": "https://...",
      "price": 38.00,
      "quantity": 2,
      "subtotal": 76.00
    }
  ]
}
```

---

## 4. 预约（需登录）

### 4.1 创建预约 `POST /reservation/create`

> 敏感接口，内置防重复提交（60 秒内同一用户重复提交会拒绝）

```json
{
  "name": "张三",
  "phone": "13800138000",
  "peopleCount": 4,
  "reservationDate": "2026-12-20",
  "reservationTime": "18:00-18:30",
  "remark": "需要包间"
}
```

**响应**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "reservationNo": "YY20261214103000A1B2C3",
    "name": "张三",
    "phone": "13800138000",
    "peopleCount": 4,
    "reservationDate": "2026-12-20",
    "reservationTime": "18:00-18:30",
    "remark": "需要包间",
    "status": 0,
    "statusText": "待确认",
    "createTime": "2026-12-14 10:30:00"
  }
}
```

### 4.2 预约列表 `GET /reservation/page?status=0&page=1&pageSize=10`

status 可选，为空查全部。

**响应**
```json
{
  "code": 200,
  "data": {
    "page": 1,
    "pageSize": 10,
    "total": 3,
    "pages": 1,
    "records": []
  }
}
```

### 4.3 预约详情 `GET /reservation/detail?id=1`

### 4.4 取消预约 `POST /reservation/cancel?id=1&reason=用户取消`

仅待确认(0)/已确认(1)可取消。

**状态枚举**：0 待确认、1 已确认、2 已取消、3 已完成、4 已拒绝

---

## 5. 订单（需登录）

### 5.1 创建订单 `POST /order/create`

> 敏感接口，内置防重复提交

```json
{
  "orderType": 1,
  "reservationId": null,
  "tableNo": "A01",
  "peopleCount": 3,
  "remark": "少辣",
  "items": [
    { "dishId": 1, "specId": 1, "quantity": 2 },
    { "dishId": 2, "specId": null, "quantity": 1 }
  ]
}
```

- orderType=1 堂食点单；orderType=2 预点单（必须传 reservationId）
- 价格以后端计算为准，不接受前端传价

**响应**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "orderNo": "DD20261214103000A1B2C3",
    "orderType": 1,
    "totalAmount": 104.00,
    "discountAmount": 0.00,
    "payAmount": 104.00,
    "payStatus": 0,
    "orderStatus": 0,
    "tableNo": "A01",
    "peopleCount": 3,
    "remark": "少辣",
    "createTime": "2026-12-14 10:30:00",
    "items": [
      {
        "dishId": 1,
        "dishName": "宫保鸡丁",
        "specName": "小份",
        "image": "https://...",
        "price": 38.00,
        "quantity": 2,
        "subtotal": 76.00
      }
    ]
  }
}
```

### 5.2 订单列表 `GET /order/page?orderStatus=0&page=1&pageSize=10`

### 5.3 订单详情 `GET /order/detail?id=1`

### 5.4 取消订单 `POST /order/cancel?id=1&reason=用户取消`

仅待确认/已确认可取消。

### 5.5 模拟支付 `POST /order/pay?id=1`

> ⚠️ 演示用接口。生产环境请对接微信支付统一下单 + 支付回调。

**状态枚举**
- orderStatus：0 待确认、1 已确认、2 制作中、3 已完成、4 已取消
- payStatus：0 未支付、1 已支付、2 已退款
- orderType：1 堂食点单、2 预点单

---

## 6. 错误码

| code | msg | 说明 |
|------|-----|------|
| 5001 | 用户不存在 | |
| 5002 | 登录失败 | code2session 失败 |
| 5003 | 登录凭证无效 | |
| 5004 | 请勿重复提交 | 阆等接口 60s 内重复提交 |
| 5005 | 购物车为空 | |
| 5006 | 菜品已下架 | |
| 5007 | 订单状态不允许此操作 | |
| 5008 | 该时段已约满 | 预留 |
| 5009 | 预约状态不允许此操作 | |
| 5010 | 库存不足 | 预留 |
