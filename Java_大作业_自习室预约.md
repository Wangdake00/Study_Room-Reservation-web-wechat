# 《核心技术2》大作业

**班级**：计算机xx外包方向x级

**题目**：自习室预约管理系统

**开发环境**：Windows、IntelliJ IDEA、HBuilder X、Visual Studio Code

**使用技术**：Spring Boot 4.0.4、Spring Data JPA、MySQL、JWT、UniApp（Vue 3）、Vue 3 + Vite

**小组成员信息**：（填写）

**小组自评**：（填写）

**贡献率百分数**：100%（独立完成）

---

# 目录

## 1 引言
&nbsp;&nbsp;&nbsp;&nbsp;1.1 编写目的  
&nbsp;&nbsp;&nbsp;&nbsp;1.2 背景  
&nbsp;&nbsp;&nbsp;&nbsp;1.3 定义  
&nbsp;&nbsp;&nbsp;&nbsp;1.4 参考资料  

## 2 项目说明
&nbsp;&nbsp;&nbsp;&nbsp;2.1 项目要求  

## 3 需求分析
&nbsp;&nbsp;&nbsp;&nbsp;3.1 对功能的规定  
&nbsp;&nbsp;&nbsp;&nbsp;3.2 主要用例的用例说明  

## 4 概要设计
&nbsp;&nbsp;&nbsp;&nbsp;4.1 系统总体功能模块图  
&nbsp;&nbsp;&nbsp;&nbsp;4.2 系统技术架构  
&nbsp;&nbsp;&nbsp;&nbsp;4.3 数据库设计  
&nbsp;&nbsp;&nbsp;&nbsp;4.4 系统类图  

## 5 详细设计
&nbsp;&nbsp;&nbsp;&nbsp;5.1 用户登录注册功能设计  
&nbsp;&nbsp;&nbsp;&nbsp;5.2 用户端首页设计说明  
&nbsp;&nbsp;&nbsp;&nbsp;5.3 自习室预约功能设计  
&nbsp;&nbsp;&nbsp;&nbsp;5.4 签到签退功能设计  
&nbsp;&nbsp;&nbsp;&nbsp;5.5 积分机制功能设计  
&nbsp;&nbsp;&nbsp;&nbsp;5.6 管理后台功能设计  

## 6 编码与实现
&nbsp;&nbsp;&nbsp;&nbsp;6.1 编码规范说明  
&nbsp;&nbsp;&nbsp;&nbsp;6.2 后端分层架构  
&nbsp;&nbsp;&nbsp;&nbsp;6.3 后端核心代码  
&nbsp;&nbsp;&nbsp;&nbsp;6.4 用户端核心代码  
&nbsp;&nbsp;&nbsp;&nbsp;6.5 管理后台核心代码  

## 7 测试说明
&nbsp;&nbsp;&nbsp;&nbsp;7.1 登录注册测试  
&nbsp;&nbsp;&nbsp;&nbsp;7.2 用户端功能测试  
&nbsp;&nbsp;&nbsp;&nbsp;7.3 管理后台功能测试  
&nbsp;&nbsp;&nbsp;&nbsp;7.4 积分机制测试  

## 8 体会与总结

---

# 1 引言

## 1.1 编写目的

本文档是自习室预约管理系统项目的内容汇总，其主要内容包括：

- 项目说明
- 需求分析
- 概要设计
- 详细设计
- 编码与实现
- 测试说明
- 实训体会与总结

本文档的预期读者是：

- 设计人员
- 开发人员
- 项目管理人员
- 测试人员

## 1.2 背景

**软件系统的名称**：自习室预约管理系统

**此项目的任务提出者**：课程大作业

**开发者**：（填写姓名）

**用户**：学生（用户端）和管理员（管理后台）

**实现该软件的计算中心**：个人计算机

随着高校学生自习需求的增加，自习室座位资源日益紧张，传统的现场占座方式容易引发纠纷，且无法有效管理座位资源。为解决这一问题，开发了自习室预约管理系统，实现座位的在线预约、签到签退和积分管理，提高自习室资源利用率。

## 1.3 定义

