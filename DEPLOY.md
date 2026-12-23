# Deploying e-chat

How I run the server on an Oracle Cloud Ubuntu VM. Replace `<server-ip>` and `<path-to-ssh-key>` with your own.

## First-time setup

1. **Open port 6001:** Oracle Cloud console → Networking → Virtual cloud networks → your VCN → Security Lists → Default Security List → *Add Ingress Rules*: Source CIDR `0.0.0.0/0`, IP Protocol `TCP`, Destination Port `6001` → *Add*.
2. **Upload** (Command Prompt, in the project folder):
   ```
   ssh -i <path-to-ssh-key> ubuntu@<server-ip> "mkdir -p e-chat/update"
   scp -i <path-to-ssh-key> e-chat.jar e-chat.service ubuntu@<server-ip>:e-chat/
   ```
3. **Log in** with `ssh -i <path-to-ssh-key> ubuntu@<server-ip>` and paste this line. Replace `MyPassword` with your own admin password first:
   ```
   echo -n 'MyPassword' | sha256sum | cut -d' ' -f1 > ~/e-chat/admin.txt && echo 1 > ~/e-chat/update/version.txt && sudo iptables -I INPUT 1 -p tcp --dport 6001 -j ACCEPT && sudo netfilter-persistent save && sudo cp ~/e-chat/e-chat.service /etc/systemd/system/ && sudo systemctl daemon-reload && sudo systemctl enable --now e-chat && systemctl status e-chat --no-pager
   ```
   You should see `active (running)`. Type `exit`.

`e-chat.service` makes systemd start the server on boot and restart it if it crashes.

## Updating the server

If you changed server code (`Server`, `ClientHandler`, commands, messages):
```
build.bat
scp -i <path-to-ssh-key> e-chat.jar ubuntu@<server-ip>:e-chat/
ssh -i <path-to-ssh-key> ubuntu@<server-ip> "sudo systemctl restart e-chat"
```
Everyone gets disconnected for a second and the chat history is cleared. Users don't need to do anything.

If you also changed the client (`Client`, `ChatWindow`, `Encryptor`), publish an update as well (below).

## Publishing a client update

1. Change the code and increase `VERSION` in `src/Client.java` (e.g. 1 → 2).
2. Run `build.bat`.
3. Run `publish.bat` and type the same number.

The next time anyone opens the chat, it downloads the new version, says *"Updated! Start the chat again."*, and runs it on the next start.

## Changing the admin password

Log in to the server and run (with your new password):
```
echo -n 'NewPassword' | sha256sum | cut -d' ' -f1 > ~/e-chat/admin.txt
```
It works right away, no restart needed.

## Setting the encryption key

Make a random secret on the server:
```
openssl rand -hex 32 > ~/e-chat/key.txt && chmod 600 ~/e-chat/key.txt && sudo systemctl restart e-chat
```
Put the same `key.txt` next to `e-chat.jar` for every client. Clients without it can't connect or auto-update, so publish the new version and let everyone update **before** adding the key.

## Giving the chat to friends

Send them `e-chat.jar`, `start.bat` and `key.txt` in a folder, privately. They install Java (https://adoptium.net) and double-click `start.bat`.
