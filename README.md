# MORI Furniture · 家具品牌独立站

> A server-rendered furniture brand website with a built-in admin console — Spring Boot 3.2 + Thymeleaf, H2 file database, immersive Three.js home page, and bilingual (中文 / English) templates.

面向独立家具品牌 MORI 的展示与询单网站：前台沉浸式产品体验，后台可视化管理商品、分类、轮播、询单与站点设置。

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2-6db33f?logo=springboot)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-SSR-005f0f?logo=thymeleaf)
![Three.js](https://img.shields.io/badge/Three.js-immersive-000000?logo=threedotjs)

---

## Highlights · 项目亮点

- **服务端渲染、零前端构建**：Spring Boot + Thymeleaf，`mvn spring-boot:run` 即可运行，部署只需一个 jar。
- **内置管理后台**：商品 CRUD、分类、轮播、询单、站点设置（文案 / 壁纸 / 页脚 / 备案号），改完即时生效无需重启。
- **配置化站点**：`SiteSetting` 键值表 + `DataInitializer` 缺键兜底，后台误删设置也不会白屏。
- **沉浸式首页**：Three.js 场景 + `home-immersive.js`，配合手写 CSS 的滚动动效。
- **双语模板**：`fragments.html` / `fragments-en.html` 与 `site-en.css` / `collection-en.css` 分离中英文页面。
- **H2 文件库**：数据落在 `./data/`，重启不丢；`data.sql` 用 MERGE 幂等初始化 5 分类 / 12 产品 / 3 轮播。
- **一条命令公网演示**：`deploy-public.ps1` 启动应用并通过 localhost.run 建立临时公网隧道。

## Tech Stack · 技术栈

| Layer | Choice |
| --- | --- |
| Language | Java 17 |
| Framework | Spring Boot 3.2 (Web, Thymeleaf, Data JPA, Validation) |
| Database | H2 file mode (`AUTO_SERVER=TRUE`) |
| Frontend | Thymeleaf templates, hand-written CSS, vanilla JS, Three.js |
| Build | Maven |

## Architecture · 架构

```mermaid
flowchart LR
    Visitor[访客] --> C[Controllers]
    Admin[后台 /admin] --> C
    C --> S[Services]
    S --> R[Repositories]
    R --> H2[(H2 file<br/>data/furnituredb-v2)]
    C --> T[Thymeleaf templates]
    T --> Visitor
    T --> Admin
```

## Features · 功能

| Area | Description |
| --- | --- |
| 前台首页 | 沉浸式 Hero、分类导航、精选产品、品牌故事、询单弹窗 |
| 产品 | 分类筛选、产品详情、材质/尺寸/描述、图片画廊 |
| 关于 / 联系 | 品牌介绍、联系方式、微信二维码 |
| 管理后台 | 登录、看板、商品编辑、分类、轮播、询单、站点设置 |
| 站点设置 | 首页标语、壁纸（URL 或上传）、页脚地址/电话/备案号 |
| 双语 | 中文默认，英文入口独立模板与样式 |

## Quick Start · 本地运行

1. 安装 **JDK 17** 与 **Maven 3.6+**
2. 在项目根目录执行：

   ```bash
   mvn spring-boot:run
   ```

3. 打开：

   | 入口 | 地址 |
   | --- | --- |
   | 前台首页 | http://localhost:8081 |
   | 后台管理 | http://localhost:8081/admin |
   | H2 控制台 | http://localhost:8081/h2-console |

   H2 连接：`jdbc:h2:file:./data/furnituredb-v2`，用户 `sa`，密码留空。

### 默认账号

| 项目 | 值 |
| --- | --- |
| 后台账号 | `admin` |
| 后台密码 | `admin123` |

> 默认账号写在 `src/main/resources/application.yml` 的 `app.admin` 下，**上线前请修改**。

## Project Structure · 目录结构

```text
src/main/java/com/furniture
  config/       Web 配置 / 后台拦截器 / 全局设置注入 / 数据兜底
  controller/   前台（首页/产品/分类）+ 后台（Admin/Setting）
  entity/       Product / Category / SiteSetting / Banner / Inquiry
  repository/   Spring Data JPA
  service/      业务层 + 文件上传
src/main/resources
  templates/front     前台页面
  templates/admin     后台页面
  templates/layout    公共片段（导航/页脚/弹窗/侧边栏）
  static/css          手写 CSS（含英文站样式）
  static/js           main.js / admin.js / home-immersive.js
  data.sql            幂等初始化数据
deploy-public.ps1     本地启动 + 临时公网隧道
```

## Data Notes · 数据说明

- H2 文件模式，数据在 `data/`，重启不丢。
- 首次启动由 `data.sql` 初始化 5 个分类、12 个产品、3 张轮播与默认设置；`MERGE` 写法保证重复启动不重复插入。
- 站点文案/壁纸缺键时由 `DataInitializer` 自动补齐，后台删除设置也不会导致页面报错。

## License

Private project. Code shared for portfolio review only.
