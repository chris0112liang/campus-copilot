  方案2️⃣：按需依赖（推荐生产环境使用）

   根据你模块需要的功能，只引入必要的子模块：

   xml
     <!-- ✅ 基础API模块（必需，包含ApiResult、PageQuery、ErrorCode等） -->
     <dependency>
         <groupId>com.smartcampus</groupId>
         <artifactId>smart-campus-common-api</artifactId>
         <version>${project.version}</version>
     </dependency>

     <!-- ✅ 核心基础设施（包含配置、切面、过滤器、拦截器） -->
     <dependency>
         <groupId>com.smartcampus</groupId>
         <artifactId>smart-campus-common-core</artifactId>
         <version>${project.version}</version>
     </dependency>

     <!-- ⏳ 可选：持久化模块（如果需要Mapper、审计日志） -->
     <dependency>
         <groupId>com.smartcampus</groupId>
         <artifactId>smart-campus-common-persistence</artifactId>
         <version>${project.version}</version>
     </dependency>

     <!-- ⏳ 可选：缓存模块（如果需要多级缓存） -->
     <dependency>
         <groupId>com.smartcampus</groupId>
         <artifactId>smart-campus-common-cache</artifactId>
         <version>${project.version}</version>
     </dependency>

     <!-- ⏳ 可选：工具类模块（如果需要JwtUtil、加密工具） -->
     <dependency>
         <groupId>com.smartcampus</groupId>
         <artifactId>smart-campus-common-util</artifactId>
         <version>${project.version}</version>
     </dependency>
