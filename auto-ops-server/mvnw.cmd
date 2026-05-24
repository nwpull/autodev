@echo off
setlocal

set MAVEN_PROJECTBASEDIR=%~dp0
set MAVEN_HOME=C:\Tools\maven

if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
    echo Maven not found at %MAVEN_HOME%, downloading...
    powershell -ExecutionPolicy Bypass -NoProfile -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; $url='https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip'; $zip='%TEMP%\maven.zip'; Invoke-WebRequest -Uri $url -OutFile $zip -UseBasicParsing; if (Test-Path 'C:\Tools\maven') { Remove-Item 'C:\Tools\maven' -Recurse -Force }; if (Test-Path 'C:\Tools\apache-maven-3.9.9') { Remove-Item 'C:\Tools\apache-maven-3.9.9' -Recurse -Force }; New-Item -ItemType Directory -Path 'C:\Tools' -Force | Out-Null; Expand-Archive -Path $zip -DestinationPath 'C:\Tools' -Force; Rename-Item 'C:\Tools\apache-maven-3.9.9' 'maven' -Force; Write-Output 'Maven installed.'}"
)

"%MAVEN_HOME%\bin\mvn.cmd" %*