- **Java**：一门面向对象编程语言
- **Spring Boot**：Java后端开发框架，提供自动配置和快速开发能力
- **Spring Data JPA**：数据访问层框架，简化数据库操作
- **UniApp**：跨平台前端开发框架，一套代码可生成微信小程序和H5
- **Vue 3**：前端JavaScript框架，用于构建用户界面
- **MySQL**：本系统使用的数据库
- **JWT**：JSON Web Token，用于无状态身份认证
- **IntelliJ IDEA**：后端开发工具
- **HBuilder X**：用户端开发工具
- **Visual Studio Code**：管理后台开发工具

## 1.4 参考资料

- [1] Cay S. Horstmann，《Java核心技术 卷I》，机械工业出版社
- [2] Cay S. Horstmann，《Java核心技术 卷II》，机械工业出版社
- [3] Craig Walls，《Spring Boot实战》，人民邮电出版社
- [4] 韩万江、姜立新，《软件工程案例教程》第二版，机械工业出版社
- [5] UniApp官方文档，https://uniapp.dcloud.net.cn/
- [6] Vue 3官方文档，https://cn.vuejs.org/
- [7] Spring Boot官方文档，https://spring.io/projects/spring-boot

---

# 2 项目说明

## 2.1 项目要求

自习室预约管理系统是一种基于前后端分离架构的在线预约平台。它允许学生在线查看自习室座位状态、预约座位、签到签退，并通过积分机制约束用户行为。管理员可以通过后台管理系统管理用户、自习室、座位、预约和积分记录。本系统实现的目标如下：

**功能需求**：

1. **用户注册与登录**：学生可注册账号并登录系统，管理员通过后台登录
2. **自习室与座位查看**：学生可查看所有自习室及其座位状态
3. **在线预约座位**：学生可选择自习室和座位，预约指定时间段
4. **签到签退**：学生到达后签到，离开时签退
5. **积分机制**：注册赠送积分、每日签到获取积分、预约消费积分、违约扣除积分
6. **管理员后台**：管理员可管理用户、自习室、座位、预约和积分记录

---

# 3 需求分析

## 3.1 对功能的规定

### 1）用户端功能

**注册**：用户输入用户名和密码进行注册，注册成功后赠送10积分

**登录**：用户输入用户名和密码登录系统，登录成功后跳转到首页

**查看自习室**：用户可以查看所有自习室及其座位布局

**预约座位**：用户选择自习室、座位和日期后，选择时间段，系统检查积分和座位可用性后创建预约

**签到签退**：用户到达自习室后签到（奖励2积分），离开时签退

**每日签到**：用户每日可签到一次，获取2积分

**积分查询**：用户可查看自己的积分余额和积分变动记录

**我的预约**：用户可查看自己的预约记录，取消预约

### 2）管理后台功能

**管理员登录**：管理员通过后台登录页面登录

**数据看板**：展示用户总数、自习室总数、座位总数、预约总数

**用户管理**：查看所有用户、创建用户、删除用户、调整用户积分

**自习室管理**：添加、编辑、删除自习室

**座位管理**：添加、删除座位，启用/禁用座位

**预约管理**：查看所有预约记录，处理过期预约，删除预约

**积分管理**：查看所有积分变动记录，删除记录（回滚积分）

功能用例图如图3-1所示。

（此处插入用户端功能用例图）

图3-1 用户端功能用例图

功能用例图如图3-2所示。

（此处插入管理后台功能用例图）

图3-2 管理后台功能用例图

## 3.2 主要用例的用例说明

自习室预约管理系统涉及到的用例包括：用户注册、用户登录、预约座位、签到签退、每日签到、积分管理、用户管理、自习室管理、座位管理、预约管理等。现就系统的主要用例进行详细分析。

### 用例1：预约座位

**表3-1 预约座位用例说明**

| 项目 | 说明 |
|------|------|
| 用例名称 | 预约座位 |
| 参与者 | 学生用户 |
| 用例描述 | 学生选择自习室和座位，在指定日期和时间段预约座位 |
| 前置条件 | 1. 用户已登录；2. 用户积分 >= 0；3. 座位未被预约 |
| 基本流程 | 1. 用户选择自习室；2. 系统展示座位状态；3. 用户选择座位和日期；4. 用户选择时间段；5. 系统检查积分和座位可用性；6. 系统扣除1积分；7. 创建预约记录 |
| 后置条件 | 1. 预约状态为confirmed；2. 用户积分减少1；3. 座位状态更新 |

