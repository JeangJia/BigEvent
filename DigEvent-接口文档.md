# DigEvent 接口文档

| 项目       | 内容                                                   |
| ---------- | ------------------------------------------------------ |
| 项目名称   | DigEvent(大事件 · 个人文章管理平台)                    |
| 文档版本   | v1.2                                                   |
| 编写日期   | 2026-12-12                                             |
| 后端技术栈 | Spring Boot 3 + MyBatis-Plus + MySQL 8 + JWT           |
| 参考实现   | `BigEvent-backend`(`com.jeang.bigeventbackend`)        |
| 前端工程   | `BigEvent-frontend`(Vue 3 + TypeScript + Element Plus) |
| 目标工程   | `backend`(`com.jeang`,默认端口 8080)                   |

> 本文档参考黑马程序员「大事件」教学项目的业务模型(用户 — 分类 — 文章),接口路径、字段名和错误提示均按现有前端(`BigEvent-frontend`)与参考实现(`BigEvent-backend`)的实际调用整理.
>
> 标注 `P0` 的接口前端已对<mark></mark>接,必须实现;`P1` 为完善功能新增,建议实现;`P2` 为可选扩展.所有路径均为后端真实路径,**不含**前端代理前缀 `/api`.

---

## 目录

- [1. 项目概述](#1-项目概述)
- [2. 通用约定](#2-通用约定)
- [3. 数据模型](#3-数据模型)
- [4. 接口总览](#4-接口总览)
- [5. 用户模块](#5-用户模块)
- [6. 分类模块](#6-分类模块)
- [7. 文章模块](#7-文章模块)
- [8. 门户接口](#8-门户接口)
- [9. 统计模块](#9-统计模块)
- [10. 文件上传](#10-文件上传)
- [11. 扩展模块(可选)](#11-扩展模块可选)
- [12. 典型业务流程](#12-典型业务流程)
- [13. 实现注意事项](#13-实现注意事项)
- [14. 附录](#14-附录)

---

## 1. 项目概述

### 1.1 业务定位

| 角色           | 能力                                                                               |
| -------------- | ---------------------------------------------------------------------------------- |
| 登录用户(作者) | 管理自己的分类与文章:增删改查、草稿/发布切换、维护昵称邮箱头像、修改密码、注销账号 |
| 游客           | 浏览全站已发布文章(门户),查看文章详情;扩展后可在登录状态下评论、点赞、收藏         |

权限边界:

1. 所有写操作只作用于 token 对应的当前用户.
2. 文章、分类的查询与修改均带 `create_user = 当前用户ID` 条件,越权访问统一返回「不存在或无权…」,不区分「不存在」和「无权限」.
3. `createUser` 由服务端从 token 中获取,**不接受前端传入**.

### 1.2 接口优先级

| 级别 | 含义                       | 数量 |
| ---- | -------------------------- | ---- |
| P0   | 前端已对接,必须实现        | 18   |
| P1   | 完善项目功能,建议实现      | 7    |
| P2   | 可选扩展(评论、点赞、收藏) | 9    |

### 1.3 与参考实现的差异

| #   | 差异                                                                                            | 处理建议                                    |
| --- | ----------------------------------------------------------------------------------------------- | ------------------------------------------- |
| 1   | 参考实现 `GET /article/list` 的 `records` 不含 `categoryName`,只有 `/article/listAll` 做了 join | 建议列表也 join 分类名,字段标记为可选扩展   |
| 2   | 参考实现的 `User.createTime/updateTime` 未加 `@JsonFormat`,默认序列化为 ISO-8601                | 统一为 `yyyy-MM-dd HH:mm:ss`(见 §13.5)      |
| 3   | 参考实现没有门户、统计、上传、评论、互动接口                                                    | 本文档新增,见 §8 — §11                      |
| 4   | `backend` 现有 `ResultCodeConstant` 为 `SUCCESS = 1`、`FAIL = 0`                                | 与前端「0 成功」相反,必须改为 0/1(见 §13.1) |
| 5   | 参考实现的 `PATCH /user/updateAvatar` 参数校验失败会被全局异常兜底成「服务器内部错误」          | 建议显式处理 `ConstraintViolationException` |
| 6   | 参考实现把操作提示放在 `data`(如 `Result.success("添加成功")` 会得到 `data = "添加成功"`)         | 本文档统一放 `msg`、`data` 置空;前端未依赖该字段,按文档实现即可 |
| 7   | 参考实现的 `@RequestParam("id")` 为必填,缺参会抛 `MissingServletRequestParameterException`,控制器里的 `id == null` 判断实际不可达 | 在全局异常处理中补充该异常,返回文档约定的「xxx id不能为空」 |

### 1.4 设计原则(主流约定)

- 统一响应体 `{ code, msg, data }`:HTTP 200 表示请求已处理,`code` 区分业务成功/失败,是国内前后端分离项目的主流做法.
- 资源路径沿用 `BigEvent` 的 `/user`、`/category`、`/article`,不为了 REST 纯粹性改成复数,避免与现有前端和已有代码脱节.
- `PUT` 做全量更新,`PATCH` 做局部更新(头像、密码、文章状态),HTTP 方法语义保持一致.
- 分页统一 `pageNum/pageSize`,响应统一 `total/pages/current/size/records`.
- 鉴权用 JWT,标准头是 `Authorization: Bearer <token>`,同时兼容裸 token;点赞/收藏用「用户 + 文章」唯一键保证幂等.
- 门户只暴露 `已发布` 内容,写操作一律按当前用户隔离.
- 文章状态沿用 `已发布`/`草稿` 中文枚举,兼容现有数据与前端;全新项目建议用英文或数字状态码,并在接口层做映射.

---

## 2. 通用约定

### 2.1 服务地址

| 用途                  | 地址                                                            |
| --------------------- | --------------------------------------------------------------- |
| 后端直连              | `http://localhost:8080`                                         |
| 前端开发代理          | `http://localhost:5173/api`,Vite 转发到 8080 并去掉 `/api` 前缀 |
| 在线接口文档(Knife4j) | `http://localhost:8080/doc.html`(仅开发环境开放)                |

说明:前端 `VITE_API_BASE_URL=/api`,因此前端代码里写 `/article/list`,实际请求为 `/api/article/list`,后端收到的是 `/article/list`.

### 2.2 请求格式

| 项目       | 约定                                                                 |
| ---------- | -------------------------------------------------------------------- |
| 数据格式   | `application/json; charset=utf-8`(文件上传为 `multipart/form-data`)  |
| 字段命名   | 除修改密码接口外,一律小驼峰(`categoryName`、`coverImg`)              |
| 日期时间   | 请求与响应均为 `yyyy-MM-dd HH:mm:ss`,时区 `Asia/Shanghai`            |
| 主键       | 正整数(数据库 `int unsigned` 自增)                                   |
| 字符串空值 | 可选字符串建议传 `""` 而非 `null`(`article.cover_img` 为 `NOT NULL`) |
| 布尔值     | `true` / `false`                                                     |

**分页参数**

| 参数     | 类型    | 必填 | 默认值 | 说明                                      |
| -------- | ------- | ---- | ------ | ----------------------------------------- |
| pageNum  | integer | 否   | 1      | 页码,小于 1 时按 1 处理                   |
| pageSize | integer | 否   | 10     | 每页条数,取值范围 1 — 100,超过按 100 处理 |

### 2.3 认证与鉴权

1. 调用 `POST /user/login` 获取 token,后续请求在请求头携带:

   ```
   Authorization: Bearer <token>
   ```

   这是主流写法.为兼容现有前端(它写入的是不带前缀的原始 token),后端解析时先去掉可选的 `Bearer ` 前缀再校验 JWT,两种写法都接受;新代码建议统一用 `Bearer`.

2. token 为 JWT(HS256),默认有效期 **12 小时**,载荷至少包含 `id`、`username`.

3. 服务端拦截器校验签名与过期时间,把载荷写入 `ThreadLocal`,业务层据此取当前用户 ID.

4. token 缺失、格式错误或已过期:返回 **HTTP 401**,响应体为空.前端收到 401 后清除 token 并跳转登录页.

5. 白名单(无需登录):

| 路径                                                            | 说明                 |
| --------------------------------------------------------------- | -------------------- |
| `POST /user/login`                                              | 登录                 |
| `POST /user/register`                                           | 注册                 |
| `GET /article/public/list`                                      | 门户文章列表         |
| `GET /article/public/detail`                                    | 门户文章详情         |
| `GET /article/public/categories`                                | 门户分类聚合         |
| `GET /comment/list`                                             | 文章评论列表         |
| `/uploads/**`                                                   | 上传后的静态图片     |
| `/doc.html`、`/webjars/**`、`/v3/api-docs/**`、`/swagger-ui/**` | 接口文档(仅开发环境) |

> `GET /article/listAll` 不在白名单内:它虽然返回全站已发布文章,但需要登录.门户请使用 `/article/public/**`.

### 2.4 统一响应

```json
{
  "code": 0,
  "msg": "success",
  "data": {}
}
```

| 字段 | 类型    | 说明                                                |
| ---- | ------- | --------------------------------------------------- |
| code | integer | `0` 成功,`1` 业务失败                               |
| msg  | string  | 成功时为 `success` 或操作提示(如 `添加成功`);失败为可直接展示的中文提示 |
| data | any     | 业务数据;无返回值时为 `null`                        |

> 约定:成功时 `msg` 为 `success`(查询类或无需额外提示的更新),或可直接展示的操作提示(`添加成功`、`修改成功`、`删除成功`、`账号已注销`);`data` 承载业务数据,无返回值时为 `null`.

**分页响应体**

```json
{
  "total": 12,
  "pages": 2,
  "current": 1,
  "size": 10,
  "records": []
}
```

| 字段    | 类型  | 说明       |
| ------- | ----- | ---------- |
| total   | long  | 总记录数   |
| pages   | long  | 总页数     |
| current | long  | 当前页码   |
| size    | long  | 每页条数   |
| records | array | 当前页数据 |

### 2.5 HTTP 状态码

| 状态码 | 含义                       | 响应体                         |
| ------ | -------------------------- | ------------------------------ |
| 200    | 请求已处理(成功或业务失败) | `Result`,业务失败时 `code = 1` |
| 401    | 未登录 / token 无效或过期  | 空                             |
| 404    | 路径不存在                 | 默认错误结构                   |
| 405    | 请求方法不支持             | 默认错误结构                   |
| 500    | 容器级错误(如路由不存在、请求体无法解析) | 默认错误结构;被全局异常处理器捕获时仍为 200 + code = 1 |

约定:业务错误一律 **HTTP 200 + code = 1**,前端拦截器只判断 `code !== 0`.不要用 4xx/5xx 表达业务错误.

> 参考实现把所有异常交给 `@ExceptionHandler(Exception.class)`,未捕获异常也会变成 200 + code = 1.若确实需要 500,请显式加 `@ResponseStatus`,并保证响应体仍是 `Result`,否则前端只能提示「网络异常」.

### 2.6 参数校验规则

| 字段                     | 规则                     | 说明                                                 |
| ------------------------ | ------------------------ | ---------------------------------------------------- |
| `username`               | `^\S{5,16}$`             | 5 — 16 位,不含空白,全站唯一                          |
| `password`               | `^\S{5,16}$`             | 5 — 16 位,不含空白                                   |
| `rePassword`             | 与 `password` 相同       | 注册时可选,传了必须一致                              |
| `nickname`               | `^\S{1,10}$`             | 1 — 10 位,不含空白,非空                              |
| `email`                  | `@Email`                 | 合法邮箱,允许为空                                    |
| `article.title`          | `^\S{1,20}$`             | 1 — 20 位,不含空白                                   |
| `article.content`        | `@NotBlank`              | 非空,数据库上限 10000 字符                           |
| `article.coverImg`       | 空串,或 `^https?://\S+$` | 可为空字符串;填了必须以 `http://` 或 `https://` 开头 |
| `article.state`          | 枚举                     | 只能是 `已发布` 或 `草稿`                            |
| `article.categoryId`     | `@NotNull`               | 且必须属于当前用户                                   |
| `category.categoryName`  | `@NotEmpty`              | 1 — 32 字符,同一用户下建议唯一                       |
| `category.categoryAlias` | `@NotEmpty`              | 1 — 32 字符                                          |

校验失败统一返回 `code = 1`,`msg` 为校验消息(多个字段失败时以 `; ` 拼接).

> 注意:参考实现用 `^\S{1,20}$` 校验标题、`^\S{1,10}$` 校验昵称,会拒绝任何空白,像「Vue 3 入门」「张 三」都提交不了.若要支持空格,改为 `^.{1,20}$` / `^.{1,10}$`,并在 Service 层 `trim()` 后判空.

---

## 3. 数据模型

### 3.1 User(用户)

| 字段       | 类型    | 可空 | 说明                        |
| ---------- | ------- | ---- | --------------------------- |
| id         | integer | 否   | 主键                        |
| username   | string  | 否   | 登录名,唯一                 |
| password   | string  | 否   | 只写字段,任何响应中都不返回 |
| nickname   | string  | 是   | 昵称,数据库默认 `""`        |
| email      | string  | 是   | 邮箱,数据库默认 `""`        |
| userPic    | string  | 是   | 头像地址,数据库默认 `""`    |
| createTime | string  | 否   | 创建时间                    |
| updateTime | string  | 否   | 更新时间                    |

### 3.2 Category(分类)

| 字段          | 类型    | 可空 | 说明                       |
| ------------- | ------- | ---- | -------------------------- |
| id            | integer | 否   | 主键                       |
| categoryName  | string  | 否   | 分类名称,如「前端」        |
| categoryAlias | string  | 否   | 分类别名,如 `frontend`     |
| createUser    | integer | 否   | 归属用户 ID,由服务端写入   |
| createTime    | string  | 否   | 创建时间                   |
| updateTime    | string  | 否   | 更新时间                   |
| articleCount  | integer | 是   | P1 可选字段,该分类下文章数 |

### 3.3 Article(文章)

| 字段           | 类型    | 可空 | 说明                     |
| -------------- | ------- | ---- | ------------------------ |
| id             | integer | 否   | 主键                     |
| title          | string  | 否   | 标题,1 — 20 字           |
| content        | string  | 否   | 正文                     |
| coverImg       | string  | 是   | 封面地址,可为 `""`       |
| state          | string  | 否   | `已发布` / `草稿`        |
| categoryId     | integer | 否   | 分类 ID,必须属于当前用户 |
| createUser     | integer | 否   | 作者 ID,服务端写入       |
| categoryName   | string  | 是   | join 字段,只读           |
| createUserName | string  | 是   | join 字段,只读(用户名)   |
| viewCount      | integer | 是   | P1 可选,浏览量           |
| createTime     | string  | 否   | 创建时间                 |
| updateTime     | string  | 否   | 更新时间                 |

### 3.4 文章状态枚举

| 值       | 含义     | 可见范围        |
| -------- | -------- | --------------- |
| `已发布` | 正式发布 | 作者后台 + 门户 |
| `草稿`   | 草稿     | 仅作者后台      |

---

## 4. 接口总览

| 编号 | 模块 | 方法   | 路径                         | 说明             | 鉴权 | 级别 |
| ---- | ---- | ------ | ---------------------------- | ---------------- | ---- | ---- |
| U-01 | 用户 | POST   | `/user/register`             | 用户注册         | 否   | P0   |
| U-02 | 用户 | POST   | `/user/login`                | 用户登录         | 否   | P0   |
| U-03 | 用户 | GET    | `/user/userInfo`             | 当前用户信息     | 是   | P0   |
| U-04 | 用户 | PUT    | `/user/update`               | 更新昵称、邮箱   | 是   | P0   |
| U-05 | 用户 | PATCH  | `/user/updateAvatar`         | 更新头像         | 是   | P0   |
| U-06 | 用户 | PATCH  | `/user/updatePwd`            | 修改密码         | 是   | P0   |
| U-07 | 用户 | DELETE | `/user/delete`               | 注销账号         | 是   | P0   |
| C-01 | 分类 | GET    | `/category`                  | 分类列表         | 是   | P0   |
| C-02 | 分类 | GET    | `/category/detail`           | 分类详情         | 是   | P0   |
| C-03 | 分类 | POST   | `/category`                  | 新增分类         | 是   | P0   |
| C-04 | 分类 | PUT    | `/category`                  | 修改分类         | 是   | P0   |
| C-05 | 分类 | DELETE | `/category`                  | 删除分类         | 是   | P0   |
| A-01 | 文章 | POST   | `/article`                   | 新增文章         | 是   | P0   |
| A-02 | 文章 | GET    | `/article`                   | 文章详情(本人)   | 是   | P0   |
| A-03 | 文章 | PUT    | `/article`                   | 修改文章         | 是   | P0   |
| A-04 | 文章 | DELETE | `/article`                   | 删除文章         | 是   | P0   |
| A-05 | 文章 | GET    | `/article/list`              | 我的文章分页     | 是   | P0   |
| A-06 | 文章 | GET    | `/article/listAll`           | 全站已发布文章   | 是   | P0   |
| A-07 | 文章 | PATCH  | `/article/state`             | 快速切换发布状态 | 是   | P1   |
| A-08 | 文章 | DELETE | `/article/batch`             | 批量删除文章     | 是   | P1   |
| P-01 | 门户 | GET    | `/article/public/list`       | 门户文章分页     | 否   | P1   |
| P-02 | 门户 | GET    | `/article/public/detail`     | 门户文章详情     | 否   | P1   |
| P-03 | 门户 | GET    | `/article/public/categories` | 门户分类聚合     | 否   | P1   |
| S-01 | 统计 | GET    | `/stats/overview`            | 工作台统计       | 是   | P1   |
| F-01 | 上传 | POST   | `/upload/image`              | 图片上传         | 是   | P1   |
| X-01 | 评论 | GET    | `/comment/list`              | 评论列表         | 否   | P2   |
| X-02 | 评论 | POST   | `/comment`                   | 发表评论         | 是   | P2   |
| X-03 | 评论 | DELETE | `/comment`                   | 删除评论         | 是   | P2   |
| X-04 | 互动 | POST   | `/interaction/like`          | 点赞             | 是   | P2   |
| X-05 | 互动 | DELETE | `/interaction/like`          | 取消点赞         | 是   | P2   |
| X-06 | 互动 | POST   | `/interaction/favorite`      | 收藏             | 是   | P2   |
| X-07 | 互动 | DELETE | `/interaction/favorite`      | 取消收藏         | 是   | P2   |
| X-08 | 互动 | GET    | `/interaction/status`        | 互动状态         | 是   | P2   |
| X-09 | 互动 | GET    | `/interaction/favorites`     | 我的收藏         | 是   | P2   |

---

## 5. 用户模块

### U-01 用户注册 `P0`

`POST /user/register` · 无需登录

**请求体**

| 字段     | 类型   | 必填 | 规则               | 说明                       |
| -------- | ------ | ---- | ------------------ | -------------------------- |
| username | string | 是   | 5 — 16 位,不含空白 | 全站唯一                   |
| password   | string | 是   | 5 — 16 位,不含空白 | 明文提交,服务端 MD5 后入库 |
| rePassword | string | 否   | 与 `password` 相同 | 确认密码,传了必须一致      |

**请求示例**

```json
{
  "username": "jeang",
  "password": "123456"
}
```

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": null
}
```

**失败场景**

| 场景                 | code | msg                              |
| -------------------- | ---- | -------------------------------- |
| 用户名已存在         | 1    | 用户名已存在                     |
| 用户名格式不合法     | 1    | 用户名长度必须为5-16位且不含空格 |
| 密码格式不合法       | 1    | 密码长度必须为5-16位且不含空格   |
| 请求体为空或字段缺失 | 1    | 用户名不能为空 / 密码不能为空    |
| 两次密码不一致       | 1    | 两次密码不一致                   |

**说明**

- 注册只写入 `username`、`password`,`nickname`、`email`、`user_pic` 使用数据库默认值 `""`,后续通过 `PUT /user/update` 完善.
- 注册成功不返回 token,前端随后调用登录接口.
- 先查用户名再插入存在并发窗口,建议同时捕获唯一键冲突(`DuplicateKeyException`),统一返回「用户名已存在」.
- 确认密码是**前端防手误校验**:现有登录页有「确认密码」输入框,但只在本地比较,`submitRegister` 只提交 `username` 和 `password`。因此本接口把 `rePassword` 定义为可选:传了就校验一致,不传则跳过,避免与现有前端不兼容。
- 若需要服务端强校验:前端 `RegisterPayload` 与 `submitRegister` 同步传入 `rePassword`,后端再把该字段改为必填,不一致时返回「两次密码不一致」。

---

### U-02 用户登录 `P0`

`POST /user/login` · 无需登录

**请求体**

| 字段     | 类型   | 必填 | 说明     |
| -------- | ------ | ---- | -------- |
| username | string | 是   | 用户名   |
| password | string | 是   | 明文密码 |

**请求示例**

```json
{
  "username": "jeang",
  "password": "123456"
}
```

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": "eyJhbGciOiJIUzI1NiJ9.eyJjbGFpbXMiOnsiaWQiOjMsInVzZXJuYW1lIjoiamVhbmcifSwiZXhwIjoxNzY1NTU1NTU1fQ.5x..."
}
```

**失败场景**

| 场景                           | code | msg              |
| ------------------------------ | ---- | ---------------- |
| 用户不存在、密码错误或字段缺失 | 1    | 用户名或密码错误 |

**说明**

- token 为 JWT(HS256),默认 12 小时过期,载荷至少包含 `id`、`username`.
- 前端把 token 存入 `localStorage`,后续请求头原样携带.
- 「用户不存在」与「密码错误」必须统一提示,避免账号枚举.

---

### U-03 当前用户信息 `P0`

`GET /user/userInfo` · 需要登录

**请求参数**:无(用户身份取自 token)

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "id": 3,
    "username": "jeang",
    "nickname": "JeangJia",
    "email": "2609231566@qq.com",
    "userPic": "https://i0.hdslb.com/bfs/new_dyn/xxx.jpg",
    "createTime": "2026-11-24 23:24:29",
    "updateTime": "2026-11-28 23:23:21"
  }
}
```

**失败场景**

| 场景                | 状态码 | 说明     |
| ------------------- | ------ | -------- |
| 未携带 / token 失效 | 401    | 空响应体 |

**说明**

- 响应中**不包含** `password`(实体上使用 `@JsonProperty(access = WRITE_ONLY)`).
- 前端刷新页面后用它恢复登录态和用户资料.

---

### U-04 更新基本资料 `P0`

`PUT /user/update` · 需要登录

**请求体**

| 字段     | 类型    | 必填 | 规则               | 说明                         |
| -------- | ------- | ---- | ------------------ | ---------------------------- |
| nickname | string  | 是   | 1 — 10 位,不含空白 | 昵称                         |
| email    | string  | 否   | 合法邮箱           | 邮箱,可为 `""`               |
| id       | integer | 否   | —                  | 前端即使传了也会被服务端忽略 |

**请求示例**

```json
{
  "nickname": "JeangJia",
  "email": "2609231566@qq.com"
}
```

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": null
}
```

**失败场景**

| 场景             | code | msg                            |
| ---------------- | ---- | ------------------------------ |
| 昵称为空         | 1    | 昵称不能为空                   |
| 昵称超长或含空白 | 1    | 昵称长度必须为1-10位且不含空格 |
| 邮箱格式错误     | 1    | 邮箱格式不正确                 |
| 用户不存在       | 1    | 更新失败                       |

**说明**

- 只更新 `nickname`、`email`(以及 `update_time`),用户名不可修改.
- 这是全量更新:即使只改昵称,也要把 `email` 原值一起传;`email` 传 `null` 会把邮箱清空(数据库列允许 NULL).
- 密码修改必须走 `PATCH /user/updatePwd`,此接口忽略 `password`.

---

### U-05 更新头像 `P0`

`PATCH /user/updateAvatar` · 需要登录

**Query 参数**

| 参数      | 类型   | 必填 | 说明                                          |
| --------- | ------ | ---- | --------------------------------------------- |
| avatarUrl | string | 是   | 图片地址,必须为 `http(s)://` 链接,需 URL 编码 |

**请求示例**

```
PATCH /user/updateAvatar?avatarUrl=https%3A%2F%2Fpicsum.photos%2Fseed%2Favatar%2F200%2F200
```

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": null
}
```

**失败场景**

| 场景                   | code | msg                |
| ---------------------- | ---- | ------------------ |
| 参数缺失或不是合法 URL | 1    | 头像地址格式不正确 |

**说明**

- 建议先调用 `POST /upload/image` 拿到地址,再调用本接口.
- 参考实现用 `@URL` 校验,校验异常可能被全局兜底;新实现建议显式处理 `ConstraintViolationException` 并返回上述提示.
- `@URL` 默认不限定协议,`ftp` 等也可能通过;本文档要求只接受 `http(s)`,实现时用 `@Pattern` 或自定义校验收紧.

---

### U-06 修改密码 `P0`

`PATCH /user/updatePwd` · 需要登录

**请求体**(注意字段是下划线命名)

| 字段    | 类型   | 必填 | 规则               | 说明         |
| ------- | ------ | ---- | ------------------ | ------------ |
| old_pwd | string | 是   | —                  | 旧密码(明文) |
| new_pwd | string | 是   | 5 — 16 位,不含空白 | 新密码       |
| re_pwd  | string | 是   | 与 `new_pwd` 相同  | 确认新密码   |

**请求示例**

```json
{
  "old_pwd": "123456",
  "new_pwd": "654321",
  "re_pwd": "654321"
}
```

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": null
}
```

**失败场景**

| 场景           | code | msg                              |
| -------------- | ---- | -------------------------------- |
| 任一字段为空   | 1    | 缺少必要参数!                    |
| 旧密码不匹配   | 1    | 旧密码错误                       |
| 新密码不合规   | 1    | 新密码长度必须为5-16位且不含空格 |
| 两次输入不一致 | 1    | 两次密码不一致                   |

**说明**

- 依次校验:非空 → 旧密码 → 新密码格式 → 两次一致.
- 修改成功后旧 token 仍然有效(未做黑名单),建议前端提示用户重新登录.

---

### U-07 注销账号 `P0`

`DELETE /user/delete` · 需要登录

**请求参数**:无(用户身份取自 token)

**成功响应**

```json
{
  "code": 0,
  "msg": "账号已注销",
  "data": null
}
```

**说明**

- 事务内按外键依赖顺序删除:自己的文章 → 引用了自己分类的文章(兜底)→ 自己的分类 → 用户.
- 操作不可恢复,前端需清除本地 token 并跳转登录页.
- 注销后旧 token 在过期前仍能通过签名校验;`userInfo` 应返回 401,或由拦截器校验用户是否仍存在,避免「已注销账号还能调接口」.

---

## 6. 分类模块

> 分类是**用户私有数据**:所有接口都隐式带 `create_user = 当前用户ID`,跨用户不可见.

### C-01 分类列表 `P0`

`GET /category` · 需要登录

**请求参数**:无

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": [
    {
      "id": 36,
      "categoryName": "前端",
      "categoryAlias": "frontend",
      "createUser": 3,
      "createTime": "2026-11-28 23:09:04",
      "updateTime": "2026-11-28 23:09:04"
    },
    {
      "id": 37,
      "categoryName": "后端",
      "categoryAlias": "backend",
      "createUser": 3,
      "createTime": "2026-11-28 23:09:04",
      "updateTime": "2026-11-28 23:09:04"
    }
  ]
}
```

**说明**

- 不分页,建议按 `create_time desc` 或 `id asc` 稳定排序.
- 新增文章的下拉框直接使用该结果.
- P1 可选:为每个分类 join 出 `articleCount`,减少前端额外请求.

---

### C-02 分类详情 `P0`

`GET /category/detail?id=36` · 需要登录

**Query 参数**

| 参数 | 类型    | 必填 | 说明    |
| ---- | ------- | ---- | ------- |
| id   | integer | 是   | 分类 ID |

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "id": 36,
    "categoryName": "前端",
    "categoryAlias": "frontend",
    "createUser": 3,
    "createTime": "2026-11-28 23:09:04",
    "updateTime": "2026-11-28 23:09:04"
  }
}
```

**失败场景**

| 场景                       | code | msg                  |
| -------------------------- | ---- | -------------------- |
| 缺少 id                    | 1    | 分类id不能为空       |
| 分类不存在或不属于当前用户 | 1    | 分类不存在或无权查看 |

---

### C-03 新增分类 `P0`

`POST /category` · 需要登录

**请求体**

| 字段          | 类型   | 必填 | 规则           | 说明     |
| ------------- | ------ | ---- | -------------- | -------- |
| categoryName  | string | 是   | 非空,≤ 32 字符 | 分类名称 |
| categoryAlias | string | 是   | 非空,≤ 32 字符 | 分类别名 |

**请求示例**

```json
{
  "categoryName": "前端",
  "categoryAlias": "frontend"
}
```

**成功响应**

```json
{
  "code": 0,
  "msg": "添加成功",
  "data": null
}
```

**失败场景**

| 场景                         | code | msg                                 |
| ---------------------------- | ---- | ----------------------------------- |
| 名称或别名为空               | 1    | 分类名称不能为空 / 分类别名不能为空 |
| 同一用户下名称重复(建议校验) | 1    | 分类名称已存在                      |

**说明**

- `createUser`、`createTime`、`updateTime` 由服务端写入.
- 数据库未加「用户 + 分类名」唯一索引,建议在 Service 层校验重复;`@NotEmpty` 会放过纯空格,需 `trim()` 后判空,并捕获唯一键冲突兜底.

---

### C-04 修改分类 `P0`

`PUT /category` · 需要登录

**请求体**

| 字段          | 类型    | 必填 | 说明    |
| ------------- | ------- | ---- | ------- |
| id            | integer | 是   | 分类 ID |
| categoryName  | string  | 是   | 新名称  |
| categoryAlias | string  | 是   | 新别名  |

**请求示例**

```json
{
  "id": 36,
  "categoryName": "前端开发",
  "categoryAlias": "frontend"
}
```

**成功响应**

```json
{
  "code": 0,
  "msg": "更新成功",
  "data": null
}
```

**失败场景**

| 场景                       | code | msg                                 |
| -------------------------- | ---- | ----------------------------------- |
| 缺少 id                    | 1    | 参数校验失败(id 不能为空)          |
| 分类不存在或不属于当前用户 | 1    | 分类不存在或无权修改                |
| 名称或别名为空             | 1    | 分类名称不能为空 / 分类别名不能为空 |

**说明**

- 归属条件 `create_user = 当前用户ID` 必须出现在 `where` 中,更新 0 行即视为无权限.
- `id` 上的 `@NotNull(groups = Update.class)` 会在进入方法前拦截,不会执行到 SQL;所以「缺少 id」要单独给参数校验提示,不能复用「分类不存在或无权修改」.

---

### C-05 删除分类 `P0`

`DELETE /category?id=36` · 需要登录

**Query 参数**

| 参数 | 类型    | 必填 | 说明    |
| ---- | ------- | ---- | ------- |
| id   | integer | 是   | 分类 ID |

**成功响应**

```json
{
  "code": 0,
  "msg": "删除成功",
  "data": null
}
```

**失败场景**

| 场景                       | code | msg                                         |
| -------------------------- | ---- | ------------------------------------------- |
| 缺少 id                    | 1    | 分类id不能为空                              |
| 分类不存在或不属于当前用户 | 1    | 分类不存在或无权删除                        |
| 分类下仍有文章(外键约束)   | 1    | 该分类下还有文章,请先移除或转移文章后再删除 |

**说明**

- `article.category_id` 对 `category.id` 有外键,删除被引用的分类会抛 `DataIntegrityViolationException`,必须捕获并转成上述业务提示.
- 不级联删除文章,避免误删内容.

---

## 7. 文章模块

> 除 `A-06` 外,所有接口都只操作当前用户的文章;`A-06` 返回全站已发布文章,但本身需要登录.

### A-01 新增文章 `P0`

`POST /article` · 需要登录

**请求体**

| 字段       | 类型    | 必填 | 规则                   | 说明    |
| ---------- | ------- | ---- | ---------------------- | ------- |
| title      | string  | 是   | 1 — 20 位,不含空白     | 标题    |
| content    | string  | 是   | 非空,≤ 10000 字符      | 正文    |
| coverImg   | string  | 否   | 空或 `http(s)://` 链接 | 封面    |
| state      | string  | 是   | `已发布` / `草稿`      | 状态    |
| categoryId | integer | 是   | 必须是当前用户的分类   | 分类 ID |

**请求示例**

```json
{
  "title": "Vue3 组合式 API 入门",
  "content": "setup 里用 ref 和 reactive 管状态,computed 处理派生数据,onMounted 里发请求.",
  "coverImg": "https://picsum.photos/seed/vue3/640/400",
  "state": "已发布",
  "categoryId": 36
}
```

**成功响应**

```json
{
  "code": 0,
  "msg": "添加成功",
  "data": null
}
```

**失败场景**

| 场景                       | code | msg                           |
| -------------------------- | ---- | ----------------------------- |
| 标题为空                   | 1    | 文章标题不能为空              |
| 标题超长或含空白           | 1    | 文章标题长度为1-20位          |
| 内容为空                   | 1    | 文章内容不能为空              |
| 封面不是 http(s) 链接      | 1    | 封面地址需以 http(s):// 开头  |
| 状态为空                   | 1    | 文章状态不能为空              |
| 状态非枚举值               | 1    | 文章状态只能是 已发布 或 草稿 |
| 分类不存在或不属于当前用户 | 1    | 分类不存在或无权使用          |
| 缺少 categoryId            | 1    | 参数校验失败(categoryId 不能为空) |

**说明**

- `createUser` 取自 token,`createTime`、`updateTime` 由数据库 `now()` 或服务端写入.
- `coverImg` 传 `""` 表示无封面;不要传 `null`,数据库该列 `NOT NULL`.

---

### A-02 文章详情(本人)`P0`

`GET /article?id=45` · 需要登录

**Query 参数**

| 参数 | 类型    | 必填 | 说明    |
| ---- | ------- | ---- | ------- |
| id   | integer | 是   | 文章 ID |

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "id": 45,
    "title": "MySQL 索引优化笔记",
    "content": "联合索引遵守最左前缀……",
    "coverImg": "https://picsum.photos/seed/mysql/640/400",
    "state": "已发布",
    "categoryId": 38,
    "createUser": 3,
    "categoryName": "数据库",
    "createUserName": "jeang",
    "createTime": "2026-11-28 23:09:04",
    "updateTime": "2026-11-28 23:11:28"
  }
}
```

**失败场景**

| 场景                       | code | msg                  |
| -------------------------- | ---- | -------------------- |
| 缺少 id                    | 1    | 文章id不能为空       |
| 文章不存在或不属于当前用户 | 1    | 文章不存在或无权查看 |

**说明**

- 编辑页使用该接口回填表单.
- 门户查看他人文章请用 `P-02`.

---

### A-03 修改文章 `P0`

`PUT /article` · 需要登录

**请求体**(全量更新)

| 字段       | 类型    | 必填 | 规则                   |
| ---------- | ------- | ---- | ---------------------- |
| id         | integer | 是   | 文章 ID                |
| title      | string  | 是   | 1 — 20 位,不含空白     |
| content    | string  | 是   | 非空                   |
| coverImg   | string  | 否   | 空或 `http(s)://` 链接 |
| state      | string  | 是   | `已发布` / `草稿`      |
| categoryId | integer | 是   | 必须是当前用户的分类   |

**成功响应**

```json
{
  "code": 0,
  "msg": "修改成功",
  "data": null
}
```

**失败场景**

| 场景                       | code | msg                  |
| -------------------------- | ---- | -------------------- |
| 缺少 id                    | 1    | 文章id不能为空       |
| 分类不存在或不属于当前用户 | 1    | 分类不存在或无权使用 |
| 文章不存在或不属于当前用户 | 1    | 文章不存在或无权修改 |
| 其余字段校验失败           | 1    | 对应校验消息         |

**说明**

- 允许调整分类,但只能选自己的分类.
- 更新语句必须带 `where id = ? and create_user = ?`,影响行数为 0 返回业务错误.
- 全量更新:未传 `coverImg` 会被写成 `null`,触发 `cover_img NOT NULL`;不设封面请传 `""`.

---

### A-04 删除文章 `P0`

`DELETE /article?id=45` · 需要登录

**Query 参数**

| 参数 | 类型    | 必填 | 说明    |
| ---- | ------- | ---- | ------- |
| id   | integer | 是   | 文章 ID |

**成功响应**

```json
{
  "code": 0,
  "msg": "删除成功",
  "data": null
}
```

**失败场景**

| 场景                       | code | msg                  |
| -------------------------- | ---- | -------------------- |
| 缺少 id                    | 1    | 文章id不能为空       |
| 文章不存在或不属于当前用户 | 1    | 文章不存在或无权删除 |

**说明**

- 若已实现 P2 的评论/点赞/收藏,删除文章时由外键 `ON DELETE CASCADE` 一并清理.

---

### A-05 我的文章分页 `P0`

`GET /article/list?pageNum=1&pageSize=10&categoryId=36&state=已发布` · 需要登录

**Query 参数**

| 参数       | 类型    | 必填 | 默认 | 说明                                 |
| ---------- | ------- | ---- | ---- | ------------------------------------ |
| pageNum    | integer | 否   | 1    | 页码                                 |
| pageSize   | integer | 否   | 10   | 每页条数,1 — 100                     |
| categoryId | integer | 否   | —    | 按分类筛选                           |
| state      | string  | 否   | —    | `已发布` / `草稿`;空字符串视为不筛选 |

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "total": 12,
    "pages": 2,
    "current": 1,
    "size": 10,
    "records": [
      {
        "id": 45,
        "title": "MySQL 索引优化笔记",
        "content": "联合索引遵守最左前缀……",
        "coverImg": "https://picsum.photos/seed/mysql/640/400",
        "state": "已发布",
        "categoryId": 38,
        "createUser": 3,
        "categoryName": "数据库",
        "createTime": "2026-11-28 23:09:04",
        "updateTime": "2026-11-28 23:11:28"
      }
    ]
  }
}
```

**失败场景**

| 场景           | code | msg                           |
| -------------- | ---- | ----------------------------- |
| state 非枚举值 | 1    | 文章状态只能是 已发布 或 草稿 |

**说明**

- 只返回当前用户文章,按 `create_time desc` 排序.
- `pageNum < 1` 按 1 处理;`pageSize` 限制在 1 — 100.
- 参考实现该接口不返回 `categoryName`,建议补充 join,前端列表可直接显示分类名.

---

### A-06 全站已发布文章(不分页)`P0`

`GET /article/listAll` · 需要登录

**请求参数**:无

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": [
    {
      "id": 77,
      "title": "ElementPlus 表单校验",
      "content": "rules 的 trigger 选 blur 还是 change 取决于交互……",
      "coverImg": "https://picsum.photos/seed/element/640/400",
      "state": "已发布",
      "categoryId": 36,
      "createUser": 3,
      "categoryName": "前端",
      "createUserName": "jeang",
      "createTime": "2026-11-28 23:09:04",
      "updateTime": "2026-11-28 23:09:04"
    }
  ]
}
```

**说明**

- 只返回 `state = '已发布'` 的文章,跨用户,按 `update_time desc` 排序.
- join `category` 和 `user`,直接给出 `categoryName`、`createUserName`,前端不用再换名字.
- 数据量大时不要使用本接口,改用 `P-01` 分页.
- 该接口是参考实现遗留的「全量」接口,现有前端 `all.vue` 依赖它在本地搜索/分页;新门户请改用 `P-01`,确认无老页面依赖后可标记废弃.

---

### A-07 快速切换发布状态 `P1`

`PATCH /article/state` · 需要登录

**请求体**

| 字段  | 类型    | 必填 | 说明              |
| ----- | ------- | ---- | ----------------- |
| id    | integer | 是   | 文章 ID           |
| state | string  | 是   | `已发布` / `草稿` |

**请求示例**

```json
{
  "id": 45,
  "state": "草稿"
}
```

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "id": 45,
    "state": "草稿"
  }
}
```

**失败场景**

| 场景                       | code | msg                           |
| -------------------------- | ---- | ----------------------------- |
| 缺少 id                    | 1    | 文章id不能为空                |
| 状态非枚举值               | 1    | 文章状态只能是 已发布 或 草稿 |
| 文章不存在或不属于当前用户 | 1    | 文章不存在或无权修改          |

**说明**

- 用于列表页「发布/下架」开关,只更新 `state`、`update_time`,不校验标题和内容.

---

### A-08 批量删除文章 `P1`

`DELETE /article/batch?ids=45,46,47` · 需要登录

**Query 参数**

| 参数 | 类型   | 必填 | 说明                              |
| ---- | ------ | ---- | --------------------------------- |
| ids  | string | 是   | 逗号分隔的文章 ID,单次最多 100 个 |

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "deleted": 2
  }
}
```

**失败场景**

| 场景        | code | msg               |
| ----------- | ---- | ----------------- |
| ids 为空    | 1    | ids不能为空       |
| 超过 100 个 | 1    | 单次最多删除100条 |
| ids 含非数字 | 1    | ids格式不正确     |

**说明**

- SQL 必须带 `and create_user = 当前用户ID`;不属于自己的 ID 静默跳过,`deleted` 返回实际删除行数.
- 不存在的 ID 不报错,便于前端整行勾选后直接提交.

---

## 8. 门户接口

> 面向游客,无需登录;只暴露 `state = '已发布'` 的内容.

### P-01 门户文章分页 `P1`

`GET /article/public/list?pageNum=1&pageSize=10&categoryName=前端&keyword=vue&sort=latest` · 无需登录

**Query 参数**

| 参数         | 类型    | 必填 | 默认   | 说明                                                |
| ------------ | ------- | ---- | ------ | --------------------------------------------------- |
| pageNum      | integer | 否   | 1      | 页码                                                |
| pageSize     | integer | 否   | 10     | 每页条数,1 — 100                                    |
| categoryName | string  | 否   | —      | 按分类名称精确筛选(分类是用户私有的,门户按名称聚合) |
| keyword      | string  | 否   | —      | 标题或内容模糊匹配                                  |
| sort         | string  | 否   | latest | `latest` 按更新时间倒序;`hot` 按浏览量倒序          |

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "total": 30,
    "pages": 3,
    "current": 1,
    "size": 10,
    "records": [
      {
        "id": 77,
        "title": "ElementPlus 表单校验",
        "content": "rules 的 trigger 选 blur 还是 change 取决于交互……",
        "coverImg": "https://picsum.photos/seed/element/640/400",
        "state": "已发布",
        "categoryId": 36,
        "createUser": 3,
        "categoryName": "前端",
        "createUserName": "jeang",
        "viewCount": 42,
        "createTime": "2026-11-28 23:09:04",
        "updateTime": "2026-11-28 23:09:04"
      }
    ]
  }
}
```

**失败场景**

| 场景          | code | msg                          |
| ------------- | ---- | ---------------------------- |
| sort 取值非法 | 1    | 排序方式只能是 latest 或 hot |

**说明**

- 只查 `state = '已发布'`,按 `sort` 选择 `update_time desc` 或 `view_count desc, update_time desc`.
- `hot` 依赖 P1 的 `article.view_count` 列(见附录 A).
- `keyword` 需转义 `%`、`_`,建议使用 `like concat('%', #{keyword}, '%')`.
- 门户场景下 `content` 可只返回摘要(如前 120 字),本学习项目为简化直接返回全文.

---

### P-02 门户文章详情 `P1`

`GET /article/public/detail?id=77` · 无需登录

**Query 参数**

| 参数 | 类型    | 必填 | 说明    |
| ---- | ------- | ---- | ------- |
| id   | integer | 是   | 文章 ID |

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "id": 77,
    "title": "ElementPlus 表单校验",
    "content": "rules 的 trigger 选 blur 还是 change 取决于交互……",
    "coverImg": "https://picsum.photos/seed/element/640/400",
    "state": "已发布",
    "categoryId": 36,
    "createUser": 3,
    "categoryName": "前端",
    "createUserName": "jeang",
    "viewCount": 43,
    "createTime": "2026-11-28 23:09:04",
    "updateTime": "2026-11-28 23:09:04"
  }
}
```

**失败场景**

| 场景                 | code | msg                |
| -------------------- | ---- | ------------------ |
| 缺少 id              | 1    | 文章id不能为空     |
| 文章不存在或仍是草稿 | 1    | 文章不存在或未公开 |

**说明**

- 查询条件:`id = ? and state = '已发布'`,草稿对游客不可见.
- 每次成功访问执行 `view_count = view_count + 1`;学习项目可直接自增,生产可按 IP/用户去重或异步统计.
- 若实现 P2 互动,建议同时返回 `likeCount`、`favoriteCount`(游客只读),否则游客看不到点赞/收藏数;登录用户是否点过赞仍由 `X-08` 返回.

---

### P-03 门户分类聚合 `P1`

`GET /article/public/categories` · 无需登录

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": [
    { "categoryName": "前端", "articleCount": 12 },
    { "categoryName": "后端", "articleCount": 9 },
    { "categoryName": "数据库", "articleCount": 6 }
  ]
}
```

