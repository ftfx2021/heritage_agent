# 🎀 Mock数据管理器使用指南

## 📋 概述

Mock数据管理器是一个用于模拟后端API响应的工具，让前端开发可以独立进行，不依赖后端接口的完成情况。

## 🌸 启用Mock数据

### 方式一：环境变量控制（推荐）

1. **修改环境变量文件**
```bash
# vue3/.env.development
VITE_USE_MOCK = true  # 启用Mock
# 或
VITE_USE_MOCK = false # 使用真实API
```

2. **重启开发服务器**
```bash
npm run dev
```

### 方式二：代码中临时启用

在需要使用Mock的组件中：
```javascript
// 临时启用Mock（仅用于测试）
import { getMockHandler } from '@/api/mockManager'

const testMockLogin = async () => {
  const mockHandler = getMockHandler('POST', '/user/login')
  const result = mockHandler({ username: 'admin', password: '123456' })
  console.log('Mock结果:', result)
}
```

## 🎯 Mock数据特点

### 1. 真实的业务场景
- ✅ 用户名密码验证（admin/123456, user001/123456）
- ✅ 邮箱重复检查
- ✅ 用户不存在的错误处理
- ✅ 权限角色区分（ADMIN/USER）

### 2. 完整的响应格式
```javascript
// 成功响应
{
  "code": "200",
  "data": { /* 具体数据 */ },
  "msg": "操作成功"
}

// 错误响应
{
  "code": "400",
  "data": null,
  "msg": "错误信息"
}
```

## 🔧 添加新的Mock接口

### 1. 在mockManager.js中注册
```javascript
import { registerMockApi, createSuccessResponse, createErrorResponse } from '@/api/mockManager'

// 注册新的Mock接口
registerMockApi('GET', '/posts/list', (params) => {
  const { page = 1, size = 10 } = params
  
  const mockPosts = [
    { id: 1, title: '心理健康小贴士', content: '...' },
    { id: 2, title: '情绪管理技巧', content: '...' }
  ]
  
  return createSuccessResponse({
    records: mockPosts,
    total: 50,
    current: page,
    size: size
  }, '获取帖子列表成功')
})
```

### 2. 在API文件中使用
```javascript
// src/api/post.js
export function getPostList(params, config = {}) {
  return request.get('/posts/list', params, config)
}
```

## 🌟 Mock数据管理

### 当前已支持的接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 用户登录 | POST | /user/login | 支持admin/user001用户 |
| 用户注册 | POST | /user/add | 检查用户名邮箱重复 |
| 获取当前用户 | GET | /user/current | 返回默认用户信息 |
| 获取用户信息 | GET | /user/:id | 根据ID返回用户 |
| 更新用户信息 | PUT | /user/:id | 更新用户基本信息 |
| 修改密码 | PUT | /user/password/:id | 密码修改验证 |
| 忘记密码 | GET | /user/forget | 邮箱验证重置 |
| 退出登录 | POST | /user/logout | 退出登录 |

### 测试账号

```javascript
// 管理员账号
username: 'admin'
password: '123456'

// 普通用户账号  
username: 'user001'
password: '123456'
```

## 💡 开发建议

### 1. 开发流程
1. **前期开发** - 启用Mock进行页面开发
2. **接口联调** - 关闭Mock使用真实API
3. **问题调试** - 临时启用Mock排查前端问题

### 2. Mock数据维护
- 保持Mock数据与真实API响应格式一致
- 及时更新Mock数据以反映业务变化
- 为异常情况提供Mock响应

### 3. 注意事项
- Mock仅在开发环境生效
- 生产环境自动使用真实API
- Mock响应有300ms延迟模拟网络请求

## 🚀 高级用法

### 1. 动态Mock响应
```javascript
registerMockApi('GET', '/user/list', (params) => {
  const { keyword } = params
  
  // 根据搜索关键词返回不同结果
  if (keyword === 'admin') {
    return createSuccessResponse([adminUser])
  }
  
  return createSuccessResponse(allUsers)
})
```

### 2. 模拟网络错误
```javascript
registerMockApi('POST', '/user/login', (params) => {
  // 模拟网络超时
  if (params.username === 'timeout') {
    return createErrorResponse('网络超时', '408')
  }
  
  // 正常处理
  return createSuccessResponse(userData)
})
```

圣上～这样就可以灵活使用Mock数据进行开发啦！✨