### 用例2：签到签退

**表3-2 签到签退用例说明**

| 项目 | 说明 |
|------|------|
| 用例名称 | 签到签退 |
| 参与者 | 学生用户 |
| 用例描述 | 用户到达自习室后签到，离开时签退 |
| 前置条件 | 1. 用户已登录；2. 存在confirmed状态的预约；3. 当前时间在预约时间段内 |
| 基本流程 | 1. 用户点击签到；2. 系统更新预约状态为checkedin；3. 系统奖励2积分；4. 用户离开时点击签退；5. 系统记录签退时间；6. 预约状态更新为completed |
| 后置条件 | 1. 预约状态为completed；2. 用户积分增加2 |

### 用例3：管理员管理用户

**表3-3 管理员管理用户用例说明**

| 项目 | 说明 |
|------|------|
| 用例名称 | 管理员管理用户 |
| 参与者 | 管理员 |
| 用例描述 | 管理员查看、创建、删除用户，调整用户积分 |
| 前置条件 | 1. 管理员已登录；2. 用户角色为ADMIN |
| 基本流程 | 1. 管理员进入用户管理页面；2. 系统展示所有用户列表；3. 管理员可创建新用户、删除用户或调整积分；4. 系统保存更改 |
| 后置条件 | 用户数据更新 |

---

# 4 概要设计

## 4.1 系统总体功能模块图

系统总体功能模块图如图4-1所示。

（此处插入系统总体功能模块图）

图4-1 系统总体功能模块图

系统分为两大模块：

**用户端模块**：
- 用户注册/登录
- 自习室与座位查看
- 在线预约座位
- 签到签退
- 每日签到
- 积分查询
- 我的预约

**管理后台模块**：
- 管理员登录
- 数据看板
- 用户管理
- 自习室管理
- 座位管理
- 预约管理
- 积分管理

## 4.2 系统技术架构

系统采用前后端分离架构，如图4-2所示。

（此处插入系统技术架构图）

图4-2 系统技术架构图

**后端技术栈**：
- Spring Boot 4.0.4：核心框架
- Spring Data JPA：数据访问层
- MySQL：数据库
- JWT：身份认证

**用户端技术栈**：
- UniApp：跨平台框架
- Vue 3：前端框架

**管理后台技术栈**：
- Vue 3：前端框架
- Vite：构建工具
- Vue Router：路由管理
- Axios：HTTP客户端

## 4.3 数据库设计

系统数据库ER图如图4-3所示。

（此处插入数据库ER图）

图4-3 数据库ER图

系统包含6张数据表：

### 表4-1 用户表（users）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键，自增 |
| username | VARCHAR(50) | 用户名，唯一 |
| password | VARCHAR(100) | 密码 |
| role | VARCHAR(20) | 角色（USER/ADMIN） |
| points | INT | 用户积分 |
| created_at | DATETIME | 创建时间 |

### 表4-2 自习室表（rooms）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键，自增 |
| room_id | VARCHAR(50) | 自习室编号，唯一 |
| name | VARCHAR(100) | 自习室名称 |
| total_seats | INT | 总座位数 |
| description | VARCHAR(500) | 描述 |

### 表4-3 座位表（seats）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键，自增 |
| seat_number | VARCHAR(50) | 座位号 |
| room_id | BIGINT | 所属自习室，外键 |
| table_num | VARCHAR(50) | 桌号 |
| side | VARCHAR(20) | 座位朝向 |
| enabled | BOOLEAN | 是否启用 |

### 表4-4 预约表（reservations）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键，自增 |
| user_id | BIGINT | 用户ID，外键 |
| room_id | BIGINT | 自习室ID，外键 |
| seat_id | BIGINT | 座位ID，外键 |
| date | DATE | 预约日期 |
| time_range | VARCHAR(200) | 时间段 |
| status | VARCHAR(20) | 状态（confirmed/checkedin/completed/cancelled） |
| check_in_time | DATETIME | 签到时间 |
| check_out_time | DATETIME | 签退时间 |
| violation | BOOLEAN | 是否违约 |
| created_at | DATETIME | 创建时间 |