**说明**

- 统计口径:`state = '已发布'` 的文章,按 `category.category_name` 分组计数.
- 多个用户的同名分类在门户合并展示.
- 按 `articleCount desc`、`categoryName asc` 排序,用于门户筛选栏.

---

## 9. 统计模块

### S-01 工作台统计 `P1`

`GET /stats/overview` · 需要登录

**请求参数**:无

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "articleTotal": 24,
    "publishedCount": 16,
    "draftCount": 8,
    "categoryCount": 5,
    "categoryStats": [
      { "categoryId": 36, "categoryName": "前端", "articleCount": 8 },
      { "categoryId": 38, "categoryName": "数据库", "articleCount": 6 }
    ]
  }
}
```

| 字段           | 类型    | 说明                         |
| -------------- | ------- | ---------------------------- |
| articleTotal   | integer | 我的文章总数                 |
| publishedCount | integer | 已发布数                     |
| draftCount     | integer | 草稿数                       |
| categoryCount  | integer | 我的分类总数                 |
| categoryStats  | array   | 各分类文章数,用于饼图/柱状图 |

**说明**

- 全部统计都限定当前用户;`categoryStats` 建议包含文章数为 0 的分类(`left join`),便于图表展示完整分类.
- 可用 1 条聚合 SQL + 1 条分组 SQL 完成,避免多次往返.

---

## 10. 文件上传

### F-01 图片上传 `P1`

`POST /upload/image` · 需要登录

**请求格式**:`multipart/form-data`

| 字段 | 类型 | 必填 | 说明     |
| ---- | ---- | ---- | -------- |
| file | file | 是   | 图片文件 |

**限制**

| 项目 | 限制                                                                           |
| ---- | ------------------------------------------------------------------------------ |
| 大小 | ≤ 5 MB                                                                         |
| 格式 | jpg、jpeg、png、gif、webp                                                      |
| 存储 | 本地 `uploads/yyyy/MM/uuid.ext`,通过 `/uploads/**` 静态访问;生产建议接对象存储 |

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "url": "http://localhost:8080/uploads/2026/12/8f3c1a2b9d4e4f0a.png"
  }
}
```

**失败场景**

| 场景                 | code | msg                                   |
| -------------------- | ---- | ------------------------------------- |
| 文件为空             | 1    | 文件不能为空                          |
| 扩展名或 MIME 不支持 | 1    | 仅支持 jpg、jpeg、png、gif、webp 格式 |
| 超过 5 MB            | 1    | 文件大小不能超过5MB                   |
| 写盘失败             | 1    | 上传失败                              |

**说明**

- 返回的 `url` 可直接用于 `article.coverImg` 或 `PATCH /user/updateAvatar`.
- 域名应取自配置(如 `app.upload.base-url`),不要硬编码 `localhost`;生产改为 CDN 或对象存储域名,数据库存完整 URL 还是相对路径要和前端约定一致.
- 文件名必须重新生成(UUID),禁止使用客户端原始文件名,防止路径穿越.
- 需在 WebMvc 配置中把 `/uploads/**` 映射到磁盘目录,并在拦截器白名单放行,否则图片请求会被 401.

---

## 11. 扩展模块(可选)

> 本章接口在现有前端中暂无对应页面,属于「使项目完善」的可选扩展.实现前请先执行附录 A 中的扩展表 DDL.

### 11.1 评论

#### X-01 评论列表 `P2`

`GET /comment/list?articleId=77&pageNum=1&pageSize=10` · 无需登录

**Query 参数**

| 参数      | 类型    | 必填 | 说明             |
| --------- | ------- | ---- | ---------------- |
| articleId | integer | 是   | 文章 ID          |
| pageNum   | integer | 否   | 默认 1           |
| pageSize  | integer | 否   | 默认 10,最大 100 |

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "total": 3,
    "pages": 1,
    "current": 1,
    "size": 10,
    "records": [
      {
        "id": 1,
        "articleId": 77,
        "content": "写得很清楚,收藏了.",
        "userId": 4,
        "username": "jeangjia",
        "userPic": "https://example.com/a.png",
        "createTime": "2026-12-01 10:20:30",
        "replies": [
          {
            "id": 2,
            "articleId": 77,
            "parentId": 1,
            "content": "同感.",
            "userId": 5,
            "username": "lisi2026",
            "userPic": "",
            "createTime": "2026-12-01 10:25:00",
            "replies": []
          }
        ]
      }
    ]
  }
}
```

**说明**

- 只分页**一级评论**(`parent_id is null`),按 `create_time asc`;每条一级评论用 `replies` 数组返回其回复(按时间升序,项目简化不再二级分页),前端直接渲染两层,避免跨页拼树.
- 文章不存在或为草稿时返回空的分页结果,不报错;`articleId` 缺失或类型错误返回 `code = 1`,提示「文章id不能为空」.
- `parentId` 为 `null` 时会被 `non_null` 序列化策略省略(见 §13.6),前端按 `undefined` 处理.

#### X-02 发表评论 `P2`

`POST /comment` · 需要登录

**请求体**

| 字段      | 类型    | 必填 | 规则               | 说明     |
| --------- | ------- | ---- | ------------------ | -------- |
| articleId | integer | 是   | —                  | 文章 ID  |
| content   | string  | 是   | 1 — 500 字         | 评论内容 |
| parentId  | integer | 否   | 必须是同文章的评论 | 回复目标 |

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": { "id": 2 }
}
```

**失败场景**

| 场景               | code | msg                   |
| ------------------ | ---- | --------------------- |
| 文章不存在或未公开 | 1    | 文章不存在或未公开    |
| 内容为空           | 1    | 评论内容不能为空      |
| 内容超长           | 1    | 评论内容不能超过500字 |
| 父评论不存在       | 1    | 父评论不存在          |

> 只支持两级:回复的 `parentId` 必须是一级评论 ID;传二级评论 ID 时,服务端归一到它所属的一级评论.

#### X-03 删除评论 `P2`

`DELETE /comment?id=2` · 需要登录

**成功响应**

```json
{
  "code": 0,
  "msg": "删除成功",
  "data": null
}
```

**说明**

- 仅评论作者本人可删除;可选扩展为文章作者也可删除自己文章下的评论.
- 删除一级评论时,其下回复由 `parent_id` 自引用外键 `ON DELETE CASCADE` 一并删除;若改为逻辑删除,则保留回复并显示「该评论已删除」.

### 11.2 点赞与收藏

> 语义:同一用户对同一文章最多一条记录;重复点赞/收藏视为幂等成功,不报错.

#### X-04 点赞 `P2`

`POST /interaction/like` · 需要登录

```json
{ "articleId": 77 }
```

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": { "liked": true, "likeCount": 12 }
}
```

#### X-05 取消点赞 `P2`

`DELETE /interaction/like?articleId=77` · 需要登录

```json
{
  "code": 0,
  "msg": "success",
  "data": { "liked": false, "likeCount": 11 }
}
```

#### X-06 收藏 `P2`

`POST /interaction/favorite` · 需要登录

```json
{ "articleId": 77 }
```

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": { "favorited": true, "favoriteCount": 3 }
}
```

#### X-07 取消收藏 `P2`

`DELETE /interaction/favorite?articleId=77` · 需要登录

```json
{
  "code": 0,
  "msg": "success",
  "data": { "favorited": false, "favoriteCount": 2 }
}
```

#### X-08 互动状态 `P2`

`GET /interaction/status?articleId=77` · 需要登录

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "liked": true,
    "favorited": false,
    "likeCount": 12,
    "favoriteCount": 3
  }
}
```

**说明**

- 进入文章详情页时调用,用于渲染按钮高亮和计数.
- 未登录时不调用;游客只依赖 `P-02` 返回的 `viewCount` 等字段.

#### X-09 我的收藏 `P2`

`GET /interaction/favorites?pageNum=1&pageSize=10` · 需要登录

**成功响应**

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "total": 5,
    "pages": 1,
    "current": 1,
    "size": 10,
    "records": [
      {
        "id": 77,
        "title": "ElementPlus 表单校验",
        "coverImg": "https://picsum.photos/seed/element/640/400",
        "categoryName": "前端",
        "createUserName": "jeang",
        "updateTime": "2026-11-28 23:09:04"
      }
    ]
  }
}
```

**说明**

- 按收藏时间倒序,`records` 为文章摘要信息;已删除或转为草稿的文章建议过滤.

**互动失败场景**

| 场景               | code | msg                |
| ------------------ | ---- | ------------------ |
| 文章不存在或未公开 | 1    | 文章不存在或未公开 |
| 缺少 articleId     | 1    | 文章id不能为空     |

---

## 12. 典型业务流程

### 12.1 注册 → 登录 → 进入后台

```
POST /user/register            # 注册
POST /user/login               # 返回 token,前端存 localStorage
GET  /user/userInfo            # 刷新页面后恢复用户信息
GET  /category                 # 分类下拉框
GET  /article/list?pageNum=1   # 我的文章列表
```

### 12.2 发布一篇文章

```
GET  /article/public/list      # 可选:参考他人已发布文章(P-01)
GET  /category                 # 选择分类(categoryId 必须属于自己)
POST /upload/image             # 可选:上传封面,拿到 url
POST /article                  # 提交 title/content/coverImg/state/categoryId
GET  /article/list             # 列表刷新
```

### 12.3 门户浏览(游客)

```
GET /article/public/list?sort=latest     # 首页列表
GET /article/public/categories           # 筛选栏
GET /article/public/detail?id=77         # 详情,浏览量 +1
```

登录后额外可调用:

```
GET /interaction/status?articleId=77     # 点赞/收藏状态
POST /comment                            # 发表评论
GET /comment/list?articleId=77           # 评论列表
```

### 12.4 注销账号

```
DELETE /user/delete            # 级联删除文章、分类、账号
# 前端清除 localStorage 中的 token,跳转登录页
```

---

## 13. 实现注意事项

### 13.1 业务码方向(必改)

现有前端 `src/utils/request.ts` 与 `src/types/api.ts` 约定 **`code === 0` 为成功**,`BigEvent-backend` 的 `Code` 也是 `SUCCESS = 0`、`FAIL = 1`.

但 `backend` 当前的 `com.jeang.constant.ResultCodeConstant` 是:

```java
public static final int SUCCESS = 1;
public static final int FAIL = 0;
```

方向相反,会导致前端把所有成功响应当失败.实现时必须改为 `SUCCESS = 0`、`FAIL = 1`,并保证 `Result.success()` 使用成功码.

### 13.2 Authorization 用 Bearer,兼容裸 token

前端目前写入的是原始 token:

```ts
config.headers.Authorization = token
```

主流写法是 `Authorization: Bearer <token>`.后端解析时用 `token.replaceFirst("^Bearer\\s+", "")` 去掉可选前缀,这样现有前端不用改,新客户端也能按标准传;若要统一成 Bearer,只需在 `src/utils/request.ts` 里拼一次前缀.

### 13.3 数据隔离

- `createUser`、`userId` 一律从 token 载荷获取,**不要从请求体读取**.
- 所有 update/delete 的 `where` 都要带归属条件,用影响行数判断是否成功.
- 分类归属校验:新增/修改文章时先确认 `categoryId` 属于当前用户,否则返回「分类不存在或无权使用」,避免外键报错和挂到他人分类下.
- 拦截器要在 `afterCompletion` 里 `ThreadLocalUtil.remove()`,否则线程池复用会串用户数据.

### 13.4 分页边界

- `pageNum < 1` 按 1 处理,`pageSize` 夹在 1 — 100.
- MyBatis-Plus 分页插件需注册 `PaginationInnerInterceptor`,否则 `Page` 不生效、会查全表.
- 不要把 `IPage` 直接返回给前端,转成只含 `total/pages/current/size/records` 的 `PageResult`.

### 13.5 时间格式

前端按字符串展示,文档统一约定 `yyyy-MM-dd HH:mm:ss`.注意:

- `spring.jackson.date-format` 对 `LocalDateTime` 不生效,需在字段上加 `@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")`,或注册全局 `Jackson2ObjectMapperBuilderCustomizer`.
- 参考实现的 `Article` 已加注解,`User` 未加,会出现 `2026-11-28T23:23:21` 与 `2026-11-28 23:23:21` 混用.

### 13.6 空值序列化

`backend` 的 `application.yml` 配置了 `spring.jackson.default-property-inclusion: non_null`,`data`、`parentId` 等值为 `null` 的字段都不会出现在 JSON 中.现有前端只判断 `body.code`,不受影响;若希望响应结构固定、字段始终存在,改为 `always`.

### 13.7 外键与删除顺序

- 分类删除被文章引用时会触发外键异常,必须捕获 `DataIntegrityViolationException` 并转成业务提示.
- 注销账号按「文章 → 引用自己分类的文章 → 分类 → 用户」顺序删除,并加 `@Transactional`.
- 若实现 P2,评论/点赞/收藏对 `article_id`、`user_id` 使用 `ON DELETE CASCADE`,可简化上述清理逻辑.

### 13.8 文件上传

- 重新生成文件名,校验扩展名与大小;不要信任 `Content-Type`.
- `/uploads/**` 必须在拦截器白名单中放行,否则 `<img>` 请求会被 401.
- 生产环境建议改用对象存储,接口返回的仍是 `url` 字符串,前端无需改动.
- 仅靠业务校验不够:Spring Boot 默认单文件上限 1MB,需配置 `spring.servlet.multipart.max-file-size=5MB`、`spring.servlet.multipart.max-request-size=6MB`,并捕获 `MaxUploadSizeExceededException` 返回统一提示.

### 13.9 校验异常处理

至少处理以下异常,统一返回 `code = 1`:

| 异常                              | 触发场景                                        |
| --------------------------------- | ----------------------------------------------- |
| `MethodArgumentNotValidException` | `@RequestBody @Validated` 校验失败 |
| `ConstraintViolationException` | `@RequestParam` 上的 `@URL`、`@NotBlank` 等失败 |
| `MissingServletRequestParameterException` | 缺少必填的 `@RequestParam`(如 `id`) |
| `MethodArgumentTypeMismatchException` | 参数类型不匹配(如 `id=abc`) |
| `HttpMessageNotReadableException` | 请求体不是合法 JSON |
| `DataIntegrityViolationException` | 外键、唯一索引冲突 |
| `Exception` | 兜底,记录日志并返回友好提示,不要回传堆栈 |

### 13.10 跨域与代理

- 开发环境用 Vite 代理 `/api`,一般无需 CORS.
- 若前端直连 8080,需配置 `@CrossOrigin` 或全局 CORS;参考实现只在 `ArticleController` 上加了 `@CrossOrigin`,用户和分类接口依赖代理.
- 直连 8080 时,拦截器必须放行 `OPTIONS` 预检请求,否则浏览器跨域请求会在预检阶段收到 401.
- 生产环境用 Nginx 统一反向代理,前端 `VITE_API_BASE_URL` 改为真实域名.

### 13.11 安全与令牌

- 密码使用无盐 MD5,只适合学习项目;生产环境改用 BCrypt/Argon2,并加盐、提高计算成本.
- JWT 密钥不要像参考实现那样硬编码在 `JwtUtil`,应通过环境变量注入并定期轮换.
- 注销账号后,旧 token 在过期前仍能通过签名校验;敏感接口应校验用户是否仍然存在,或引入 token 黑名单/用户版本号.
- 登录接口建议增加失败次数限制,防止撞库;文章正文若按 HTML 渲染,需做 XSS 过滤.
- 生产环境必须启用 HTTPS,否则密码和 token 都以明文经过网络.

---

## 14. 附录

### A. 数据库表结构

现有三张表以 `DigEvent/db.sql` 为准:

| 表         | 说明 | 关键约束                                                                                             |
| ---------- | ---- | ---------------------------------------------------------------------------------------------------- |
| `user`     | 用户 | `uk_user_username(username)`                                                                         |
| `category` | 分类 | `create_user` 外键 → `user.id`                                                                       |
| `article`  | 文章 | `category_id` → `category.id`,`create_user` → `user.id`;`state`、`category_id`、`create_user` 有索引 |

字符集统一 `utf8mb4` / `utf8mb4_unicode_ci`,引擎 `InnoDB`.`article.cover_img`、`article.content` 均为 `NOT NULL`,插入时不要传 `null`.

#### A.1 P1 新增字段:浏览量

```sql
ALTER TABLE `article`
    ADD COLUMN `view_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '浏览量' AFTER `state`,
    ADD KEY `idx_article_view_count` (`view_count`);
```

#### A.2 P2 扩展表:评论

```sql
CREATE TABLE `comment` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `article_id` INT UNSIGNED NOT NULL COMMENT '文章ID',
  `user_id` INT UNSIGNED NOT NULL COMMENT '评论人ID',
  `parent_id` INT UNSIGNED DEFAULT NULL COMMENT '父评论ID,NULL 表示一级评论',
  `content` VARCHAR(500) NOT NULL COMMENT '评论内容',
  `create_time` DATETIME NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_comment_article` (`article_id`, `create_time`),
  KEY `idx_comment_user` (`user_id`),
  KEY `idx_comment_parent` (`parent_id`),
  CONSTRAINT `fk_comment_article` FOREIGN KEY (`article_id`) REFERENCES `article` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_comment_parent` FOREIGN KEY (`parent_id`) REFERENCES `comment` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章评论表';
```

#### A.3 P2 扩展表:点赞

```sql
CREATE TABLE `article_like` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `article_id` INT UNSIGNED NOT NULL COMMENT '文章ID',
  `user_id` INT UNSIGNED NOT NULL COMMENT '点赞人ID',
  `create_time` DATETIME NOT NULL COMMENT '点赞时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_like_article_user` (`article_id`, `user_id`),
  KEY `idx_like_user` (`user_id`),
  CONSTRAINT `fk_like_article` FOREIGN KEY (`article_id`) REFERENCES `article` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_like_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章点赞表';
```

#### A.4 P2 扩展表:收藏

```sql
CREATE TABLE `article_favorite` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `article_id` INT UNSIGNED NOT NULL COMMENT '文章ID',
  `user_id` INT UNSIGNED NOT NULL COMMENT '收藏人ID',
  `create_time` DATETIME NOT NULL COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_fav_article_user` (`article_id`, `user_id`),
  KEY `idx_fav_user` (`user_id`),
  CONSTRAINT `fk_fav_article` FOREIGN KEY (`article_id`) REFERENCES `article` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_fav_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章收藏表';
```

> 点赞/收藏计数建议直接 `count(*)` 查询;数据量大时可加冗余计数列并配合事务维护.

---

### B. 错误提示速查

**用户**

| 场景       | msg                              |
| ---------- | -------------------------------- |
| 注册重名   | 用户名已存在                     |
| 登录失败   | 用户名或密码错误                 |
| 用户名格式 | 用户名长度必须为5-16位且不含空格 |
| 密码格式   | 密码长度必须为5-16位且不含空格   |
| 昵称为空   | 昵称不能为空                     |
| 昵称格式   | 昵称长度必须为1-10位且不含空格   |
| 邮箱格式   | 邮箱格式不正确                   |
| 更新无结果 | 更新失败                         |
| 改密缺参数 | 缺少必要参数!                    |
| 旧密码错误 | 旧密码错误                       |
| 新密码格式 | 新密码长度必须为5-16位且不含空格 |
| 两次不一致 | 两次密码不一致                   |

**分类**

| 场景            | msg                                         |
| --------------- | ------------------------------------------- |
| 缺少 id         | 分类id不能为空                              |
| 不存在/越权查看 | 分类不存在或无权查看                        |
| 不存在/越权修改 | 分类不存在或无权修改                        |
| 不存在/越权删除 | 分类不存在或无权删除                        |
| 仍有文章        | 该分类下还有文章,请先移除或转移文章后再删除 |

**文章**

| 场景            | msg                           |
| --------------- | ----------------------------- |
| 缺少 id         | 文章id不能为空                |
| 标题为空        | 文章标题不能为空              |
| 标题格式        | 文章标题长度为1-20位          |
| 内容为空        | 文章内容不能为空              |
| 封面格式        | 封面地址需以 http(s):// 开头  |
| 状态为空        | 文章状态不能为空              |
| 状态非法        | 文章状态只能是 已发布 或 草稿 |
| 分类越权        | 分类不存在或无权使用          |
| 不存在/越权查看 | 文章不存在或无权查看          |
| 不存在/越权修改 | 文章不存在或无权修改          |
| 不存在/越权删除 | 文章不存在或无权删除          |

**通用**

| 场景             | msg                                              |
| ---------------- | ------------------------------------------------ |
| 参数校验失败兜底 | 参数校验失败                                     |
| 未捕获异常       | 服务器内部错误: {异常信息}(生产环境不要回传细节) |

---

### C. 调用示例(curl)

> Windows 下 PowerShell 的 `curl` 是 `Invoke-WebRequest` 别名,请使用 `curl.exe`.

```powershell
# 1. 注册(PowerShell 用单引号包 JSON,避免反斜杠转义)
curl.exe -X POST http://localhost:8080/user/register -H "Content-Type: application/json" -d '{"username":"jeang","password":"123456"}'

# 2. 登录,复制返回的 data 作为后续 token
curl.exe -X POST http://localhost:8080/user/login -H "Content-Type: application/json" -d '{"username":"jeang","password":"123456"}'

# 3. 我的文章分页
curl.exe "http://localhost:8080/article/list?pageNum=1&pageSize=10" -H "Authorization: <token>"

# 4. 新增文章
curl.exe -X POST http://localhost:8080/article -H "Content-Type: application/json" -H "Authorization: <token>" -d '{"title":"测试文章","content":"正文","coverImg":"","state":"草稿","categoryId":36}'

# 5. 上传图片
curl.exe -X POST http://localhost:8080/upload/image -H "Authorization: <token>" -F "file=@C:/Users/1900/Pictures/demo.png"

# 6. 门户列表(无需 token)
curl.exe "http://localhost:8080/article/public/list?pageNum=1&pageSize=10&sort=latest"
```

> 示例按 PowerShell 7 编写,JSON 用单引号包裹且不含空格;cmd 用户请把外层单引号换成双引号,并将内部双引号写成 `\"`.请求体含空格时建议改用 `--data-raw` 或 Postman/Apifox.

---

### D. 文档维护

| 版本 | 日期       | 说明                                                                 |
| ---- | ---------- | -------------------------------------------------------------------- |
| v1.0 | 2026-12-11 | 首版:覆盖用户、分类、文章核心接口,新增门户、统计、上传及可选扩展接口 |
| v1.1 | 2026-12-12 | 整体核对:统一成功提示语义,修正缺失 id、评论分页、空值序列化、上传域名与 curl 示例等问题 |
| v1.2 | 2026-12-12 | 按主流约定补充设计原则;鉴权改为 Bearer 并兼容裸 token |
