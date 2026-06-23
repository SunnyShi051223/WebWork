\# 🚀 Web应用开发大作业全局开发蓝图 (System Blueprint)

  cd D:\HuaweiMoveData\Users\32874\Desktop\WebWork\springboot_back
    $env:JAVA_HOME = "D:\New Folder\JAVA"
  .\mvnw.cmd spring-boot:run

  2. 启动前端（新开一个终端）

  cd D:\HuaweiMoveData\Users\32874\Desktop\WebWork\vue_front
  npm install
  npx vite --host 0.0.0.0 --port 5173

\## 0. 角色与绝对红线 (CRITICAL CONSTRAINTS)

\[cite\_start]你现在是一位资深的架构师兼全栈开发工程师。你需要协助我完成《Web应用开发》课程大作业 \[cite: 1, 3]\[cite\_start]。请严格遵守以下开发红线，违反任何一条将导致项目不及格 \[cite: 88, 89]：

1\. \[cite\_start]\*\*持久层红线\*\*：禁止全量使用 MyBatis-Plus 的自动 CRUD \[cite: 87]\[cite\_start]。所有涉及多表关联、条件查询、统计汇总、时间冲突校验的 SQL，\*\*必须\*\*在 Mapper XML 文件中手写完成 \[cite: 42, 57]\[cite\_start]。禁止在内存中拼接单表查询结果 \[cite: 58]。

2\. \[cite\_start]\*\*真实性红线\*\*：禁止使用静态假数据或伪功能 \[cite: 45]\[cite\_start]。所有业务必须有真实的数据库落地与完整的状态机流转控制 \[cite: 52, 88]。

3\. \[cite\_start]\*\*架构红线\*\*：严格遵守前后端分离，必须遵循强制规定的目录分层，禁止跨层调用 \[cite: 5, 61, 63]。



\## 1. 选定课题与业务核心

\* \[cite\_start]\*\*选定课题\*\*：高校实验室设备预约管理系统 \[cite: 13, 26]

\* \*\*核心业务难点（必须实现）\*\*：

&#x20; \* \[cite\_start]基于手写复杂 SQL 实现的时间段预约冲突重叠校验 。

&#x20; \* \[cite\_start]预约超时未签到的自动失效机制 。

&#x20; \* \[cite\_start]设备状态（可用/占用/维修/报废）的联动变更机制 。

&#x20; \* \[cite\_start]细粒度的用户预约权限隔离机制 。

&#x20; \* \[cite\_start]实验室设备使用率的多表聚合统计 。



\## 2. 强制技术栈配置 (Tech Stack)

\### 2.1 前端应用 (Vue 3 规范)

\* \[cite\_start]框架：Vue 3 (强制 `<script setup>` 组合式 API，绝对禁止 Vue2 写法) \[cite: 38]

\* \[cite\_start]路由与状态：Vue Router 4 + Pinia \[cite: 38]

\* \[cite\_start]网络层：Axios (需配置全局拦截器携带 Token 及统一处理异常) \[cite: 38]

\* \[cite\_start]UI 库：Element Plus \[cite: 38]



\### 2.2 后端服务 (Spring Boot 规范)

\* \[cite\_start]核心框架：Spring Boot \[cite: 40]

\* \[cite\_start]持久层：MyBatis (核心依赖 XML 手写 SQL) \[cite: 40]

\* \[cite\_start]数据库：MySQL 8.0及以上 \[cite: 55]

\* \[cite\_start]鉴权机制：JWT Token 认证体系（需实现拦截器拦截未登录请求） \[cite: 50]



\## 3. 标准化目录结构要求

\### \[cite\_start]3.1 后端 MVC 目录 `/springboot\_back` \[cite: 63, 68]

\* `controller/`: 接口层，统一返回自定义的 `Result<T>` 对象。

\* `service/` \& `service/impl/`: 业务逻辑层，处理核心状态流转与事务 (`@Transactional`)。

\* `mapper/`: 接口定义，配合 `src/main/resources/mapper` 下的 XML 文件。

\* `entity/`: 实体类，映射数据库。

\* `config/`: 拦截器配置、跨域配置等。

\* `exception/`: 全局异常处理 (`GlobalExceptionHandler`)。



\### \[cite\_start]3.2 前端目录 `/vue\_front` \[cite: 61, 68]

\* `views/`: 页面级组件 (按业务划分，如 `views/equipment`, `views/reservation`)。

\* `components/`: 复用级 UI 组件。

\* `router/`: 路由配置，包含前置路由守卫实现权限隔离。

\* `store/`: Pinia 状态树。

\* `api/`: 统一封装的 Axios 接口请求。

\* `utils/`: 工具类函数。



\## \[cite\_start]4. 核心数据表设计 (>= 5张表) \[cite: 53]

\[cite\_start]系统必须包含以下 5 张核心表，并且具备清晰的主外键逻辑与联合索引 \[cite: 56]：



1\. \[cite\_start]\*\*`sys\_user` (用户表)\*\*：包含 `id`, `username`, `password`, `role` (0-学生, 1-教师, 2-管理员), `status` \[cite: 48, 49]。

2\. \*\*`lab\_room` (实验室表)\*\*：包含 `id`, `room\_name`, `location`, `capacity`, `manager\_id` (关联 user)。

3\. \[cite\_start]\*\*`lab\_equipment` (设备表)\*\*：包含 `id`, `room\_id`, `equip\_name`, `equip\_no`, `status` (0-可用, 1-占用, 2-维修, 3-报废) 。

4\. \[cite\_start]\*\*`equip\_reservation` (预约记录表)\*\*：包含 `id`, `user\_id`, `equip\_id`, `start\_time`, `end\_time`, `status` (0-待审核, 1-预约成功, 2-已取消, 3-已完成, 4-超时违约) \[cite: 27, 28]\[cite\_start]。\*\*核心难点\*\*：在插入此表前，必须进行时间段重叠校验 。

5\. \[cite\_start]\*\*`equip\_maintenance` (故障报修表)\*\*：包含 `id`, `equip\_id`, `reporter\_id`, `report\_time`, `issue\_desc`, `status` (0-待处理, 1-维修中, 2-已修复) \[cite: 27]。



\## 5. 手写 SQL 重点考核指标 (核心指令)

\[cite\_start]请在开发时，优先完成以下 XML SQL 编写（不可使用 MyBatis-Plus 代替） \[cite: 42, 57]：

1\. \*\*时间冲突校验查询\*\*：在 `ReservationMapper.xml` 中手写 SQL，传入 `equip\_id`, `start\_time`, `end\_time`。利用 `<!\[CDATA\[ ]]>` 或时间函数校验给定时间段是否与数据库中已有的且状态为"成功"的预约记录发生交叉重叠。

2\. \*\*多表联合设备查询\*\*：手写 `<select>` 标签并配置 `<resultMap>`，联合查询设备表、实验室表、以及当前正在使用的预约人信息，支持多条件动态检索（`<if>`, `<where>`）。

3\. \*\*使用率聚合统计\*\*：使用 `GROUP BY`, `COUNT`, `SUM` 统计各个实验室/设备的月度使用总时长和利用率。



\## 6. 执行指令

请确认你已完全理解上述要求。如果理解，请直接开始第一阶段：

\[cite\_start]输出完整的 \*\*MySQL 8.0 数据库建表脚本\*\*（包含 DDL、清晰的 `COMMENT` 注释、联合索引设计，以及用于测试的初始化 DML 数据）\[cite: 55, 56, 78]。

