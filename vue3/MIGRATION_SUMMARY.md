

















# Element Plus 到 Ant Design Vue 迁移总结

## 迁移完成时间
2025-10-05

## 主要变更

### 1. 依赖更新
- ✅ 移除 `element-plus` 和 `@element-plus/icons-vue`
- ✅ 添加 `ant-design-vue` (^4.0.0) 和 `@ant-design/icons-vue` (^7.0.1)

### 2. 核心文件更新

#### 配置文件
- ✅ `package.json` - 更新依赖项
- ✅ `src/main.js` - 替换 Element Plus 为 Ant Design Vue 的引入
- ✅ `src/styles/element-variables.scss` - 更新为 Ant Design 样式配置

#### 组件文件
- ✅ `src/components/backend/Sidebar.vue` - el-menu → a-menu
- ✅ `src/components/backend/Navbar.vue` - 导航栏组件全面替换
- ✅ `src/components/AuthForm.vue` - 表单组件替换

#### 视图文件
- ✅ `src/views/profile/index.vue` - 个人中心页面
- ✅ `src/views/backend/Dashboard.vue` - 仪表盘
- ✅ `src/views/backend/user/index.vue` - 用户管理
- ✅ `src/views/MockTest.vue` - Mock测试页面
- ✅ `src/views/auth/Login.vue` - 登录页面
- ✅ `src/views/auth/Register.vue` - 注册页面
- ✅ `src/views/auth/ForgotPassword.vue` - 忘记密码页面

#### 工具文件
- ✅ `src/utils/request.js` - ElMessage → message

## 组件映射表

### 布局组件
| Element Plus | Ant Design Vue |
|--------------|----------------|
| el-menu | a-menu |
| el-menu-item | a-menu-item |
| el-sub-menu | a-sub-menu |
| el-breadcrumb | a-breadcrumb |
| el-card | a-card |
| el-tabs | a-tabs |
| el-tab-pane | a-tab-pane |

### 表单组件
| Element Plus | Ant Design Vue |
|--------------|----------------|
| el-form | a-form |
| el-form-item | a-form-item |
| el-input | a-input |
| el-input (password) | a-input-password |
| el-button | a-button |
| el-radio-group | a-radio-group |
| el-radio | a-radio |
| el-upload | a-upload |

### 数据展示
| Element Plus | Ant Design Vue |
|--------------|----------------|
| el-avatar | a-avatar |
| el-tag | a-tag |
| el-alert | a-alert |
| el-divider | a-divider |
| el-space | a-space |
| el-dropdown | a-dropdown |

### 反馈组件
| Element Plus | Ant Design Vue |
|--------------|----------------|
| ElMessage | message |
| ElMessageBox | Modal |

### 图标组件
| Element Plus | Ant Design Vue |
|--------------|----------------|
| @element-plus/icons-vue | @ant-design/icons-vue |
| HomeFilled | HomeOutlined |
| User | UserOutlined |
| Lock | LockOutlined |
| Message | MailOutlined |
| Phone | PhoneOutlined |
| Expand | MenuUnfoldOutlined |
| Fold | MenuFoldOutlined |
| ArrowDown | DownOutlined |
| SwitchButton | LogoutOutlined |
| FullScreen | FullscreenOutlined |
| Aim | FullscreenExitOutlined |

## API 变更说明

### 表单绑定
```javascript
// Element Plus
v-model="formData.field"

// Ant Design Vue
v-model:value="formData.field"
```

### 消息提示
```javascript
// Element Plus
import { ElMessage } from 'element-plus'
ElMessage.success('成功')
ElMessage.error('错误')

// Ant Design Vue
import { message } from 'ant-design-vue'
message.success('成功')
message.error('错误')
```

### 确认对话框
```javascript
// Element Plus
ElMessageBox.confirm('确定吗?', '提示', {
  confirmButtonText: '确定',
  cancelButtonText: '取消',
  type: 'warning'
}).then(() => {
  // 确定
})

// Ant Design Vue
Modal.confirm({
  title: '提示',
  content: '确定吗?',
  okText: '确定',
  cancelText: '取消',
  onOk: () => {
    // 确定
  }
})
```

### 表单布局
```vue
<!-- Element Plus -->
<el-form label-width="100px">
  <el-form-item label="标签">
    <el-input v-model="value" />
  </el-form-item>
</el-form>

<!-- Ant Design Vue -->
<a-form :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }">
  <a-form-item label="标签">
    <a-input v-model:value="value" />
  </a-form-item>
</a-form>
```

## 下一步操作

### 1. 安装依赖
```bash
npm install
# 或
yarn install
```

### 2. 清理旧依赖（可选）
```bash
npm uninstall element-plus @element-plus/icons-vue
```

### 3. 测试应用
```bash
npm run dev
```

### 4. 需要注意的事项
- ✅ 所有 Element Plus 组件已替换为 Ant Design Vue
- ✅ 图标库已更新
- ✅ 消息提示和对话框已更新
- ✅ 表单验证规则保持兼容
- ⚠️ 部分样式可能需要微调以适应 Ant Design 的设计规范
- ⚠️ 建议测试所有功能确保正常运行

## 可能需要调整的地方

1. **主题颜色**: 在 `src/styles/element-variables.scss` 中已配置基础主题色，可根据需要调整
2. **表单验证**: Ant Design Vue 的表单验证与 Element Plus 基本兼容，但建议测试所有表单
3. **响应式布局**: Ant Design 的栅格系统与 Element Plus 略有不同，已按照 Ant Design 规范调整
4. **动画效果**: 两个库的动画效果不同，可能需要微调 CSS 过渡效果

## 参考文档
- [Ant Design Vue 官方文档](https://antdv.com/)
- [Ant Design Vue 组件库](https://antdv.com/components/overview)
- [Ant Design Icons](https://antdv.com/components/icon)
