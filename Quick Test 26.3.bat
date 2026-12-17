@echo off
setlocal
title Copycats+ 26.3 Quick Test
pushd "%~dp0" || exit /b 1
if not defined COPYCATS_TEST_EULA set "COPYCATS_TEST_EULA=run-light-deadlock-server\eula.txt"
if not exist "%COPYCATS_TEST_EULA%" (
    echo Set COPYCATS_TEST_EULA to the path of an accepted Minecraft server eula.txt.
    goto failed
)
if defined JAVA_HOME_25 set "JAVA_HOME=%JAVA_HOME_25%"
if not defined JAVA_HOME_25 for /d %%D in ("%ProgramFiles%\Eclipse Adoptium\jdk-25*") do if exist "%%D\bin\java.exe" set "JAVA_HOME=%%D"
if not exist "scripts\server-check\check.gradle" goto failed
echo Testing the local Copycats+ source on Minecraft 26.3 with Create Fly 6.0.9-3.
echo The test runs in a separate server world and stops automatically.
echo Running 192 train disassemblies, Board rotation and lighting stress checks...
echo.
call gradlew.bat --console=plain -I scripts/server-check/check.gradle clean runServer -Ptarget_version=26.3 -Pfabric_loader_version=0.20.1 -Pcreate_fly_version=26.3-6.0.9-3 -Pfabric_api_version=0.169.4+26.3 "-PtestEula=%COPYCATS_TEST_EULA%"
if errorlevel 1 goto failed
if not exist "build\server-check\26.3\server\passed" goto failed
echo.
echo PASS - Half Panels, Board rotation and lighting all passed.
set "result=0"
goto done

:failed
echo.
echo FAIL - The checks did not complete successfully. See the output above.
set "result=1"

:done
popd
if /i not "%~1"=="--no-pause" pause
exit /b %result%
