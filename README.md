# 渔船出海申报与监管系统

## 项目简介

面向沿海渔政监管，覆盖出海到回港全闭环的渔船监管后端系统。

## 技术栈

- **Java 17** - 开发语言
- **Spring Boot 3.2.x** - 应用框架
- **MyBatis-Plus 3.5.x** - ORM框架
- **MySQL 8.0** - 数据库
- **Hutool** - 工具类库
- **Lombok** - 简化代码

## 项目模块

```
fishery-supervision/
├── fishing-common/              # 公共模块
│   ├── entity/                  # 通用基础实体
│   ├── exception/               # 异常体系
│   ├── result/                  # 统一返回结果
│   ├── rule/                    # 规则引擎框架
│   ├── statemachine/            # 状态机框架
│   ├── util/                    # 工具类
│   └── config/                  # 公共配置
│
├── fishing-vessel-crew/         # 船舶船员档案模块
│   ├── entity/                  # 渔船、船员、证书、黑名单实体
│   ├── mapper/                  # 数据访问层
│   └── service/                 # 业务服务层
│
├── fishing-voyage/              # 出海申报审批模块
│   ├── enums/                   # 状态枚举、事件枚举、作业类型
│   ├── entity/                  # 申报、随船船员、审批日志
│   ├── mapper/                  # 数据访问层
│   ├── rules/                   # 准入校验规则（证书/黑名单/禁渔期/禁渔区/信用分/船员资质）
│   ├── config/                  # 状态机配置
│   └── service/                 # 申报审批服务
│
├── fishing-sea-monitor/         # 在海监控模块
│   ├── entity/                  # 位置、敏感海域、越界告警、SOS实体
│   ├── mapper/                  # 数据访问层
│   └── service/                 # 位置上报、越界检测、SOS求救服务
│
├── fishing-port-return/         # 回港渔获模块
│   ├── entity/                  # 回港登记、渔获记录、非法渔品类
│   ├── mapper/                  # 数据访问层
│   └── service/                 # 回港登记、幂等补录、合法性校验服务
│
├── fishing-compliance/          # 合规处置模块
│   ├── entity/                  # 违规、处罚、整改、信用记录
│   ├── mapper/                  # 数据访问层
│   └── service/                 # 违规处理、处罚整改、信用扣分服务
│
├── fishing-statistics/          # 统计上报模块
│   ├── dto/                     # 统计数据传输对象
│   └── service/                 # 船数、渔获产量统计服务
│
└── fishing-api/                 # API聚合层
    ├── controller/              # 所有模块REST接口
    └── resources/               # 配置文件
```

## 核心特性

### 1. 状态机驱动出海/回港流程
出海航次状态流转：
```
草稿 → 已提交 → 审核中 → 审核通过/驳回
           ↓              ↓
         待出海 → 在海中 → 返航中 → 已回港 → 已完成
           ↓              ↓
         已取消(可在多个状态触发)
```

### 2. 可配置可扩展的准入校验规则引擎
内置规则（可动态启用/禁用、调整顺序、配置参数）：
- **证书有效期校验** - 渔船和船员的捕捞许可/检验/保险等证书过期校验
- **黑名单校验** - 渔船/船员黑名单拦截
- **禁渔期校验** - 可配置禁渔期起止日期，支持作业类型豁免
- **禁渔区校验** - 可配置敏感海域列表
- **信用分校验** - 可配置最低信用分阈值
- **船员资质校验** - 岗位配置、人数匹配校验

扩展方式：实现 `Rule` 接口并注册为 Spring Bean

### 3. 回港数据幂等补录
- 回港登记基于 `vesselId + returnDate` 生成幂等键
- 渔获记录基于 `voyageId + fishType + weight` 生成幂等键
- 重复提交自动执行更新而非重复插入

### 4. 来源合法性校验
- 校验渔获品类是否属于禁止捕捞品类
- 校验捕捞海域与申报作业海域一致性
- 三级合法性标识：合法/存疑/非法

## 快速开始

### 1. 初始化数据库
```bash
mysql -uroot -p < sql/schema.sql
```

### 2. 修改配置
编辑 `fishing-api/src/main/resources/application.yml` 中的数据库连接信息。

### 3. 编译项目
```bash
mvn clean package -DskipTests
```

### 4. 启动应用
```bash
cd fishing-api
mvn spring-boot:run
```

或运行打包后的 jar：
```bash
java -jar fishing-api/target/fishing-api-1.0.0.jar
```

## API 接口概览

| 模块 | 路径前缀 | 说明 |
|------|----------|------|
| 渔船档案 | `/api/v1/vessels` | 渔船CRUD、信用分管理 |
| 船员档案 | `/api/v1/crews` | 船员CRUD、按船查询 |
| 证书管理 | `/api/v1/certificates` | 各类证书CRUD、有效期校验 |
| 黑名单 | `/api/v1/blacklist` | 黑名单增删查 |
| 出海申报 | `/api/v1/voyages` | 申报提交/审核/出海/回港状态流转 |
| 在海监控 | `/api/v1/sea` | 位置上报、越界告警管理 |
| SOS求救 | `/api/v1/sos` | SOS触发、响应、救援、解决 |
| 回港渔获 | `/api/v1/port-return` | 回港登记、渔获申报（幂等） |
| 合规处置 | `/api/v1/compliance` | 违规、处罚、整改、信用管理 |
| 统计上报 | `/api/v1/statistics` | 船数、渔获产量统计 |

## 默认配置

- 服务端口：8080
- 禁渔期：5月1日 - 8月16日（可通过规则参数配置）
- 最低出海信用分：60分（可配置）
- 违规信用扣分：轻微5分、一般10分、严重20分、特别严重40分
