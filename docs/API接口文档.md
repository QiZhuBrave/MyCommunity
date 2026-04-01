# 社区便民服务系统 - API接口文档

## 基本信息

- **Base URL**: `http://localhost:8080`
- **认证方式**: JWT Token（Header: `Authorization`）
- **响应格式**: JSON

## 统一响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

### 响应状态码

| 状态码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 500 | 操作失败 |
| 1001 | 未登录或登录已过期 |
| 1002 | 无权限访问 |
| 1003 | Token无效 |
| 1004 | 验证码错误 |
| 1005 | 验证码已过期 |
| 2001 | 用户不存在 |
| 2004 | 余额不足 |
| 3002 | 认证未通过 |
| 3003 | 保证金未缴纳 |
| 4001 | 订单不存在 |
| 4002 | 订单状态错误 |

---

## 1. 认证接口

### 1.1 发送验证码

**接口**: `POST /api/auth/sendCode`

**说明**: 发送短信验证码到指定手机号

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| phone | String | 是 | 手机号 |

**请求示例**:
```bash
POST /api/auth/sendCode?phone=13800138000
```

**响应示例**:
```json
{
  "code": 200,
  "message": "验证码已发送",
  "data": null
}
```

**注意**: 验证码会输出在后端控制台，有效期5分钟

---

### 1.2 验证码登录

**接口**: `POST /api/auth/login`

**说明**: 使用手机号和验证码登录，如果用户不存在则自动注册

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| phone | String | 是 | 手机号 |
| code | String | 是 | 验证码 |

**请求示例**:
```bash
POST /api/auth/login?phone=13800138000&code=123456
```

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIiwiaWF0IjoxNzA5MjA..."
  }
}
```

**说明**:
- 新用户注册自动赠送1000虚拟币
- Token有效期7天

---

### 1.3 退出登录

**接口**: `POST /api/auth/logout`

**说明**: 退出登录，清除Token

**请求头**:
```
Authorization: your_token_here
```

**响应示例**:
```json
{
  "code": 200,
  "message": "退出成功",
  "data": null
}
```

---

## 2. 用户接口

### 2.1 获取用户信息

**接口**: `GET /api/user/info`

**说明**: 获取当前登录用户的信息

**请求头**:
```
Authorization: your_token_here
```

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "phone": "13800138000",
    "nickname": "用户8000",
    "avatar": null,
    "userType": 0,
    "balance": 1000.00,
    "status": 0,
    "createTime": "2026-03-31 10:00:00"
  }
}
```

**字段说明**:
- `userType`: 0=普通用户，1=服务者
- `balance`: 虚拟钱包余额
- `status`: 0=正常，1=禁用

---

### 2.2 更新用户信息

**接口**: `PUT /api/user/update`

**说明**: 更新用户昵称、头像、邮箱

**请求头**:
```
Authorization: your_token_here
```

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| nickname | String | 否 | 昵称 |
| avatar | String | 否 | 头像URL |
| email | String | 否 | 邮箱 |

**响应示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": null
}
```

---

## 3. 订单接口

### 3.1 创建订单

**接口**: `POST /api/order/create`

**说明**: 发布跑腿订单

**请求头**:
```
Authorization: your_token_here
```

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| title | String | 是 | 订单标题 |
| description | String | 是 | 订单描述 |
| pickupAddress | String | 否 | 取件地址 |
| deliveryAddress | String | 是 | 送达地址 |
| contactPhone | String | 是 | 联系电话 |
| amount | BigDecimal | 是 | 订单金额 |

**请求示例**:
```bash
POST /api/order/create
  ?title=帮我取快递
  &description=快递在菜鸟驿站
  &deliveryAddress=XX小区1号楼
  &contactPhone=13800138000
  &amount=5.00
```

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "orderNo": "ORD20260331100000001234",
    "userId": 1,
    "title": "帮我取快递",
    "amount": 5.00,
    "status": 0,
    "createTime": "2026-03-31 10:00:00"
  }
}
```

**订单状态**:
- 0: 待接单
- 1: 已接单
- 2: 服务中
- 3: 待确认
- 4: 已完成
- 5: 已取消

---

### 3.2 接单

**接口**: `POST /api/order/accept`

**说明**: 服务者接单

