# n8n 工作流 2 — 需求变更全流程

**工作流名称**: EDU 需求变更管理流水线
**工作流 ID**: req-change-pipeline-v1
**生成日期**: 2026-07-06
**对应章节**: 作战计划 D16~D18

---

## 1. 流水线拓扑

```
[CR 变更需求] → [CCB 审批] → [CIA 影响分析] → [约束更新 TLCD]
                                                    ↓
[CRR 回归校验] ← [v2 代码变更] ← [OAS v2 更新] ← [ADR 决策记录]
      ↓
[新基线创立] → [通知完成]
```

---

## 2. 节点详解

| 节点 | 类型 | 输入 | 输出 |
|---|---|---|---|
| CR 提交 | Webhook | 变更需求文档路径 | CR 编号 |
| CCB 审批 | Wait(人工) | CR 内容 | approve/reject |
| CIA 分析 | HTTP Request | CR + SRS + MDS/DTS | CIA 报告 |
| 约束更新 | Code | CIA 影响链路 | TLCD 增量 |
| ADR 决策 | HTTP Request | CIA + 约束 | ADR 文档 |
| OAS v2 | HTTP Request | ADR + 变更清单 | OAS-EDU-V2.yaml |
| v2 代码变更 | HTTP Request | OAS v2 + 约束提示词 | edu_v2/ 源码 |
| CRR 校验 | HTTP Request | v2 diff + 测试 | CRR 报告 |
| 基线创立 | HTTP Request | CRR 通过 | BL-YYYYMMDD-NN/ |
| 通知 | Slack/Email | 基线编号 | — |

## 3. 反馈环

| 环 | 触发条件 | 回退目标 |
|---|---|---|
| CCB 驳回 | decision=reject | CR 修订 |
| CIA 发现问题 | 影响范围过大 | ADR 重新决策 |
| CRR 发现漂移 | Blocker > 0 | v2 代码修复 |

---

*对应期末考核 D18 交付物。*
