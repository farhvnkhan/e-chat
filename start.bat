@echo off
cd /d "%~dp0"
if exist e-chat-new.jar move /y e-chat-new.jar e-chat.jar >nul
start "" javaw -jar e-chat.jar
