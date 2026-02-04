@echo off
set "JAVA_HOME=D:\AI\idea\IntelliJ IDEA Community Edition 2024.3.2.2\jbr"
set "PATH=%JAVA_HOME%\bin;%PATH%"
cd /d "D:\WorkSpace\promptOptimize\prompt-optimize-backend"
"D:\AI\idea\IntelliJ IDEA Community Edition 2024.3.2.2\plugins\maven\lib\maven3\bin\mvn.cmd" spring-boot:run
