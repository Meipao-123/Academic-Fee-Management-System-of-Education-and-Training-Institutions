# SKILL-005: 跨模块 Service 接口定义

**用途**: 遵循 C-MOD-0002 约束，在模块间调用时仅通过 interface + DTO 进行。

**步骤**:
1. 在被调用模块根包定义 `public interface XxxService`（如 `edu.crm.StudentService`）
2. 实现放在 `service/impl/XxxServiceImpl`，包级私有
3. 接口方法返回 DTO（不是 Entity），禁止暴露数据库结构
4. 调用方通过 `@Autowired private XxxService` 注入接口（不是 impl）
5. 如需跨模块只读查询，走 MyBatis Mapper（不是 JPA Repository）

**验收标准**: ArchUnit 测试通过（调用方不依赖 impl 包） + Controller 不直接访问其他模块 Repository

**参考约束**: C-MOD-0002（跨模块仅 interface）/ C-MOD-0007（禁止跨模块 SQL）

**反例**: `@Autowired private OtherModuleRepository repo;` ← 直接注入其他模块 Repository
**正例**: `@Autowired private StudentService studentService;` ← 注入接口
