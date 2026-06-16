@echo off
cd /d "C:\Users\pranker\Desktop\NothingVisuals"
call gradlew.bat genSources > gensources.log 2>&1
echo ===GENSOURCES_DONE_EXITCODE=%ERRORLEVEL%=== >> gensources.log
