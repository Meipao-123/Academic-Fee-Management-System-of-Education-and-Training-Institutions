# SKILL-004: 多级审批流 AOP 注入

**用途**: 为任意 CRUD 操作添加多级审批流程（如退费申请→主管→财务→校长）。

**步骤**:
1. 定义 `@ApprovalFlow(steps = {"SUPERVISOR", "FINANCE", "PRINCIPAL"})` 注解
2. 实现 `ApprovalAspect` → 环绕通知，根据当前状态路由到下一审批节点
3. Entity 必须包含 `status` 字段 + `ApprovalStatus` 枚举
4. Controller 添加 `POST /{resource}/{id}/approve` 端点
5. 审批阈值通过 `t_adm_system_config` 配置（如 >5000 需主管、>20000 需校长）

**验收标准**: 不同金额自动路由到对应审批节点 + 越级审批被拒绝

**参考约束**: C-ARCH-0006（审计日志）
