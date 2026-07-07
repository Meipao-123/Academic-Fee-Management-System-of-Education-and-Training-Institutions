# BL-20260706-02: v2 基线

**基线编号**: BL-20260706-02
**上一基线**: BL-20260624-01 (v1)
**冻结日期**: 2026-07-06
**基线内容**:

| 文件 | 说明 |
|---|---|
| `V1__v2_init.sql` | MySQL 完整 DDL（20 表 / 26 FK / 12 UK / 48 INDEX） |
| `CRR-EDU-V2-变更回归校验报告.md` | 变更回归校验（0 Blocker） |

**变更范围**:
- CR-EDU-002: 智能排课推荐算法
- CR-EDU-004: 学员课时预警与续费提醒
- 数据库: H2 → MySQL

**代码位置**: `edu_v2/` 目录（58 Java 文件）

**验证状态**:
- mvn compile: ✅ BUILD SUCCESS
- compile.js: ✅ 0 错误 0 警告
- CRR 漂移: ✅ 0 Blocker / 0 Major / 0 Minor
