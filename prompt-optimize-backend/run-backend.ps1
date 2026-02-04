$env:JAVA_HOME = "D:\AI\idea\IntelliJ IDEA Community Edition 2024.3.2.2\jbr"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

Set-Location "D:\WorkSpace\promptOptimize\prompt-optimize-backend"

& "D:\AI\idea\IntelliJ IDEA Community Edition 2024.3.2.2\plugins\maven\lib\maven3\bin\mvn.cmd" spring-boot:run
