# EDU 设计资产包 v1 — 复用指南

## 资产包结构

```
archive/design-asset-v1/
├── 1-code/          # v1 完整 Java 源码快照
├── 2-contract/      # OAS v1/v2 + TLCD 约束
├── 3-graph/         # MDS 模块定义 + DTS 依赖拓扑 + ASD 架构声明
├── 4-skills/        # 5 个可复用子技能 SKILL.md
├── 5-template/      # CR/CIA/CRR/ADR/TLCD/OAS 文档模板
└── REUSE-GUIDE.md   # 本文件
```

## 如何用此资产包启动类似项目

### 第一步：复制架构骨架
1. 复制 `3-graph/ASD-EDU-V1-架构风格声明.md` → 修改模块名和依赖方向
2. 复制 `3-graph/MDS-EDU-V1-模块定义规范.md` → 替换模块 ID 和 FR 映射
3. 复制 `3-graph/DTS-EDU-V1-依赖拓扑声明.md` → 更新 PlantUML 图

### 第二步：生成约束和契约
4. 复制 `2-contract/TLCD-EDU-V1-三层约束设计.md` → 调整约束编号和引用
5. 复制 `2-contract/OAS-EDU-V1.yaml` → 修改 `info.title` 和 `servers`

### 第三步：代码生成
6. 复制 `1-code/` 下 Core 模块代码（BaseEntity/ApiResponse/Security/Cache）
7. 按 `4-skills/SKILL-001-模块创建.md` 为每个业务模块生成四层代码
8. 运行 ArchUnit 测试验证依赖合规

### 第四步：变更管理
9. 复制 `5-template/` 下模板 → 填写 CR → CIA → CRR → ADR
10. 按 `4-skills/SKILL-003-契约升级.md` 进行 OAS 版本递增

## 关键约束速查

| 约束 | 说明 |
|---|---|
| 四层分层 | Controller→Service→Repository→Model，禁止跨层 |
| 模块依赖 | Core 零依赖，其余按 DTS 拓扑单向 |
| 统一响应 | 所有 Controller 返回 `ApiResponse<T>` |
| 数据隔离 | 所有查询含 `campus_id` |
| 软删除 | 核心数据仅 `deleted=true` |
