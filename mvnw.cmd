@REM ----------------------------------------------------------------------------
@REM Maven Wrapper - 使用 IntelliJ IDEA 自带的 Maven
@REM 如果在 PATH 中找不到 mvn，使用 IDEA 内置的 Maven
@REM ----------------------------------------------------------------------------

@REM 检查是否存在 mvn
where mvn >nul 2>nul
if %ERRORLEVEL% EQU 0 (
    mvn %*
    exit /b %ERRORLEVEL%
)

@REM 尝试使用 IntelliJ IDEA 自带的 Maven
set "IDEA_HOME=D:\IntelliJ IDEA Community Edition 2024.3"
if exist "%IDEA_HOME%\plugins\maven\lib\maven-artifact-*.jar" (
    for /f %%i in ('dir /b "%IDEA_HOME%\plugins\maven\lib\maven-artifact-*.jar"') do set "M2_VERSION=%%i"
    set "M2_VERSION=!M2_VERSION:maven-artifact-=!"
    set "M2_VERSION=!M2_VERSION:.jar=!"
)

@REM 使用 IDEA 自带的 Maven 启动器
if exist "%IDEA_HOME%\plugins\maven\maven\bin\mvn.cmd" (
    call "%IDEA_HOME%\plugins\maven\maven\bin\mvn" %*
    exit /b %ERRORLEVEL%
)

@REM 最后尝试：从 IDEA 的类路径中提取 maven
echo 未找到 Maven，请在 IntelliJ IDEA 中打开项目后使用内置 Maven
echo 或者在系统 PATH 中安装 Maven

@REM 创建 .mvn 目录以支持 Maven Wrapper 属性
if not exist ".mvn" mkdir ".mvn"
if not exist ".mvn\jvm.config" echo -Xmx512m > ".mvn\jvm.config"
if not exist ".mvn\maven.config" echo --errors > ".mvn\maven.config"