### 表4-5 积分记录表（point_records）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键，自增 |
| user_id | BIGINT | 用户ID，外键 |
| points | INT | 积分变动（正为获得，负为扣除） |
| type | VARCHAR(20) | 类型（EARN/SPEND） |
| description | VARCHAR(200) | 变动描述 |
| created_at | DATETIME | 创建时间 |

### 表4-6 每日签到表（daily_checkins）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键，自增 |
| user_id | BIGINT | 用户ID，外键 |
| date | DATE | 签到日期 |

**表关系**：
- 用户表 1:N 预约表（一个用户可预约多次）
- 用户表 1:N 积分记录表（一个用户有多条积分记录）
- 用户表 1:N 每日签到表（一个用户可多次签到）
- 自习室表 1:N 座位表（一个自习室有多个座位）
- 自习室表 1:N 预约表（一个自习室有多个预约）
- 座位表 1:N 预约表（一个座位有多个预约）

## 4.4 系统类图

系统后端类图如图4-4所示。

（此处插入后端类图）

图4-4 后端类图

**主要实体类**：
- User：用户实体
- Room：自习室实体
- Seat：座位实体
- Reservation：预约实体
- PointRecord：积分记录实体
- DailyCheckIn：每日签到实体

**主要控制器类**：
- UserController：用户管理控制器
- ReservationController：预约管理控制器
- RoomController：自习室管理控制器
- SeatController：座位管理控制器
- AdminController：管理员控制器

---

# 5 详细设计

## 5.1 用户登录注册功能设计

用户登录注册功能实现的算法如下：

（此处插入登录注册流程图）

图5-1 用户登录注册流程图

**登录流程**：
1. 用户输入用户名和密码
2. 前端调用 `/api/user/login` 接口
3. 后端验证用户名和密码
4. 验证成功 → 生成JWT Token → 返回Token给前端
5. 前端存储Token到本地存储 → 跳转到首页

**注册流程**：
1. 用户输入用户名、密码、确认密码
2. 前端校验两次密码一致
3. 前端调用 `/api/user/register` 接口
4. 后端检查用户名是否已存在
5. 创建用户 → 初始积分10 → 记录积分变动 → 返回成功

## 5.2 用户端首页设计说明

用户端首页设计如图5-2所示。

（此处插入用户端首页截图）

图5-2 用户端首页

用户端首页主要功能：
- 顶部导航栏：显示系统名称
- 自习室列表：展示所有自习室，点击可查看座位
- 底部导航栏：首页、预约、积分、我的

## 5.3 自习室预约功能设计

预约功能实现的算法如下：

（此处插入预约功能流程图）

图5-3 预约功能流程图

**预约流程**：
1. 用户选择自习室 → 查看座位状态
2. 用户选择座位和日期 → 选择时间段
3. 系统检查积分是否 >= 0（积分不足则拒绝）
4. 系统检查预约时间是否合法（结束时间 > 30分钟后）
5. 系统检查该座位该日期是否有活跃预约（confirmed或checkedin）
6. 检查通过 → 扣除1积分 → 创建预约记录 → 状态设为confirmed

**座位冲突检查**：通过查询该座位该日期是否有 `confirmed` 或 `checkedin` 状态的预约来判断座位是否可用。

## 5.4 签到签退功能设计

签到签退功能实现的算法如下：

（此处插入签到签退流程图）

图5-4 签到签退流程图

**签到流程**：
1. 用户点击签到按钮
2. 系统检查预约状态是否为confirmed
3. 系统检查当前时间是否在预约时间段内
4. 更新预约状态为checkedin → 记录签到时间 → 奖励2积分

**签退流程**：
1. 用户点击签退按钮
2. 系统检查预约状态是否为checkedin
3. 记录签退时间 → 更新预约状态为completed

**违约处理**：
- 预约结束时间过后，系统检查所有活跃预约
- 状态为confirmed（未签到）→ 标记violation=true → 扣除3积分
- 状态为checkedin但未签退 → 标记violation=true → 扣除3积分

## 5.5 积分机制功能设计

积分机制是系统的核心约束机制，通过积分奖惩来规范用户行为。

