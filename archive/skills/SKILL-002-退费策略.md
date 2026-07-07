# SKILL-002: 退费计算策略模式

**用途**: 在 Finance 模块实现可扩展的退费金额计算，支持阶梯式/固定比例/特价课程等多种策略。

**前置条件**: `RefundService` 已定义，`t_fin_refund` 表已存在。

**步骤**:
1. 定义 `RefundCalculator` interface → `BigDecimal calculate(Order order, RefundRequest req)`
2. 实现 `TieredRefundCalculator`（阶梯式）/ `FixedRefundCalculator`（固定比例）/ `SpecialCourseRefundCalculator`（特价不退）
3. 创建 `RefundCalculatorFactory` → 根据订单类型和退费区间选择策略
4. 在 `RefundServiceImpl` 注入 Factory，替换硬编码计算
5. 退费规则通过 `t_adm_system_config` 表配置化，支持运行时调整

**验收标准**: 不同订单类型返回正确的退费金额 + 单元测试覆盖 3 种策略

**参考约束**: C-CODE-0005（事务边界 Service）/ C-MOD-0001（依赖方向）

**示例代码**:
```java
public interface RefundCalculator {
    BigDecimal calculate(EnrollmentOrder order, BigDecimal requestAmount);
}
```
