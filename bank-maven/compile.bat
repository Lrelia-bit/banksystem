@echo off
echo Compiling bank-maven project...

set SRC_DIR=d:\Java\shixun\bank-maven\src\main\java
set RES_DIR=d:\Java\shixun\bank-maven\src\main\resources
set OUT_DIR=d:\Java\shixun\bank-maven\target\classes

if not exist "%OUT_DIR%" mkdir "%OUT_DIR%"

echo Compiling Java files...
javac -encoding UTF-8 -d "%OUT_DIR%" -cp "%SRC_DIR%" "%SRC_DIR%"\util\*.java "%SRC_DIR%"\model\*.java "%SRC_DIR%"\dao\*.java "%SRC_DIR%"\service\*.java "%SRC_DIR%"\main\*.java

if errorlevel 1 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Copying resources...
if exist "%RES_DIR%" (
    xcopy /Y /Q "%RES_DIR%\*.properties" "%OUT_DIR%\" 
    xcopy /Y /Q "%RES_DIR%\*.sql" "%OUT_DIR%\"
)

echo Compilation successful!
echo.
echo To run: java -cp "%OUT_DIR%" main.BankSystem
pause
