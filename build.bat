@echo off
echo Building CursePvpBot Plugin...
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% EQU 0 (
    echo Maven found! Checking for JDK...
    
    REM Check if we have a JDK (not just JRE)
    javac -version >nul 2>nul
    if %ERRORLEVEL% EQU 0 (
        echo JDK found! Building with Maven...
        mvn clean package
        if exist target\cursepvpbot-1.0.0.jar (
            echo.
            echo ✅ SUCCESS! Plugin built successfully!
            echo 📁 JAR Location: target\cursepvpbot-1.0.0.jar
            echo.
            echo 🎮 Ready to use on Minecraft 1.21.1!
            echo 📋 Copy this JAR file to your server's plugins folder.
            echo.
            echo Commands: /bot and /summonbot
        ) else (
            echo ❌ Build failed! Check the output above for errors.
        )
    ) else (
        echo ❌ JDK not found! You have JRE but need JDK to compile.
        echo.
        echo 🔧 QUICK SOLUTIONS:
        echo 1. Download JDK: https://adoptium.net/temurin/releases/
        echo 2. Use IntelliJ IDEA: https://www.jetbrains.com/idea/
        echo 3. Use online IDE: https://replit.com/
        echo.
        echo 📖 See QUICK_SOLUTION.md for detailed instructions!
    )
) else (
    echo ❌ Maven not found!
    echo.
    echo Maven should be installed at: C:\Users\SHIWANSHU\maven\apache-maven-3.9.5\bin
    echo Please restart your command prompt and try again.
    echo.
)

echo.
echo 📄 For help: See QUICK_SOLUTION.md
pause
