@echo off
REM pushes a new ver to everyone. only u can run this bc only u got the ssh key
REM b4 running: bump VERSION in src\Client.java n run build.bat first
cd /d "%~dp0"
set KEY=<path-to-ssh-key>
set SERVER=ubuntu@<server-ip>
set /p V=Type the new VERSION number from Client.java: 
> version.txt echo %V%
scp -i "%KEY%" e-chat.jar %SERVER%:e-chat/update/e-chat.jar || goto failed
scp -i "%KEY%" version.txt %SERVER%:e-chat/update/version.txt || goto failed
echo Done! Everyone gets version %V% the next time they start the chat.
pause
exit /b
:failed
echo Upload failed, read the message above.
pause
