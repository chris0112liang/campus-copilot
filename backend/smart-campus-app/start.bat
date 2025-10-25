@echo off
REM 智慧校园系统启动脚本 - 从根目录 .env 加载环境变量

setlocal

REM 读取根目录 .env 文件
for /f "usebackq tokens=1,2 delims==" %%a in ("..\..\. env") do (
    if not "%%a"=="" if not "%%a:~0,1%"=="#" (
        set %%a=%%b
    )
)

REM 启动 Spring Boot 应用
mvnd spring-boot:run -Dspring-boot.run.arguments="--spring.datasource.password=%DB_PASSWORD% --spring.data.redis.password=%REDIS_PASSWORD%"