**请求头**:
```
Authorization: your_token_here
```

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| orderId | Long | 是 | 订单ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "接单成功",
  "data": null
}
```

**注意**:
- 必须已完成认证且缴纳保证金
- 不能接自己发布的订单
- 接单后会自动扣除发单者的订单金额

---

### 3.3 上传服务凭证

**接口**: `POST /api/order/uploadProof`

**说明**: 服务者上传服务完成凭证（照片）

**请求头**:
```
Authorization: your_token_here
```

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| orderId | Long | 是 | 订单ID |
| proofImages | String | 是 | 凭证图片URL（JSON数组字符串） |

**请求示例**:
```bash
POST /api/order/uploadProof
  ?orderId=1
  &proofImages=["http://localhost:8080/upload/xxx.jpg"]
```

**响应示例**:
```json
{
  "code": 200,
  "message": "凭证上传成功",
  "data": null
}
```

---

### 3.4 确认完成

**接口**: `POST /api/order/confirm`

**说明**: 发单者确认订单完成

**请求头**:
```
Authorization: your_token_here
```

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| orderId | Long | 是 | 订单ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "订单已完成",
  "data": null
}
```

**说明**: 确认后订单金额会转入服务者账户

---

### 3.5 取消订单

**接口**: `POST /api/order/cancel`

**说明**: 取消订单（仅待接单状态可取消）

**请求头**:
```
Authorization: your_token_here
```

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| orderId | Long | 是 | 订单ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "订单已取消",
  "data": null
}
```

---

### 3.6 查询订单详情

**接口**: `GET /api/order/detail`

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| orderId | Long | 是 | 订单ID |

**响应示例**:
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
    "description": "快递在菜鸟驿站",
    "deliveryAddress": "XX小区1号楼",
    "contactPhone": "13800138000",
    "amount": 5.00,
    "status": 4,
    "proofImages": "[\"http://localhost:8080/upload/xxx.jpg\"]",
    "createTime": "2026-03-31 10:00:00",
    "completeTime": "2026-03-31 11:00:00"
  }
}
```

---

### 3.7 我发布的订单

**接口**: `GET /api/order/myOrders`

**请求头**:
```
Authorization: your_token_here
```

**响应示例**:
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
      "status": 0,
      "createTime": "2026-03-31 10:00:00"
    }
  ]
}
```

---

### 3.8 我接的订单

**接口**: `GET /api/order/myAccepted`

**请求头**:
```
Authorization: your_token_here
```

**响应示例**: 同上

---

### 3.9 可接单列表

**接口**: `GET /api/order/available`

**说明**: 查询所有待接单的订单

**响应示例**: 同上

---

## 4. 认证接口

### 4.1 提交认证

**接口**: `POST /api/certification/submit`

**说明**: 提交身份证认证

**请求头**:
```
Authorization: your_token_here
```

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| frontUrl | String | 是 | 身份证正面照URL |
| backUrl | String | 是 | 身份证背面照URL |

**响应示例**:
```json
{
  "code": 200,
  "message": "认证提交成功",
  "data": null
}
```

**说明**:
- 当前使用模拟OCR识别
- 自动审核通过
- 用户类型自动变更为服务者

---

### 4.2 缴纳保证金

**接口**: `POST /api/certification/deposit`

**说明**: 缴纳100元保证金

**请求头**:
```
Authorization: your_token_here
```

**响应示例**:
```json
{
  "code": 200,
  "message": "保证金缴纳成功",
  "data": null
}
```

**说明**:
- 必须先完成认证
- 从虚拟钱包扣除100元
- 缴纳后才能接单

---

### 4.3 查询认证状态

**接口**: `GET /api/certification/status`

**请求头**:
```
Authorization: your_token_here
```

**响应示例**:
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
    "depositAmount": 100.00,
    "createTime": "2026-03-31 10:00:00"
  }
}
```

**字段说明**:
- `status`: 0=待认证，1=已认证，2=认证失败
- `depositStatus`: 0=未缴纳，1=已缴纳

---

## 5. 钱包接口

### 5.1 充值

**接口**: `POST /api/wallet/recharge`

**说明**: 虚拟钱包充值

**请求头**:
```
Authorization: your_token_here
```

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| amount | BigDecimal | 是 | 充值金额 |

**响应示例**:
```json
{
  "code": 200,
  "message": "充值成功",
  "data": null
}
```

---

### 5.2 交易记录

**接口**: `GET /api/wallet/transactions`

**请求头**:
```
Authorization: your_token_here
```

