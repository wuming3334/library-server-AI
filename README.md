项目亮点总结
1. 高并发优化
乐观锁防超卖：数据库UPDATE原子操作 + WHERE条件，无需额外配置
Redis缓存：Spring Cache注解缓存图书详情，减少数据库压力
行级锁机制：同一记录串行执行，不同记录并行处理
2. 架构设计
分层清晰：Controller → Service → Mapper，职责分明
统一异常处理：GlobalExceptionHandler全局捕获
统一响应格式：Result封装返回数据
3. 技术栈
Spring Boot 3.2.5 + Java 21（最新稳定版）
MyBatis + PageHelper分页
JWT认证 + Spring Security权限控制
Redis缓存（Spring Cache）
Knife4j接口文档
4. 业务特性
借阅限制：最多3本、逾期禁止借阅
动态库存：自动计算可用库存和状态
逻辑删除：软删除保护数据
分类管理：支持图书分类筛选
5. 代码质量
Lombok简化代码
参数校验（Validation）
事务控制（@Transactional）
RESTful API设计
