@echo off
echo Running Bank System...
echo.

set OUT_DIR=d:\Java\shixun\bank-maven\target\classes

set MYSQL_JAR=%USERPROFILE%\.m2\repository\com\mysql\mysql-connector-j\8.0.33\mysql-connector-j-8.0.33.jar
set FASTJSON_JAR=%USERPROFILE%\.m2\repository\com\alibaba\fastjson\1.2.83\fastjson-1.2.83.jar

set CP=%OUT_DIR%
if exist "%MYSQL_JAR%" set CP=%CP%;%MYSQL_JAR%
if exist "%FASTJSON_JAR%" set CP=%CP%;%FASTJSON_JAR%

java -cp "%CP%" main.BankSystem