（此处插入积分流转图）

图5-5 积分流转图

**积分规则**：

| 行为 | 积分变化 | 说明 |
|------|---------|------|
| 注册 | +10 | 新用户注册赠送 |
| 每日签到 | +2 | 每日一次 |
| 预约座位 | -1 | 预约消费 |
| 预约签到 | +2 | 按时签到奖励 |
| 未签到 | -3 | 违约惩罚 |
| 未签退 | -3 | 违约惩罚 |

**积分门槛**：当用户积分 < 0 时，无法预约座位，只能通过每日签到恢复积分。

**积分记录**：每次积分变动都会记录到point_records表，包括变动点数、类型（EARN/SPEND）和描述。

## 5.6 管理后台功能设计

管理后台功能设计如图5-6所示。

（此处插入管理后台截图）

图5-6 管理后台

管理后台主要功能：
- **数据看板**：展示用户数、自习室数、座位数、预约数统计
- **用户管理**：查看所有用户、创建用户、删除用户、调整积分
- **自习室管理**：添加自习室、编辑自习室、删除自习室
- **座位管理**：添加座位、删除座位、启用/禁用座位
- **预约管理**：查看所有预约、删除预约、处理过期预约
- **积分管理**：查看所有积分记录、删除记录（回滚积分）

---

# 6 编码与实现

## 6.1 编码规范说明

### 1、命名规范
- **类名**：使用大驼峰命名法（PascalCase），如 `UserController`、`ReservationRepository`
- **方法名**：使用小驼峰命名法（camelCase），如 `findByUsername`、`createReservation`
- **变量名**：使用小驼峰命名法，如 `userName`、`pointRecord`
- **常量**：使用全大写+下划线，如 `JWT_SECRET`
- **包名**：全小写，如 `org.example.springboot.controller`

### 2、注释与说明规范
- 每个Controller方法添加JavaDoc注释，说明功能、参数和返回值
- 关键业务逻辑添加行内注释说明
- 复杂算法添加步骤说明注释

## 6.2 后端分层架构

后端采用三层架构设计，如图6-1所示。

（此处插入后端分层架构图）

图6-1 后端分层架构

**Controller层（控制器层）**：
- 处理HTTP请求和响应
- 参数校验
- 调用Repository完成数据操作
- 包含：UserController、ReservationController、RoomController、SeatController、AdminController

**Repository层（数据访问层）**：
- 继承JpaRepository
- 提供标准CRUD操作
- 自定义查询方法
- 包含：UserRepository、ReservationRepository、RoomRepository、SeatRepository、PointRecordRepository、DailyCheckInRepository

**Entity层（实体层）**：
- 对应数据库表
- 通过JPA注解实现ORM映射
- 包含：User、Room、Seat、Reservation、PointRecord、DailyCheckIn

**其他层**：
- DTO层：数据传输对象，封装请求/响应数据
- Config层：Web配置（跨域、拦截器注册）
- Interceptor层：JWT认证拦截器
- Util层：JWT工具类

## 6.3 后端核心代码

### 6.3.1 预约功能核心代码

```java
@PostMapping("/create")
public Result<ReservationDTO> create(@RequestBody CreateReservationRequest request, 
                                     HttpServletRequest httpRequest) {
    // Step 1: 获取当前登录用户
    String username = (String) httpRequest.getAttribute("username");
    User user = userOpt.get();

    // Step 2: 积分门槛检查 - 积分小于0时禁止预约
    if (user.getPoints() < 0) {
        return Result.error("积分不足，无法预约");
    }

    // Step 3: 预约时间合法性验证（结束时间 > 30分钟后）
    if (minutesDiff <= 30) {
        return Result.error("预约结束时间必须距离当前时间超过30分钟");
    }

    // Step 4: 查询自习室和座位
    Room room = roomOpt.get();
    Seat seat = seatOpt.get();

    // Step 5: 检查座位是否已被预约（查询confirmed或checkedin状态）
    List<String> activeStatuses = Arrays.asList("confirmed", "checkedin");
    boolean exists = reservationRepository.existsBySeatAndDateAndStatusIn(
        seat, date, activeStatuses);
    if (exists) {
        return Result.error("该座位已被预约");
    }

    // Step 6: 扣除预约积分（-1积分）
    user.setPoints(user.getPoints() - 1);
    userRepository.save(user);

    // Step 7: 记录积分变动
    PointRecord record = new PointRecord();
    record.setPoints(-1);
    record.setType("SPEND");
    record.setDescription("预约座位扣除");
    pointRecordRepository.save(record);

    // Step 8: 创建预约
    Reservation reservation = new Reservation();
    reservation.setStatus("confirmed");
    reservationRepository.save(reservation);

    return Result.success(convertToDTO(reservation));
}
```

