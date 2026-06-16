@echo off
cd /d "C:\Users\pranker\Desktop\NothingVisuals"
call gradlew.bat runClient > runclient.log 2>&1
echo ===CLIENT_EXIT=%ERRORLEVEL%=== >> runclient.log
