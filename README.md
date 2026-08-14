# 高考志愿推荐系统

一个面向高考考生志愿填报场景的 Web 应用，提供高校/专业查询、分数位次换算、冲稳保模拟填报、志愿表管理，以及基于用户分数相似度的**个性化推荐**能力。

- 后端：Spring Boot + MyBatis-Plus + MySQL
- 前端：Vue 3 + Vite + Element Plus

---

## 目录

1. [功能特性](#功能特性)
2. [技术栈](#技术栈)
3. [项目结构](#项目结构)
4. [环境要求](#环境要求)
5. [快速开始](#快速开始)
6. [接口说明](#接口说明)
7. [核心模块说明](#核心模块说明)
8. [数据库表结构](#数据库表结构)
9. [注意事项与已知问题](#注意事项与已知问题)

---

## 功能特性

| 模块        | 说明                               |
| --------- | -------------------------------- |
| 用户模块      | 登录、注册                            |
| 高校查询      | 高校列表、985/211/双一流筛选、按省份筛选、按名称搜索   |
| 专业查询      | 专业列表、按学科类别分类、按名称搜索               |
| 学校详情      | 学校基本信息、历年录取分数、开设专业及录取数据          |
| 分数位次      | 根据高考分数换算省内位次                     |
| 模拟填报      | 按「可冲击 / 较稳妥 / 可保底」三档推荐学校，并计算录取概率 |
| 志愿表       | 添加 / 删除志愿（学校 + 最多 6 个专业）         |
| **个性化推荐** | 基于用户分数相似度的协同过滤，推荐相似考生填报过的高校      |

---

## 技术栈

**后端**

- Java 17
- Spring Boot 3.2.3
- MyBatis-Plus 3.5.5
- MySQL + Druid 连接池
- Lombok

**前端**

- Vue 3.4
- Vite 5
- Vue Router 4
- Element Plus 2.8
- Axios
- ECharts 5

---

## 项目结构

```
高考志愿推荐系统/
├── gk_system.sql                 # 数据库初始化脚本（建表 + 种子数据）
├── README.md
├── gkvr_system_backend-main/
│   └── gkvr_system_backend-main/
│       ├── pom.xml
│       └── src/main/
│           ├── java/com/scu/gkvr_system_backend/
│           │   ├── GkvrSystemBackendApplication.java   # 启动类
│           │   ├── config/          # MyBatis-Plus 分页等配置
│           │   ├── controller/      # 各模块 Controller
│           │   ├── mapper/          # MyBatis-Plus Mapper 接口
│           │   ├── pojo/            # 实体类
│           │   ├── service/         # Service 接口
│           │   ├── service/impl/    # Service 实现
│           │   └── utils/           # Result 统一返回、UserCF 协同过滤
│           └── resources/
│               ├── application.yml  # 数据库等配置
│               └── mapper/          # XML 映射文件
└── gkvr_system_frontend-main/
    └── gkvr_system_frontend-main/
        └── gkvr_system_frontend-main/
            ├── package.json
            ├── vite.config.js       # dev 代理 /api -> 127.0.0.1:8080
            ├── index.html
            └── src/
                ├── main.js
                ├── App.vue
                ├── router/index.js  # 路由
                ├── utils/request.js # Axios 封装
                ├── components/      # 公共组件
                ├── assets/          # 静态资源 / 本地 JSON
                └── views/           # 页面
```

---

## 环境要求

- JDK 17+
- Maven 3.6+
- Node.js 18+（前端）
- MySQL 8.0+

---

## 快速开始

### 1. 初始化数据库

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS gkvr_system DEFAULT CHARACTER SET utf8mb4;

-- 导入表结构与数据
mysql -u root -p gkvr_system < gk_system.sql
```

> 脚本 `gk_system.sql` 已包含全部表结构及种子数据。

### 2. 配置后端数据库连接

编辑 `gkvr_system_backend-main/gkvr_system_backend-main/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    druid:
      url: jdbc:mysql://localhost:3306/gkvr_system
      username: root
      password: 123456
```

### 3. 启动后端

```bash
cd gkvr_system_backend-main/gkvr_system_backend-main
mvn spring-boot:run
```

后端默认运行在 `http://localhost:8080`。

### 4. 启动前端

```bash
cd gkvr_system_frontend-main/gkvr_system_frontend-main/gkvr_system_frontend-main
npm install
npm run dev
```

前端开发服务器默认运行在 `http://localhost:5173`，`/api` 路径已代理到后端 `8080` 端口。

---

## 接口说明

统一返回结构（`utils/Result`）：

```json
{ "code": 200, "message": "success", "data": {} }
```

> `code = 200` 表示成功，其他值表示失败。

### 用户模块

| 方法   | 路径               | 说明  |
| ---- | ---------------- | --- |
| POST | `/user/login`    | 登录  |
| POST | `/user/register` | 注册  |

### 高校信息 `/schoolInfo`

| 方法  | 路径                                              | 说明       |
| --- | ----------------------------------------------- | -------- |
| GET | `/schoolInfo/all?page=`                         | 高校列表（分页） |
| GET | `/schoolInfo/985?page=`                         | 985 高校   |
| GET | `/schoolInfo/211?page=`                         | 211 高校   |
| GET | `/schoolInfo/doublehigh?page=`                  | 双一流高校    |
| GET | `/schoolInfo/getByProvince?page=&provinceName=` | 按省份筛选    |
| GET | `/schoolInfo/searchByName?page=&schoolName=`    | 按名称搜索    |

### 专业信息 `/majorInfo`

| 方法  | 路径                                         | 说明        |
| --- | ------------------------------------------ | --------- |
| GET | `/majorInfo/getSortedMajors?page=&type=`   | 按类别分页查询专业 |
| GET | `/majorInfo/searchByName?page=&majorName=` | 按名称搜索专业   |

### 学校详情 `/schoolInfoDetail`

| 方法  | 路径                            | 说明                 |
| --- | ----------------------------- | ------------------ |
| GET | `/schoolInfoDetail?schoolId=` | 学校详情（含历年分数、专业录取数据） |

### 分数位次与模拟填报 `/scoreRank`

| 方法  | 路径                                      | 说明                                   |
| --- | --------------------------------------- | ------------------------------------ |
| GET | `/scoreRank/getRank?score=`             | 分数 → 位次换算                            |
| GET | `/scoreRank/getReco?page=&score=&risk=` | 按风险档位推荐学校（risk：可冲击 / 较稳妥 / 可保底 / 全部） |

### 志愿表 `/userVoluntary`

| 方法   | 路径                                      | 说明     |
| ---- | --------------------------------------- | ------ |
| GET  | `/userVoluntary/getVoluntary?username=` | 查询用户志愿 |
| POST | `/userVoluntary/addVoluntary`           | 添加志愿   |
| POST | `/userVoluntary/deleteVoluntary`        | 删除志愿   |

### 用户信息 `/userinfo`

| 方法   | 路径                            | 说明                              |
| ---- | ----------------------------- | ------------------------------- |
| GET  | `/userinfo/getInfo?username=` | 查询用户报考意向                        |
| POST | `/userinfo/saveInfo`          | 保存报考意向（分数 / 喜欢专业 / 喜欢学校 / 意向省份） |

### 个性化推荐 `/Recommend`

| 方法  | 路径                               | 说明                        |
| --- | -------------------------------- | ------------------------- |
| GET | `/Recommend/School?username=&k=` | 协同过滤推荐高校列表（`k` 为邻居数，默认 5） |

---

## 核心模块说明

### 个性化推荐模块

推荐采用**基于用户的协同过滤（UserCF）**，核心流程如下：

```
前端 RecommendSchool.vue
        │  GET /Recommend/School?username=&k=
        ▼
RecommendController
        ▼
RecommendService.recommendSchoolsWithDetails()
        │
        ├─ 读取全部用户信息(user_info) 与志愿(user_voluntary)
        ├─ 构建「用户 → 学校 → 权重」关系表
        ├─ UserCF 计算用户间分数相似度：similarity = 1 / (1 + |score1 - score2|)
        ├─ 取相似度最高的 k 个邻居
        ├─ 累加邻居填报学校的加权得分（相似度 × 志愿权重）
        ├─ 过滤目标用户已填报的学校
        └─ 按学校名称批量查询详细信息并返回
```

关键文件：

- `controller/RecommendController.java` — 推荐接口
- `service/impl/RecommendService.java` — 数据预处理与编排
- `utils/UserCF.java` — 协同过滤算法（相似度计算、邻居选择、加权推荐）

### 模拟填报（冲稳保）

根据用户分数换算位次，再按风险档位调整位次上下限：

- 可冲击：位次 × 0.6 ~ × 0.9
- 较稳妥：位次 × 0.9 ~ × 1.2
- 可保底：位次 × 1.2 ~ × 1.8

查询对应位次区间内的学校，并估算录取概率。

---

## 数据库表结构

| 表名                   | 说明                      |
| -------------------- | ----------------------- |
| `user`               | 登录账号                    |
| `user_info`          | 用户报考意向（分数、喜欢专业/学校、意向省份） |
| `user_voluntary`     | 用户志愿表                   |
| `school_info`        | 高校基础信息                  |
| `school_info_detail` | 高校详情                    |
| `major_info`         | 专业信息                    |
| `major_score`        | 学校各专业录取分数               |
| `sc_li_score`        | 学校历年录取分数（理科）            |
| `score_rank`         | 分数—位次对照表                |

---

## 注意事项与已知问题

1. **数据库连接**：`application.yml` 中默认账号密码为 `root / 123456`，请按实际环境修改。
2. **种子数据用户名错位**：`user`、`user_info`、`user_voluntary` 三张表的部分用户名存在大小写不一致（如 `tom` 与 `Tom`、`jackson` 与 `json`），另有 `mark` 有志愿记录但无 `user_info` 分数。这不影响运行，但会减少协同过滤可用的相似邻居。如需更丰富的推荐结果，可补充 `user_voluntary` 测试数据。
3. **前端分数输入未做必填校验**：在「报考意向」页若分数留空提交，后端将空串转换为 `Integer` 时可能返回 400。
4. **个性化推荐依赖数据质量**：推荐结果完全来自相似用户的志愿数据，数据越稀疏，推荐越少。
5. **跨域**：后端各 Controller 已通过 `@CrossOrigin` 放开跨域，开发环境也可依赖前端 Vite 的 `/api` 代理。