### 6.3.2 违约处理核心代码

```java
@PostMapping("/process-expired")
public Result<Integer> processExpiredReservations() {
    for (Reservation reservation : allReservations) {
        // 跳过已处理的违规
        if (reservation.getViolation() != null && reservation.getViolation()) continue;
        
        // 计算预约结束时间，判断是否过期
        if (now.isBefore(reservationEnd)) continue;

        reservation.setViolation(true);

        // 未签到违规：状态仍为confirmed
        if ("confirmed".equals(reservation.getStatus())) {
            user.setPoints(user.getPoints() - 3);  // 扣除3积分
            record.setDescription("未签到违规扣除");
        }
        // 未签退违规：已签到但未签退
        else if ("checkedin".equals(reservation.getStatus())) {
            if (reservation.getCheckOutTime() == null) {
                user.setPoints(user.getPoints() - 3);  // 扣除3积分
                record.setDescription("未签退违规扣除");
            }
        }
    }
}
```

### 6.3.3 JWT认证核心代码

```java
// JWT工具类 - 生成Token
public String generateToken(String username) {
    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + expiration); // 24小时过期
    return Jwts.builder()
            .setSubject(username)
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(secretKey)
            .compact();
}

// JWT拦截器 - 验证Token
@Override
public boolean preHandle(HttpServletRequest request, ...) {
    String token = request.getHeader("token");
    if (!jwtUtil.validateToken(token)) {
        return false;  // Token无效则拒绝
    }
    String username = jwtUtil.getUsernameFromToken(token);
    request.setAttribute("username", username);
    return true;
}
```

### 6.3.4 数据访问层核心代码

```java
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    // 根据用户查询预约
    List<Reservation> findByUser(User user);
    
    // 查询活跃预约（用于座位冲突判断）
    @Query("SELECT r FROM Reservation r WHERE r.room = :room AND r.date = :date AND r.status IN ('confirmed', 'checkedin')")
    List<Reservation> findActiveReservationsByRoomAndDate(@Param("room") Room room, @Param("date") LocalDate date);
    
    // 检查座位是否已被预约
    boolean existsBySeatAndDateAndStatusIn(Seat seat, LocalDate date, List<String> statuses);
}
```

## 6.4 用户端核心代码

用户端目录结构如图6-2所示。

（此处插入用户端目录结构图）

图6-2 用户端目录结构

### 6.4.1 登录注册页面核心代码

```javascript
// login.vue - 登录方法
async doLogin() {
    if (!this.loginForm.username || !this.loginForm.password) {
        uni.showToast({ title: '请输入账号和密码', icon: 'none' })
        return
    }
    const loginResult = await api.user.login(this.loginForm)
    uni.setStorageSync('token', loginResult.token)      // 存储Token
    uni.setStorageSync('username', loginResult.username) // 存储用户名
    uni.showToast({ title: '登录成功', icon: 'success' })
    this.navigateToMain()
}
```

### 6.4.2 API封装核心代码

```javascript
// api.js - 请求封装
const request = (options) => {
    return new Promise((resolve, reject) => {
        uni.request({
            url: `${baseUrl}${options.url}`,
            method: options.method || 'GET',
            data: options.data || {},
            header: {
                'Content-Type': 'application/json',
                'token': uni.getStorageSync('token') || ''  // 自动携带Token
            },
            success: (res) => {
                if (res.statusCode === 200 && res.data.code === 200) {
                    resolve(res.data.data)
                } else {
                    reject(new Error(res.data?.message || '操作失败'))
                }
            }
        })
    })
}
```

## 6.5 管理后台核心代码