**响应示例**:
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
      "description": "虚拟钱包充值",
      "createTime": "2026-03-31 10:00:00"
    }
  ]
}
```

**交易类型**:
- 1: 充值
- 2: 订单支付
- 3: 订单收入
- 4: 保证金缴纳
- 5: 保证金退还

---

## 6. 评价接口

### 6.1 提交评价

**接口**: `POST /api/evaluation/submit`

**请求头**:
```
Authorization: your_token_here
```

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| orderId | Long | 是 | 订单ID |
| rating | Integer | 是 | 评分（1-5星） |
| content | String | 是 | 评价内容 |
| images | String | 否 | 评价图片（JSON数组） |

**响应示例**:
```json
{
  "code": 200,
  "message": "评价成功",
  "data": null
}
```

---

### 6.2 评价列表

**接口**: `GET /api/evaluation/list`

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| providerId | Long | 是 | 服务者ID |

**响应示例**:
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
      "content": "服务很好",
      "createTime": "2026-03-31 11:00:00"
    }
  ]
}
```

---

## 7. 文件接口

### 7.1 上传图片

**接口**: `POST /api/file/upload`

**说明**: 上传图片文件

**请求头**:
```
Content-Type: multipart/form-data
```

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| file | File | 是 | 图片文件 |

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "url": "http://localhost:8080/upload/xxx.jpg"
  }
}
```

**说明**:
- 支持的格式：jpg, jpeg, png, gif
- 最大文件大小：10MB
- 图片保存在 `backend/upload/` 目录

---

## 8. 管理员接口

### 8.1 管理员登录

**接口**: `POST /api/admin/login`

**说明**: 管理员登录（不需要Token）

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |

**请求示例**:
```bash
POST /api/admin/login?username=admin&password=admin123
```

**响应示例**:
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

### 8.2 用户列表

**接口**: `GET /api/admin/users`

**请求头**:
```
Authorization: admin_token_here
```

**响应示例**:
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
      "status": 0,
      "createTime": "2026-03-31 10:00:00"
    }
  ]
}
```

---

### 8.3 订单列表

**接口**: `GET /api/admin/orders`

**请求头**:
```
Authorization: admin_token_here
```

**响应示例**: 返回所有订单列表

---

### 8.4 认证记录

**接口**: `GET /api/admin/certifications`

**请求头**:
```
Authorization: admin_token_here
```

**响应示例**: 返回所有认证记录

---

### 8.5 禁用/启用用户

**接口**: `PUT /api/admin/user/status`

**请求头**:
```
Authorization: admin_token_here
```

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| userId | Long | 是 | 用户ID |
| status | Integer | 是 | 状态（0=正常，1=禁用） |

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

---

## 外部API调用

### 阿里云短信API

**URL**: `https://gyytz.market.alicloudapi.com/sms/smsSend`

**请求方式**: POST

**请求头**:
```
Authorization: APPCODE 25f65fb0ccde4234827692a647e9cfbc
Content-Type: application/x-www-form-urlencoded
```

**请求参数**:
| 参数 | 说明 |
|------|------|
| mobile | 手机号 |
| param | 验证码 |
| tpl_id | 模板ID |

---

## 附录

### 完整业务流程示例

#### 1. 用户注册登录
```bash
# 1. 发送验证码
POST /api/auth/sendCode?phone=13800138000

# 2. 登录
POST /api/auth/login?phone=13800138000&code=123456
# 返回token

# 3. 获取用户信息
GET /api/user/info
Header: Authorization: {token}
```

#### 2. 成为服务者
```bash
# 1. 上传身份证照片
POST /api/file/upload
Body: file=身份证正面.jpg
# 返回frontUrl

POST /api/file/upload
Body: file=身份证背面.jpg
# 返回backUrl

# 2. 提交认证
POST /api/certification/submit?frontUrl={url1}&backUrl={url2}

# 3. 充值（如果余额不足）
POST /api/wallet/recharge?amount=100

# 4. 缴纳保证金
POST /api/certification/deposit
```

#### 3. 发布和完成订单
```bash
# 用户A：发布订单
POST /api/order/create
  ?title=帮我取快递
  &description=快递在菜鸟驿站
  &deliveryAddress=XX小区1号楼
  &contactPhone=13800138000
  &amount=5.00

# 服务者B：接单
POST /api/order/accept?orderId=1

# 服务者B：上传凭证
POST /api/order/uploadProof
  ?orderId=1
  &proofImages=["http://localhost:8080/upload/xxx.jpg"]

# 用户A：确认完成
POST /api/order/confirm?orderId=1

# 用户A：提交评价
POST /api/evaluation/submit
  ?orderId=1
  &rating=5
  &content=服务很好
```