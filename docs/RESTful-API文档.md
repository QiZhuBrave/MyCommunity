# 社区便民服务系统 - RESTful API 文档

## 基本信息

- **Base URL**: `http://localhost:8080`
- **认证方式**: JWT Token（Header: `Authorization`）
- **请求格式**: JSON
- **响应格式**: JSON

## 统一响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

### 响应明 |
|--------|------|
| 200 | 操作成功 |
| 500 | 操作失败 |
| 1001 | 未登录或登录已过期 |
| 1003 | Token无效 |
| 1004 | 验证码错误 |
| 2004 | 余额不足 |
| 3002 | 认证未通过 |
| 4001 | 订单不存在 |

---

## 1. 认证接口 (/api/auth)

### 1.1 发送验证码

```http
POST /api/auth/codes
Content-Type: application/json

{
  "phone": "13800138000"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "验证码已发送",
  "data": null
}
```

---

### 1.2 登录（创建会话）

```http
POST /api/auth/sessions
Content-Type: application/json

{
  "phone": "13800138000",
  "code": "123456"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```

---

### 1.3 退出登录（删除会话）

```http
DELETE /api/auth/sessions
Authorization: your_token_here
```

**响应**:
```json
{
  "code": 200,
  "message": "退出成功",
  "data": null
}
```

---

## 2. 用户接口 (/api/users)

### 2.1 获取当前用户信息

```http
GET /api/users/me
Authorization: your_token_here
```

**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "phone": "13800138000",
    "nickname": "用户8000",
    "userType": 0,
    "balance": 1000.00,
    "status": 0
  }
}
```

---

### 2.2 更新当前用户信息

```http
PUT /api/users/me
Authorization: your_token_here
Content-Type: application/json

{
  "nickname": "新昵称",
  "avatar": "头像URL",
  "email": "email@example.com"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": null
}
```

---

## 3. 订单接口 (/api/orders)

### 3.1 创建订单

```http
POST /api/orders
Authorization: your_token_here
Content-Type: application/json

{
  "title": "帮我取快递",
  "description": "快递在菜鸟驿站",
  "pickupAddress": "菜鸟驿站",
  "deliveryAddress": "XX小区1号楼",
  "contactPhone": "13800138000",
  "amount": 5.00
}
```

**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "orderNo": "ORD20260331100000001234",
    "title": "帮我取快递",
    "amount": 5.00,
    "status": 0
  }
}
```

---

### 3.2 查询订单详情

```http
GET /api/orders/{id}
Authorization: your_token_here
```

**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "orderNo": "ORD20260331100000001234",
    "userId": 1,
    "providerId": 2,
    "title": "帮我取快递",
    "amount": 5.00,
    "status": 4
  }
}
```

---

### 3.3 查询订单列表

```http
# 我发布的订单（默认）
GET /api/orders
Authorization: your_token_here

# 我接的订单
GET /api/orders?type=accepted
Authorization: your_token_here

# 可接单列表
GET /api/orders?type=available
Authorization: your_token_here
```

**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "orderNo": "ORD20260331100000001234",
      "title": "帮我取快递",
      "amount": 5.00,
      "status": 0
    }
  ]
}
```

---

### 3.4 接单

```http
PUT /api/orders/{id}/accept
Authorization: your_token_here
```

**响应**:
```json
{
  "code": 200,
  "message": "接单成功",
  "data": null
}
```

---

### 3.5 上传服务凭证

```http
PUT /api/orders/{id}/proof
Authorization: your_token_here
Content-Type: application/json

{
  "proofImages": "[\"http://localhost:8080/upload/xxx.jpg\"]"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "凭证上传成功",
  "data": null
}
```

---

### 3.6 确认完成

```http
PUT /api/orders/{id}/complete
Authorization: your_token_here
```

**响应**:
```json
{
  "code": 200,
  "message": "订单已完成",
  "data": null
}
```

---

### 3.7 取消订单

```http
DELETE /api/orders/{id}
Authorization: your_token_here
```

**响应**:
```json
{
  "code": 200,
  "message": "订单已取消",
  "data": null
}
```

---

## 4. 认证接口 (/api/certifications)

### 4.1 提交认证

```http
POST /api/certifications
Authorization: your_token_here
Content-Type: application/json

{
  "frontUrl": "http://localhost:8080/upload/front.jpg",
  "backUrl": "http://localhost:8080/upload/back.jpg"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "认证提交成功",
  "data": null
}
```

---

### 4.2 查询当前用户认证状态

```http
GET /api/certifications/me
Authorization: your_token_here
```

**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "userId": 1,
    "realName": "张三",
    "status": 1,
    "depositStatus": 1,
    "depositAmount": 100.00
  }
}
```

---

### 4.3 缴纳保证金

```http
PUT /api/certifications/me/deposit
Authorization: your_token_here
```

**响应**:
```json
{
  "code": 200,
  "message": "保证金缴纳成功",
  "data": null
}
```

---

## 5. 钱包接口 (/api/wallets)

### 5.1 充值

```http
POST /api/wallets/me/recharge
Authorization: your_token_here
Content-Type: application/json

{
  "amount": 100.00
}
```

**响应**:
```json
{
  "code": 200,
  "message": "充值成功",
  "data": null
}
```

---

### 5.2 查询交易记录

```http
GET /api/wallets/me/transactions
Authorization: your_token_here
```

**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "userId": 1,
      "type": 1,
      "amount": 1000.00,
      "balanceBefore": 0.00,
      "balanceAfter": 1000.00,
      "description": "虚拟钱包充值"
    }
  ]
}
```

---

## 6. 评价接口 (/api/evaluations)

### 6.1 提交评价

