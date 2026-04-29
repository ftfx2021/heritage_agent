# UUID策略B分析报告

## 文件上传策略B适用场景分析

根据 `fileupload.mdc` 文档，**策略B：前端UUID预生成上传** 适用于以下场景：

### 1. 策略B的核心特征
- **适用场景**：新增业务实体场景下的推荐方案
- **核心优势**：
  - 简化流程：避免两阶段提交的复杂性
  - 原子性保证：文件和业务数据使用相同的UUID
  - 用户体验优化：无需等待业务创建完成即可上传文件
  - 容错性强：即使业务创建失败，文件记录也有明确的UUID标识

### 2. 需要使用UUID策略B的模块

基于当前数据库结构和业务场景分析，以下模块**强烈建议**使用UUID策略B：

#### 2.1 非遗作品模块 (heritage_item) ⭐⭐⭐⭐⭐
**原因**：
- 创建作品时需要上传多媒体文件（图片、音频、视频、PDF）
- 通过 `heritage_item_media` 表关联多个文件
- 典型的"先上传文件，后创建业务实体"场景
- 文件上传失败不应影响作品草稿保存

**文件关联**：
- 业务类型：`HERITAGE_ITEM`
- 关联表：`heritage_item_media`
- 文件类型：IMG/VIDEO/AUDIO/PDF

#### 2.2 活动模块 (activity) ⭐⭐⭐⭐
**原因**：
- 创建活动时需要上传封面图片
- 活动可能有多个相关文件（宣传图、文档等）
- 用户体验要求：先上传图片预览，再填写活动信息

**文件关联**：
- 业务类型：`ACTIVITY`
- 关联字段：`cover_file_id`
- 文件类型：IMG

#### 2.3 课程模块 (course) ⭐⭐⭐⭐
**原因**：
- 创建课程时需要上传封面图片
- 课程章节需要上传视频文件
- 教学资源文件上传

**文件关联**：
- 业务类型：`COURSE`
- 关联字段：`cover_file_id`
- 章节视频：`course_chapter.video_file_id`

#### 2.4 商品模块 (shop_product) ⭐⭐⭐⭐
**原因**：
- 创建商品时需要上传商品图片
- 商品详情可能包含多张图片
- 电商场景对图片上传体验要求高

**文件关联**：
- 业务类型：`SHOP_PRODUCT`
- 关联字段：`cover_file_id`
- 可扩展多图支持

#### 2.5 传承人模块 (inheritor) ⭐⭐⭐
**原因**：
- 创建传承人档案时需要上传头像
- 可能需要上传相关证书、作品图片等

**文件关联**：
- 业务类型：`INHERITOR`
- 关联字段：`avatar_file_id`

### 3. 不需要UUID的模块

#### 3.1 用户模块 (user)
**原因**：用户头像更新属于**策略C：直接业务绑定上传**，因为是更新已存在的用户实体

#### 3.2 购物车、订单等模块
**原因**：这些模块不涉及文件上传，或者文件关联通过其他业务实体处理

## 数据库表UUID改造方案

### 需要改造为UUID主键的表：

1. **heritage_item** - 非遗作品表
2. **activity** - 活动表  
3. **course** - 课程表
4. **shop_product** - 商品SPU表
5. **inheritor** - 传承人表

### 改造策略：

#### 方案A：渐进式改造（推荐）
- 保持现有 `bigint` 主键不变
- 添加 `uuid` 字段作为业务标识
- 文件上传使用 `uuid` 字段关联
- 逐步迁移到完全UUID主键

#### 方案B：完全改造
- 直接将主键改为 `VARCHAR(36)` 类型
- 支持UUID和数字ID混合使用
- 需要更新所有外键关联

## 实施建议

### 第一阶段：添加UUID字段
```sql
-- 为需要UUID策略的表添加uuid字段
ALTER TABLE heritage_item ADD COLUMN uuid VARCHAR(36) UNIQUE COMMENT '业务UUID';
ALTER TABLE activity ADD COLUMN uuid VARCHAR(36) UNIQUE COMMENT '业务UUID';  
ALTER TABLE course ADD COLUMN uuid VARCHAR(36) UNIQUE COMMENT '业务UUID';
ALTER TABLE shop_product ADD COLUMN uuid VARCHAR(36) UNIQUE COMMENT '业务UUID';
ALTER TABLE inheritor ADD COLUMN uuid VARCHAR(36) UNIQUE COMMENT '业务UUID';

-- 添加索引
CREATE INDEX idx_heritage_item_uuid ON heritage_item(uuid);
CREATE INDEX idx_activity_uuid ON activity(uuid);
CREATE INDEX idx_course_uuid ON course(uuid);
CREATE INDEX idx_shop_product_uuid ON shop_product(uuid);
CREATE INDEX idx_inheritor_uuid ON inheritor(uuid);
```

### 第二阶段：更新文件关联逻辑
- 修改 `sys_file_info.business_id` 字段类型为 `VARCHAR(50)` 以支持UUID
- 更新文件上传接口支持UUID格式的 `businessId`
- 前端实现UUID生成和预上传逻辑

### 第三阶段：业务代码适配
- 实体类添加UUID字段
- Service层支持UUID查询和创建
- Controller层适配UUID参数

## 优先级排序

1. **heritage_item** (最高优先级) - 核心业务，文件关联复杂
2. **shop_product** (高优先级) - 电商体验关键
3. **activity** (中优先级) - 活动发布频率较高
4. **course** (中优先级) - 教学资源管理
5. **inheritor** (低优先级) - 相对静态的档案管理

## 技术实现要点

1. **UUID生成**：前端使用 `crypto.randomUUID()` 或降级方案
2. **格式验证**：后端严格验证UUID格式
3. **唯一性检查**：数据库层面保证UUID唯一性
4. **兼容性**：同时支持数字ID和UUID查询
5. **错误处理**：文件上传失败时的清理机制

## 预期收益

1. **用户体验提升**：文件上传不再阻塞表单填写
2. **系统稳定性**：减少两阶段提交的复杂性和失败点
3. **开发效率**：统一的文件上传处理逻辑
4. **扩展性**：为未来的分布式架构做准备







