# 高校实验室设备预约管理系统

## 项目结构

```
WebWork/
├── sql/                    # 数据库脚本
│   └── init.sql           # 建表和初始化数据
├── springboot_back/       # 后端 Spring Boot 项目
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/lab/
│       │   ├── controller/    # 接口层
│       │   ├── service/       # 业务逻辑层
│       │   ├── mapper/        # Mapper接口
│       │   ├── entity/        # 实体类
│       │   ├── dto/           # 数据传输对象
│       │   ├── config/        # 配置类
│       │   ├── interceptor/   # 拦截器
│       │   ├── exception/     # 异常处理
│       │   └── util/          # 工具类
│       └── resources/
│           ├── mapper/        # Mapper XML（手写SQL）
│           └── application.yml
└── vue_front/             # 前端 Vue 3 项目
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── api/           # 接口封装
        ├── router/        # 路由配置
        ├── store/         # Pinia状态管理
        ├── utils/         # 工具类
        └── views/         # 页面组件
```

## 环境要求

- JDK 17+
- Maven 3.6+
- Node.js 18+
- MySQL 8.0+

## 快速启动

### 1. 数据库初始化

```bash
# 登录 MySQL，执行建表脚本
mysql -u root -p < sql/init.sql
```

### 2. 启动后端

```bash
cd springboot_back

# 修改 application.yml 中的数据库配置（用户名、密码）

# 运行项目
mvn spring-boot:run
```

后端启动后访问 http://localhost:8080

### 3. 启动前端

```bash
cd vue_front

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端启动后访问 http://localhost:5173

## 测试账号

| 角色 | 用户名 | 密码 | 权限说明 |
|------|--------|------|----------|
| 管理员 | admin | 123456 | 所有功能：实验室管理、设备管理、预约审批、故障处理、使用统计 |
| 教师 | teacher01 | 123456 | 预约审批、使用统计、设备预约、故障报修 |
| 学生 | student01 | 123456 | 设备预约、我的预约、故障报修 |

## 核心功能

### 1. 用户登录和权限隔离
- JWT Token认证
- 三级角色权限：管理员、教师、学生
- 前端路由守卫 + 后端接口权限校验

### 2. 实验室信息管理
- 实验室的增删改查（仅管理员）
- 实验室状态管理（开放/关闭）

### 3. 实验室设备管理
- 设备的增删改查（仅管理员）
- 设备状态管理（可用/占用/维修中/报废）
- 多条件动态检索

### 4. 设备预约与审批
- 学生/教师提交预约申请
- 管理员/教师审批预约
- **时间段预约冲突校验（手写SQL）**
- **预约超时未签到自动失效（定时任务）**
- **预约到期自动状态流转**

### 5. 设备故障报修管理
- 所有用户可提交报修
- 管理员处理报修
- **设备状态联动变更（报修->维修中，修复->可用）**

### 6. 设备使用率统计
- 实验室设备数量统计
- 实验室月度使用时长统计
- 设备月度使用时长统计

## 手写SQL重点（核心考点）

### 1. 时间冲突校验查询
`EquipReservationMapper.xml` - `checkTimeConflict`
```sql
SELECT COUNT(*)
FROM equip_reservation
WHERE equip_id = #{equipId}
  AND status IN (0, 1)
  AND start_time < #{endTime}
  AND end_time > #{startTime}
```

### 2. 多表联合设备查询
`LabEquipmentMapper.xml` - `searchWithRoom`
- 联合设备表 + 实验室表
- 支持多条件动态检索（`<if>`, `<where>`）

### 3. 使用率聚合统计
`LabEquipmentMapper.xml` - `statisticsByRoom`、`statisticsUsageHours`
- 使用 `GROUP BY`、`COUNT`、`SUM`、`TIMESTAMPDIFF`
- 统计各实验室/设备的月度使用总时长

## 业务规则说明

### 预约状态流转
- **待审核(0)** -> 审批通过 -> **预约成功(1)**
- **待审核(0)** -> 审批拒绝 -> **已取消(2)**
- **待审核(0)** -> 超时未审批 -> **已取消(2)**（自动）
- **预约成功(1)** -> 用户签到 -> 签到时间记录
- **预约成功(1)** -> 已签到且结束 -> **已完成(3)**（自动）
- **预约成功(1)** -> 超时未签到 -> **超时违约(4)**（自动）
- **预约成功(1)** -> 用户取消 -> **已取消(2)**

### 设备状态联动
- 设备预约审批通过 -> 设备状态变为**占用(1)**
- 预约完成/违约 -> 设备状态恢复**可用(0)**
- 提交故障报修 -> 设备状态变为**维修中(2)**
- 故障修复 -> 设备状态恢复**可用(0)**

## 注意事项

1. 数据库配置需修改 `application.yml` 中的用户名和密码
2. 前端开发服务器默认端口 5173，后端默认端口 8080
3. 所有密码使用BCrypt加密存储，测试账号密码均为 `123456`
4. 定时任务每5分钟执行一次，处理超时预约的自动状态流转
