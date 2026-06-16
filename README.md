# 宿舍求生：Zombie Dorm

> 你不一定死于丧尸，更可能死于错误的决策和人性的选择。

Vue 3 + Spring Boot 末日生存决策模拟器，课程实训项目。

## 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | Vue 3 + TypeScript + Vite |
| 后端 | Spring Boot 3 + Java 21 |

## 项目结构

```
宿舍求生/
├── backend/          # Spring Boot 后端
├── frontend/         # Vue 3 前端
└── 图片/             # 素材资源
```

## 快速启动

### 环境要求

- **JDK 21+**（设置 `JAVA_HOME`，例如 `C:\Program Files\Java\jdk-24`）
- **Node.js 18+**

> **磁盘空间提示**：若 C 盘空间不足导致 `npm install` 失败，项目已在 `frontend/.npmrc` 中将 npm 缓存配置到 D 盘。安装时建议：
> ```powershell
> $env:TEMP = "D:\2025学期\课程实训\宿舍求生\.tmp"
> $env:TMP  = "D:\2025学期\课程实训\宿舍求生\.tmp"
> cd frontend
> npm install
> ```

### 1. 启动后端

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-24"
cd backend
mvn spring-boot:run
```

后端：http://localhost:8080

### 2. 启动前端

```powershell
cd frontend
npm install
npm run dev
```

前端：http://localhost:5173（API 已代理到 8080）

## Sprint 进度

| Sprint | 模块 | 状态 |
|--------|------|------|
| Sprint 1 | 角色系统（四名舍友、属性、状态显示） | ✅ 已完成 |
| Sprint 2 | 资源系统（食物/水每日消耗、短缺惩罚、结算日志） | ✅ 已完成 |
| Sprint 3 | 探索系统（校园地图、搜索机制） | 🔲 待开发 |
| Sprint 4 | 随机事件（20+ 事件） | 🔲 待开发 |
| Sprint 5 | 感染与尸变系统 | 🔲 待开发 |
| Sprint 6 | 剧情与多结局 | 🔲 待开发 |

## Sprint 2 资源规则

进入 **夜晚结算** 阶段时自动触发：

| 规则 | 说明 |
|------|------|
| 食物消耗 | 每位存活成员 1 份/天 |
| 水消耗 | 每位存活成员 1 份/天 |
| 食物不足 | 全员健康 -15（饥饿） |
| 饮水不足 | 全员健康 -10（脱水） |
| 发烧缺药 | 感染者健康 -8 |
| 全员死亡 | 触发「全灭结局」 |

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/game/new` | 创建新游戏 |
| GET | `/api/game/{gameId}` | 获取游戏状态（含资源预警） |
| POST | `/api/game/{gameId}/advance` | 推进到下一阶段 |
| GET | `/api/game/{gameId}/survivors` | 获取所有成员 |
| GET | `/api/game/roles` | 获取角色职业定义 |

## 四名宿舍成员

| 角色 | 体力 | 智力 | 战斗 | 特点 |
|------|------|------|------|------|
| 程序员 小陈 | 50 | 90 | 30 | 修复设备、破解电子门锁 |
| 体育生 大刘 | 90 | 40 | 85 | 体力高、战斗强 |
| 学霸 小林 | 45 | 95 | 20 | 研究病毒、制作药品 |
| 社牛 阿杰 | 60 | 70 | 50 | 招募幸存者、谈判 |

## 核心玩法循环

```
早晨 → 行动安排 → 外出探索 → 夜晚结算（消耗资源）→ 下一天
```

目标：存活至第 30 天，等待军方救援。