```http
POST /api/evaluations
Authorization: your_token_here
Content-Type: application/json

{
  "orderId": 1,
  "rating": 5,
  "content": "服务很好",
  "images": "[\"url1\", \"url2\"]"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "评价成功",
  "data": null
}
```

---

### 6.2 查询服务者的评价列表

```http
GET /api/evaluations?providerId=2
```

**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "orderId": 1,
      "userId": 1,
      "providerId": 2,
      "rating": 5,
      "content": "服务很好"
    }
  ]
}
```

---

## 7. 文件接口 (/api/file)

### 7.1 上传图片

```http
POST /api/file/upload
Content-Type: multipart/form-data

file: [binary data]
```

**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "url": "http://localhost:8080/upload/xxx.jpg"
  }
}
```

---

## 8. 管理员接口 (/api/admin)

### 8.1 管理员登录

```http
POST /api/admin/sessions
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```

---

### 8.2 查询所有用户

```http
GET /api/admin/users
Authorization: admin_token_here
```

**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "phone": "13800138000",
      "nickname": "用户8000",
      "userType": 0,
      "balance": 1000.00,
      "status": 0
    }
  ]
}
```

---

### 8.3 更新用户状态

```http
PUT /api/admin/users/{id}/status
Authorization: admin_token_here
Content-Type: application/json

{
  "status": 1
}
```

**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

---

### 8.4 查询所有订单

```http
GET /api/admin/orders
Authorization: admin_token_here
```

---

### 8.5 查询所有认证记录

```http
GET /api/admin/certifications
Authorization: admin_token_here
```

---

## RESTful 设计原则总结

### 1. 资源命名
- ✅ 使用复数名词：`/api/orders`、`/api/users`
- ✅ 使用路径参数：`/api/orders/{id}`
- ✅ 使用查询参数：`/api/orders?type=available`

### 2. HTTP 方法
- `GET`：查询资源
- `POST`：创建资源
- `PUT`：更新资源（完整更新）
- `PATCH`：更新资源（部分更新）
- `DELETE`：删除资源

### 3. 状态码
- `200 OK`：成功
- `201 Created`：创建成功
- `204 No Content`：删除成功
- `400 Bad Request`：参数错误
- `401 Unauthorized`：未认证
- `403 Forbidden`：无权限
- `404 Not Found`：资源不存在
- `500 Internal Server Error`：服务器错误

### 4. URL 设计对比

| 功能 | 非RESTful | RESTful |
|------|-----------|---------|
| 创建订单 | POST /api/order/create | POST /api/orders |
| 查询订单 | GET /api/order/detail?id=1 | GET /api/orders/1 |
| 接单 | POST /api/order/accept | PUT /api/orders/1/accept |
| 取消订单 | POST /api/order/cancel | DELETE /api/orders/1 |
| 我的订单 | GET /api/order/myOrders | GET /api/orders?type=my |

---

## 完整业务流程示例

### 1. 用户注册登录

```bash
# 1. 发送验证码
curl -X POST http://localhost:8080/api/auth/codes \
  -H "Content-Type: application/json" \
  -d '{"phone":"13800138000"}'

# 2. 登录
curl -X POST http://localhost:8080/api/auth/sessions \
  -H "Content-Type: application/json" \
  -d '{"phone":"13800138000","code":"123456"}'

# 返回token
```

### 2. 成为服务者

```bash
# 1. 上传身份证
curl -X POST http://localhost:8080/api/file/upload \
  -F "file=@idcard_front.jpg"

# 2. 提交认证
curl -X POST http://localhost:8080/api/certifications \
  -H "Authorization: your_token" \
  -H "Content-Type: application/json" \
  -d '{"frontUrl":"url1","backUrl":"url2"}'

# 3. 充值
curl -X POST http://localhost:8080/api/wallets/me/recharge \
  -H "Authorization: your_token" \
  -H "Content-Type: application/json" \
  -d '{"amount":100}'

# 4. 缴纳保证金
curl -X PUT http://localhost:8080/api/certifications/me/deposit \
  -H "Authorization: your_token"
```

### 3. 发布和完成订单

```bash
# 用户A：创建订单
curl -X POST http://localhost:8080/api/orders \
  -H "Authorization: token_a" \
  -H "Content-Type: application/json" \
  -d '{
    "title":"帮我取快递",
    "description":"快递在菜鸟驿站",
    "deliveryAddress":"XX小区1号楼",
    "contactPhone":"13800138000",
    "amount":5.00
  }'

# 服务者B：接单
curl -X PUT http://localhost:8080/api/orders/1/accept \
  -H "Authorization: token_b"

# 服务者B：上传凭证
curl -X PUT http://localhost:8080/api/orders/1/proof \
  -H "Authorization: token_b" \
  -H "Content-Type: application/json" \
  -d '{"proofImages":"[\"url\"]"}'

# 用户A：确认完成
curl -X PUT http://localhost:8080/api/orders/1/complete \
  -H "Authorization: token_a"

# 用户A：提交评价
curl -X POST http://localhost:8080/api/evaluations \
  -H "Authorization: token_a" \
  -H "Content-Type: application/json" \
  -d '{
    "orderId":1,
    "rating":5,
    "content":"服务很好"
  }'
```

---

## 测试工具推荐

- **Postman**：图形化接口测试工具
- **Apifox**：国产接口测试工具
- **curl**：命令行工具
- **HTTPie**：更友好的命令行工具

---

## 注意事项

1. **所有需要认证的接口都需要在Header中携带Token**
2. **POST/PUT请求需要设置Content-Type: application/json**
3. **文件上传使用multipart/form-data**
4. **验证码会输出在后端控制台**
5. **新用户注册自动赠送1000虚拟币**