管理后台目录结构如图6-3所示。

（此处插入管理后台目录结构图）

图6-3 管理后台目录结构

### 6.5.1 Vite代理配置

```javascript
// vite.config.js
export default defineConfig({
    plugins: [vue()],
    server: {
        port: 3000,
        proxy: {
            '/api': {
                target: 'http://localhost:8080',
                changeOrigin: true
            }
        }
    }
})
```

### 6.5.2 积分管理页面核心代码

```vue
<template>
    <table class="data-table">
        <thead>
            <tr>
                <th>ID</th>
                <th>用户名</th>
                <th>积分变动</th>
                <th>类型</th>
                <th>描述</th>
                <th>创建时间</th>
                <th>操作</th>
            </tr>
        </thead>
        <tbody>
            <tr v-for="record in records" :key="record.id">
                <td>{{ record.id }}</td>
                <td>{{ record.username }}</td>
                <td :class="record.points > 0 ? 'positive' : 'negative'">
                    {{ record.points > 0 ? '+' : '' }}{{ record.points }}
                </td>
                <td>{{ record.type === 'EARN' ? '获得' : '扣除' }}</td>
                <td>{{ record.description }}</td>
                <td>{{ formatDate(record.createdAt) }}</td>
                <td><button @click="handleDelete(record.id)">删除</button></td>
            </tr>
        </tbody>
    </table>
</template>
```

---

# 7 测试说明

## 7.1 登录注册测试

（此处插入登录注册界面截图）

图7-1 登录与注册界面

**表7-1 登录与注册测试表**

| 序号 | 测试输入 | 期望测试结果 | 判定准则 | 实际测试结果 |
|------|---------|-------------|---------|-------------|
| 1 | 输入正确的用户名和密码，点击登录 | 登录成功，跳转到首页 | 与期望结果一致 | 与期望结果一致 |
| 2 | 输入错误的用户名或密码，点击登录 | 登录失败，提示错误信息 | 与期望结果一致 | 与期望结果一致 |
| 3 | 输入新用户名和密码，点击注册 | 注册成功，切换到登录页 | 与期望结果一致 | 与期望结果一致 |
| 4 | 输入已存在的用户名，点击注册 | 注册失败，提示用户名已存在 | 与期望结果一致 | 与期望结果一致 |
| 5 | 输入两次不一致的密码，点击注册 | 注册失败，提示密码不一致 | 与期望结果一致 | 与期望结果一致 |

## 7.2 用户端功能测试

（此处插入用户端功能截图）

图7-2 用户端首页

图7-3 座位选择页面

图7-4 预约确认页面

**表7-2 用户端功能测试表**

| 序号 | 测试输入 | 期望测试结果 | 判定准则 | 实际测试结果 |
|------|---------|-------------|---------|-------------|
| 1 | 选择自习室 | 显示该自习室的所有座位 | 与期望结果一致 | 与期望结果一致 |
| 2 | 选择可用座位和日期，点击预约 | 预约成功，积分减1 | 与期望结果一致 | 与期望结果一致 |
| 3 | 选择已被预约的座位 | 提示"该座位已被预约" | 与期望结果一致 | 与期望结果一致 |
| 4 | 积分不足时预约 | 提示"积分不足，无法预约" | 与期望结果一致 | 与期望结果一致 |
| 5 | 点击签到 | 签到成功，积分加2 | 与期望结果一致 | 与期望结果一致 |
| 6 | 点击签退 | 签退成功，预约完成 | 与期望结果一致 | 与期望结果一致 |
| 7 | 点击每日签到 | 签到成功，积分加2 | 与期望结果一致 | 与期望结果一致 |
| 8 | 重复每日签到 | 提示"今日已签到" | 与期望结果一致 | 与期望结果一致 |
| 9 | 点击取消预约 | 预约取消成功 | 与期望结果一致 | 与期望结果一致 |

## 7.3 管理后台功能测试

（此处插入管理后台截图）

图7-5 管理后台数据看板

图7-6 用户管理页面

图7-7 自习室管理页面

**表7-3 管理后台功能测试表**

