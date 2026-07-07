# SKILL-003: OpenAPI 契约版本递增

**用途**: OAS 契约从 v1 升级到 v2，新增/修改端点时保持向后兼容。

**步骤**:
1. 复制 `OAS-EDU-V1.yaml` → `OAS-EDU-V2.yaml`
2. 更新 `info.version` → `"2.0.0"`
3. 新增 `paths` 入口（如 `POST /academic/schedules/recommend`）
4. 修改已有端点时，保留原 schema，新增字段用 `nullable: true` 或默认值
5. 在 `components/schemas` 新增响应 DTO
6. 运行 Swagger UI 确认新端点可见、旧端点未破坏

**验收标准**: `GET /api-docs` 返回的 JSON 包含所有新旧端点 + v1 端点签名不变

**示例**: `POST /academic/schedules/recommend` 的新增定义
