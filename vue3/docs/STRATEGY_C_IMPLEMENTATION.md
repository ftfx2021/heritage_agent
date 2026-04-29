# 策略C（直接业务绑定上传）实现说明

## 问题分析

在编辑功能中，文件上传应该使用策略C（直接业务绑定上传），而不是策略B（UUID预生成上传）。这是因为：

1. **编辑场景**：业务实体已经存在，有明确的业务ID
2. **数据一致性**：新上传的文件应该直接关联到现有的业务实体
3. **用户体验**：用户期望在编辑时上传的文件立即与当前作品关联

## 实现方案

### 1. HeritageMediaUpload 组件增强

#### 新增 Props
```javascript
// 业务ID（策略C使用）
businessId: {
  type: [String, Number],
  default: null
},
// 是否使用策略C（直接业务绑定上传）
useStrategyC: {
  type: Boolean,
  default: false
}
```

#### 修改上传逻辑
```javascript
function handleCustomRequest(options) {
  // ... 文件检查 ...
  
  let businessInfo
  
  if (props.useStrategyC && props.businessId) {
    // 策略C：直接业务绑定上传（用于编辑已存在的业务实体）
    businessInfo = {
      businessType: props.businessType,
      businessId: props.businessId, // 使用已存在的业务ID
      businessField: props.businessField
    }
    console.log('使用策略C（直接业务绑定上传）:', businessInfo)
  } else {
    // 策略B：前端UUID预生成上传（用于创建新业务实体）
    const businessUUID = generateBusinessUUID(props.businessType)
    businessInfo = {
      businessType: props.businessType,
      businessId: businessUUID,
      businessField: props.businessField
    }
    console.log('使用策略B（UUID预生成上传）:', businessInfo)
  }
  
  // 使用FileApi进行上传
  uploadBusinessFile(file, businessInfo, false, callbacks)
}
```

### 2. 编辑页面配置

```vue
<HeritageMediaUpload
  v-model="uploadedMedia"
  media-type="ALL"
  business-type="HERITAGE_ITEM"
  business-field="media"
  :business-id="formData.id"
  :use-strategy-c="!!formData.id"
  :max-count="20"
  :max-size="100"
  :readonly="false"
  @upload-success="handleMediaUploadSuccess"
  @remove="handleMediaRemove"
/>
```

#### 关键配置说明
- `:business-id="formData.id"` - 传递当前作品的ID
- `:use-strategy-c="!!formData.id"` - 只有当有ID时才启用策略C
- 其他配置保持不变

### 3. 数据流程

#### 编辑页面初始化
1. 组件加载时，`formData.id` 为空字符串
2. `useStrategyC` 为 `false`，此时如果用户上传文件会使用策略B

#### 获取作品详情后
1. `fetchItemDetail` 成功后，`formData.id` 被设置为实际的作品ID
2. `useStrategyC` 变为 `true`
3. 此后的文件上传会使用策略C，直接关联到当前作品

#### 文件上传流程
```
用户选择文件 
  ↓
handleCustomRequest 被调用
  ↓
检查 useStrategyC && businessId
  ↓
如果为 true：使用策略C（直接绑定到 formData.id）
如果为 false：使用策略B（生成新UUID）
  ↓
调用 uploadBusinessFile API
  ↓
文件上传到服务器并关联到对应的业务实体
```

## 调试信息

为了确保实现正确，添加了以下调试信息：

### 编辑页面调试
```javascript
console.log('编辑页面 - 获取到的作品详情:', res)
console.log('编辑页面 - formData.id:', formData.id)
```

### 组件调试
```javascript
console.log('HeritageMediaUpload - props检查:', {
  useStrategyC: props.useStrategyC,
  businessId: props.businessId,
  businessType: props.businessType,
  businessField: props.businessField
})
```

## 验证方法

1. **打开编辑页面**：检查控制台输出，确认 `formData.id` 正确获取
2. **上传文件**：检查控制台输出，确认使用了策略C
3. **检查数据库**：确认文件记录的 `business_id` 字段是作品ID而不是新生成的UUID

## 与创建页面的区别

| 场景 | 策略 | business-id | use-strategy-c |
|------|------|-------------|----------------|
| 创建页面 | 策略B | 自动生成UUID | false |
| 编辑页面 | 策略C | formData.id | !!formData.id |

## 注意事项

1. **响应式绑定**：确保 `:business-id` 和 `:use-strategy-c` 都是响应式的
2. **时序问题**：组件初始化时可能 `formData.id` 还未加载，使用 `!!formData.id` 确保正确的布尔值
3. **调试信息**：生产环境中应移除调试 console.log
4. **错误处理**：确保文件上传失败时有适当的错误提示

## 后续优化

1. 可以考虑添加文件替换功能（replaceOld 参数）
2. 可以添加文件上传进度显示
3. 可以添加文件预览功能的增强









