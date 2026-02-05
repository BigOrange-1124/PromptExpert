$env:JAVA_HOME = "D:\JDK\openjdk17"
$env:PATH = "D:\JDK\openjdk17\bin;" + $env:PATH
Set-Location "D:\WorkSpace\PromptOptimize\prompt-optimize-backend"
& "D:\编程相关软件包\maven\apache-maven-3.9.4\bin\mvn" clean compile