| 序号 | 测试输入 | 期望测试结果 | 判定准则 | 实际测试结果 |
|------|---------|-------------|---------|-------------|
| 1 | 管理员登录 | 进入管理后台首页 | 与期望结果一致 | 与期望结果一致 |
| 2 | 查看用户列表 | 显示所有用户信息 | 与期望结果一致 | 与期望结果一致 |
| 3 | 创建新用户 | 用户创建成功 | 与期望结果一致 | 与期望结果一致 |
| 4 | 删除用户 | 用户删除成功 | 与期望结果一致 | 与期望结果一致 |
| 5 | 调整用户积分 | 积分更新成功 | 与期望结果一致 | 与期望结果一致 |
| 6 | 添加自习室 | 自习室添加成功 | 与期望结果一致 | 与期望结果一致 |
| 7 | 编辑自习室 | 自习室信息更新成功 | 与期望结果一致 | 与期望结果一致 |
| 8 | 删除自习室 | 自习室删除成功 | 与期望结果一致 | 与期望结果一致 |
| 9 | 添加座位 | 座位添加成功 | 与期望结果一致 | 与期望结果一致 |
| 10 | 删除座位 | 座位删除成功 | 与期望结果一致 | 与期望结果一致 |
| 11 | 启用/禁用座位 | 座位状态切换成功 | 与期望结果一致 | 与期望结果一致 |
| 12 | 查看预约记录 | 显示所有预约记录 | 与期望结果一致 | 与期望结果一致 |
| 13 | 删除预约 | 预约删除成功 | 与期望结果一致 | 与期望结果一致 |
| 14 | 处理过期预约 | 违约预约被处理，积分扣除 | 与期望结果一致 | 与期望结果一致 |
| 15 | 查看积分记录 | 显示所有积分变动记录 | 与期望结果一致 | 与期望结果一致 |
| 16 | 删除积分记录 | 记录删除，积分回滚 | 与期望结果一致 | 与期望结果一致 |

## 7.4 积分机制测试

（此处插入积分机制测试截图）

图7-8 积分记录页面

**表7-4 积分机制测试表**

| 序号 | 测试输入 | 期望测试结果 | 判定准则 | 实际测试结果 |
|------|---------|-------------|---------|-------------|
| 1 | 新用户注册 | 初始积分 = 10 | 与期望结果一致 | 与期望结果一致 |
| 2 | 每日签到 | 积分 +2 | 与期望结果一致 | 与期望结果一致 |
| 3 | 预约座位 | 积分 -1 | 与期望结果一致 | 与期望结果一致 |
| 4 | 预约签到 | 积分 +2 | 与期望结果一致 | 与期望结果一致 |
| 5 | 未签到（过期后） | 积分 -3，violation标记 | 与期望结果一致 | 与期望结果一致 |
| 6 | 未签退（过期后） | 积分 -3，violation标记 | 与期望结果一致 | 与期望结果一致 |
| 7 | 积分 < 0 时预约 | 提示"积分不足，无法预约" | 与期望结果一致 | 与期望结果一致 |

---

# 8 体会与总结

（此处填写个人的体会和总结）

通过本次大作业的开发，我深入学习了Java Web开发技术，掌握了以下技能：

1. **Spring Boot框架**：学习了Spring Boot的自动配置机制、Spring Data JPA的数据库操作，以及JWT无状态认证方案

2. **前后端分离开发**：理解了前后端分离架构的优势，掌握了RESTful API的设计和实现

3. **UniApp跨平台开发**：学习了使用UniApp开发跨平台小程序，一套代码可同时运行在微信小程序和H5平台

4. **Vue 3前端开发**：掌握了Vue 3的Composition API、Vue Router和Axios的使用

5. **数据库设计**：学习了数据库表结构设计和ER图绘制

6. **积分机制设计**：理解了通过积分奖惩机制来约束用户行为的业务逻辑

**遇到的困难与解决方案**：
- 前后端跨域问题：通过Vite代理配置和后端CORS配置解决
- 座位冲突判断：通过查询该座位该日期是否有活跃状态的预约来解决
- JWT认证实现：通过拦截器统一验证Token，提取用户信息

**不足与改进**：
- 可以增加定时任务自动处理过期预约
- 可以增加预约时间段内的精确冲突检测
- 可以增加更多的管理员功能，如数据统计图表