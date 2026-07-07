# SKILL-001: Spring Boot 模块化单体四层创建

**用途**: 在 EDU 项目中新增业务模块时，按标准包结构和分层约束创建骨架代码。

**前置条件**: 项目已按 MDS 模块定义完成，已知模块 ID 和 FR 映射。

**步骤**:
1. 在 `com.meipao.edu.{module}` 下创建包：`controller/` `service/impl/` `repository/` `model/{entity,dto,enums}/` `event/` `config/`
2. 创建 Entity → extends `BaseEntity`（自动获得 id/campusId/deleted）
3. 创建 Repository → `extends JpaRepository<Entity, Long>`
4. 创建 Service interface → 仅暴露必要的公共方法
5. 创建 ServiceImpl → `@Service` + `@Transactional` + `@Auditable`
6. 创建 Controller → `@RestController` + `@RequestMapping("/api/v1/{module}")` + 返回 `ApiResponse<T>`

**验收标准**: `mvn compile` 通过 + Controller 路径与 OAS 一致 + ArchUnit 测试通过

**参考约束**: C-ARCH-0003（四层分层）/ C-MOD-0005（标准包结构）/ C-CODE-0001（ApiResponse）

**示例**: 参考 `edu.crm` 模块的 Lead/LeadController/LeadService/LeadRepository 完整四层实现。
