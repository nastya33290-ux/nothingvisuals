@echo off
cd /d "C:\Users\pranker\Desktop\NothingVisuals"
call gradlew.bat build --stacktrace > build.log 2>&1
echo ===BUILD_DONE_EXITCODE=%ERRORLEVEL%=== >> build.log
