# 文件管理系统 - 前端

基于Vue3 + Pinia + Vite + Element Plus开发的前后端分离文件管理系统前端应用。

## 技术栈

- **前端框架**: Vue 3 (Composition API)
- **状态管理**: Pinia
- **构建工具**: Vite
- **UI组件库**: Element Plus
- **路由管理**: Vue Router
- **HTTP客户端**: Axios

## 功能特性

### 用户功能
- ✅ 用户登录/退出
- ✅ 文件上传（支持拖拽）
- ✅ 文件下载
- ✅ 文件删除
- ✅ 文件列表查看（分页、搜索）
- 🚧 图片和视频文件预览
- ✅ 个人中心

### 管理员功能
- ✅ 管理员仪表盘（系统统计）
- 🚧 用户管理（增删改查）
- 🚧 文件管理（查看所有用户文件）
- ✅ 权限控制（不同角色展示不同界面）

## 项目结构

```
frontend/
├── public/              # 静态资源
├── src/
│   ├── api/            # API接口定义
│   │   ├── auth.js     # 认证接口
│   │   ├── file.js     # 文件接口
│   │   └── user.js     # 用户接口
│   ├── assets/         # 静态资源
│   │   ├── images/     # 图片
│   │   └── styles/     # 样式
│   ├── components/     # 公共组件
│   ├── directives/     # 自定义指令
│   │   └── index.js    # v-permission权限指令
│   ├── router/         # 路由配置
│   │   └── index.js    # 路由和路由守卫
│   ├── stores/         # Pinia状态管理
│   │   ├── auth.js     # 认证状态
│   │   ├── file.js     # 文件状态
│   │   └── user.js     # 用户状态
│   ├── utils/          # 工具函数
│   │   ├── request.js  # HTTP请求封装
│   │   ├── auth.js     # 认证工具
│   │   └── file.js     # 文件处理工具
│   ├── views/          # 页面视图
│   │   ├── Login/      # 登录页面
│   │   ├── Dashboard/  # 管理员仪表盘
│   │   ├── FileManager/ # 文件管理
│   │   ├── UserCenter/ # 用户中心
│   │   └── Error/      # 错误页面
│   ├── App.vue         # 根组件
│   └── main.js         # 应用入口
├── .env.development    # 开发环境变量
├── .env.production     # 生产环境变量
├── index.html          # HTML模板
├── package.json        # 项目依赖
├── vite.config.js      # Vite配置
└── README.md           # 项目说明
```

## 开发指南

### 环境要求

- Node.js >= 16.0.0
- npm >= 8.0.0

### 安装依赖

```bash
cd frontend
npm install
```

### 开发模式

```bash
npm run dev
```

访问: http://localhost:3000

### 构建生产版本

```bash
npm run build
```

构建产物将输出到 `dist` 目录。

### 预览生产构建

```bash
npm run preview
```

## 环境变量配置

### 开发环境 (.env.development)

```env
VITE_API_BASE_URL=http://localhost:8080/api
VITE_APP_TITLE=文件管理系统
VITE_UPLOAD_MAX_SIZE=104857600
```

### 生产环境 (.env.production)

```env
VITE_API_BASE_URL=https://api.example.com/api
VITE_APP_TITLE=文件管理系统
VITE_UPLOAD_MAX_SIZE=104857600
```

## 测试账号

### 管理员
- 用户名: admin
- 密码: admin123

### 普通用户
- 用户名: user
- 密码: user123

## 核心功能说明

### 权限控制

系统实现了基于角色的权限控制（RBAC）：

1. **路由级别**: 路由守卫检查用户认证状态和角色权限
2. **组件级别**: 使用v-permission指令控制组件显示
3. **接口级别**: HTTP拦截器自动添加Token

### 文件上传

支持以下功能：
- 拖拽上传
- 点击选择文件
- 多文件同时上传
- 实时显示上传进度
- 文件类型和大小验证

### 文件管理

- 文件列表展示（支持分页）
- 文件搜索和筛选
- 文件下载
- 文件删除（需确认）
- 文件预览（图片和视频）

## 注意事项

1. **后端API**: 本项目为前端项目，需要配合后端API使用
2. **跨域问题**: 开发环境已配置代理，生产环境需要后端配置CORS
3. **文件大小限制**: 默认限制单个文件最大100MB，可通过环境变量调整
4. **浏览器兼容**: 建议使用Chrome、Firefox、Edge等现代浏览器

## 待开发功能

- [ ] 文件预览组件（图片查看器、视频播放器）
- [ ] 文件上传组件（独立组件）
- [ ] 文件列表组件（网格模式）
- [ ] 用户管理页面（完整CRUD）
- [ ] 管理员文件管理页面
- [ ] 文件批量操作
- [ ] 文件搜索优化
- [ ] 用户头像上传
- [ ] 密码修改功能

## 开发规范

### 代码规范
- 组件名使用PascalCase
- 文件名使用kebab-case
- 变量名使用camelCase
- 常量名使用UPPER_SNAKE_CASE

### 提交规范
- feat: 新功能
- fix: 修复bug
- docs: 文档变更
- style: 代码格式调整
- refactor: 重构
- perf: 性能优化
- test: 测试相关
- chore: 构建配置等

## 许可证

MIT License
