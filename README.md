# 粤西水产产销对接服务系统

> 连接湛江、茂名、阳江养殖户与全国采购商，AI 赋能水产供应链高效对接

## 功能模块

| 模块 | 说明 |
|------|------|
| 🦐 供应大厅 | 养殖户发布水产供应（虾/鱼/蚝），支持分类搜索、分页浏览 |
| 🛒 需求大厅 | 采购商发布采购需求，含预算区间、品种要求 |
| 🤖 AI 智能匹配 | DeepSeek 大模型分析供需数据，自动评分+分析理由+行动建议 |
| 📋 产地溯源 | 养殖场资质、饲料、水质、认证信息全程可追溯 |
| 📦 订单管理 | 下单→确认→完成→取消，完整订单状态流转 |
| 📊 价格行情 | ECharts 走势图，基于广东省水产流通与加工协会真实监测数据 |
| 👤 角色权限 | 游客/养殖户/采购商/管理员，SpringSecurity + JWT RBAC |
| 🛡️ 管理后台 | 用户管理、供应审核、数据统计仪表盘 |

## 技术栈

| 层 | 技术 | 版本 |
|----|------|------|
| 后端框架 | SpringBoot | 3.2.5 |
| 安全认证 | SpringSecurity + JWT (jjwt) | 6.2.4 / 0.12.5 |
| ORM | MyBatis-Plus | 3.5.6 |
| 数据库 | MySQL + Redis | 8.x / 7.x |
| AI 模型 | DeepSeek Chat API | — |
| 前端框架 | Vue3 + Vite | 3.4 / 5.2 |
| UI 组件 | Element Plus | 2.7 |
| 图表 | ECharts | 5.5 |
| 状态管理 | Pinia | 2.1 |
| 工具库 | Hutool | 5.8 |

## 项目结构

```
├── backend/                   # SpringBoot 后端
│   ├── pom.xml
│   ├── src/main/java/com/yxsc/
│   │   ├── ai/                # AI 匹配服务
│   │   ├── config/            # Security/JWT/Redis/CORS 配置
│   │   ├── controller/        # REST 接口
│   │   ├── service/           # 业务逻辑层
│   │   ├── mapper/            # MyBatis Mapper
│   │   ├── entity/            # 实体类
│   │   ├── dto/               # 数据传输对象
│   │   ├── common/            # 统一响应/异常处理
│   │   └── utils/             # JWT/Redis 工具
│   └── src/main/resources/
│       ├── application.yml    # 应用配置
│       └── db/schema.sql      # 建表+初始化数据
│
├── frontend/                  # Vue3 前端
│   ├── src/
│   │   ├── api/               # API 请求模块
│   │   ├── router/            # 路由配置+守卫
│   │   ├── store/             # Pinia 状态管理
│   │   ├── views/             # 页面组件
│   │   ├── components/        # 公共组件
│   │   └── assets/            # 全局样式
│   └── public/                # 静态资源(图片等)
│
└── README.md
```

## 快速启动

### 环境要求
- JDK 17+
- MySQL 8.0+
- Redis 7.0+
- Node.js 18+
- Maven 3.8+

### 1. 数据库初始化

```bash
mysql -u root -p < backend/src/main/resources/db/schema.sql
```

这会创建 `yxsc_db` 数据库、7 张表，并导入基于真实行情的初始化数据。

### 2. 后端启动

```bash
cd backend
mvn spring-boot:run
```

启动后访问 http://localhost:8088/doc.html 查看 API 文档。

### 3. 前端启动

```bash
cd frontend
npm install
npm run dev
```

访问 http://localhost:5173

### 4. AI 匹配配置（可选）

在 [platform.deepseek.com](https://platform.deepseek.com) 注册获取 API Key，启动时传入：

```bash
DEEPSEEK_API_KEY=sk-xxxxxxxx mvn spring-boot:run
```

或修改 `application.yml` 中的 `deepseek.api-key`。未配置时自动回退到规则引擎。

## 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 养殖户 | farmer1 | admin123 |
| 养殖户 | farmer2 | admin123 |
| 采购商 | buyer1 | admin123 |
| 采购商 | buyer2 | admin123 |

> 账号由 `DataInitializer` 在应用启动时自动创建，密码使用 BCrypt 加密存储。

## 数据来源

- [广东省水产流通与加工协会](http://znyj.nftec.agri.cn) 2024 年度价格报告
- [广东省水产养殖重点品种监测简报](http://znyj.nftec.agri.cn) 月度出塘价
- [惠农网](https://www.cnhnb.com) 粤西水产供需数据
- 南方农村报 / 农财宝典 水产行情报道

## AI 智能匹配

系统集成 DeepSeek 大模型，在用户点击「开始匹配」后：

1. 自动收集用户所有供需数据
2. 向 DeepSeek 发送品类、品种、价格、数量、描述等多维度信息
3. 大模型返回 0-100 的匹配评分 + 分析理由 + 角色化行动建议
4. 结果按分数降序展示，标注 🤖 AI 分析标签

API Key 未配置时自动降级为规则引擎（品类40分+品种20分+价格30分+数量10分）。
