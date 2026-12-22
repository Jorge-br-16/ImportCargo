@echo off
setlocal
set GRADLE_VERSION=8.13
set GRADLE_HOME_LOCAL=%USERPROFILE%\.gradle\aimportcargo\gradle-%GRADLE_VERSION%
if not exist "%GRADLE_HOME_LOCAL%\bin\gradle.bat" (
  echo Descargando Gradle %GRADLE_VERSION% para A Import Cargo...
  if not exist "%USERPROFILE%\.gradle\aimportcargo" mkdir "%USERPROFILE%\.gradle\aimportcargo"
  set ZIP=%TEMP%\gradle-%GRADLE_VERSION%-bin.zip
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile $env:TEMP\gradle-%GRADLE_VERSION%-bin.zip; Expand-Archive -LiteralPath $env:TEMP\gradle-%GRADLE_VERSION%-bin.zip -DestinationPath '%USERPROFILE%\.gradle\aimportcargo' -Force"
  if errorlevel 1 exit /b 1
)
call "%GRADLE_HOME_LOCAL%\bin\gradle.bat" %*
endlocal
