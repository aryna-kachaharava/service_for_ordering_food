@echo off
chcp 65001 >nul
if "%1"=="" goto error
if "%2"=="" goto error
start "Client %1" java -ea -esa -Dfile.encoding=UTF-8 -cp ".;lib\*" csdev.client.ClientMain %*
goto :eof

:error
echo Invalid number of arguments
echo Syntax: client nic username [host]
