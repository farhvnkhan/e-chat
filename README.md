# e-chat

A small encrypted group chat I wrote in plain Java to practise object-oriented design, networking and threads. No frameworks, no external libraries: just sockets, Swing and `javax.crypto`, in 18 small classes (about 590 lines). It's a practice project, and I keep coming back to it to get better at Java.

![screenshot](screenshot.png)

**Highlights**
- Multithreaded TCP server that handles many users at once
- Every message is encrypted with AES-128-GCM
- Admin commands (kick, ban) behind a SHA-256-hashed password
- Built-in auto-update: clients download the new version on their own
- Adding a new `/command` means writing one class and registering it in `Server`

**Tech:** Java 8+, Swing, TCP sockets, `javax.crypto`, `HttpURLConnection`, systemd (for running the server on a Linux VM)

## Features

- Enter your name and you're in one shared group chat. Everyone sees who joins and leaves.
- New people see the last 50 messages, so they know what's going on.
- Your own lines show as **You:** in blue, other names in red, server notices in grey.
- `/who` (or the **Online** button) lists who's online and which country they're in, e.g. `Ali (Pakistan)`.
- `/msg Name text` sends a private message.
- `/admin password` makes you admin. Admins can `/kick Name` and `/ban Name` (a ban blocks both the name and the IP).
- When I publish a new version, everyone gets it the next time they open the chat.

## How it works

```
 Client (Ali)  ─┐
 Client (Sara) ─┼── TCP ──► Server (port 6001) ──► sends each message to everyone online
 Client (You)  ─┘
```

Each client keeps one TCP connection open to the server. The server starts a `ClientHandler` thread for every person, so one slow user never blocks the others. Normal text becomes a `ChatMessage` that gets sent to everyone. Anything starting with `/` is looked up in a `HashMap` of `Command` objects and run.

### Threads

- **Server:** one thread per user. They all share the same lists (online users, bans, history), so those methods are `synchronized` and only one thread can change them at a time.
- **Client:** the main thread waits for messages from the server, while Swing's own thread handles typing and buttons. New messages are passed to the Swing thread with `SwingUtilities.invokeLater`, because Swing isn't thread-safe.

### OOP design

| Idea | Where it shows up |
|---|---|
| **Encapsulation** | All fields are `private`. Other classes go through methods like `server.ban(user)` and never touch the online list directly. |
| **Abstraction** | `Message` is an abstract class and `Command` is an interface. The server only knows that a message can `format()` itself and a command can `execute()`. |
| **Inheritance** | `Admin extends User`, `PrivateMessage extends ChatMessage`, `BanCommand extends KickCommand` (reuses all of kick's checks and only changes the punishment). |
| **Polymorphism** | `broadcast(Message)` calls `format()` and each message type formats itself. `isAdmin()` is `true` for an `Admin` and `false` for a `User`, with no type checks. |

### Encryption

`Encryptor` uses AES-128 in GCM mode. Every message gets a fresh random 12-byte IV, so the same text never looks the same twice on the network. The IV is sent in front of the encrypted bytes, and the whole thing is sent as Base64. GCM also notices if a message was changed on the way. The key comes from `key.txt`, which stays off GitHub ([how to set it](DEPLOY.md#setting-the-encryption-key)).

### Admin login

The server never stores the admin password, only its SHA-256 hash in `admin.txt`. When someone types `/admin password`, the server hashes what they typed and compares. If it matches, their `User` object is swapped for an `Admin` object.

### Kick and ban

The server closes that person's socket. Their `ClientHandler` hits an exception while reading and cleans up after itself. A ban also adds their name and IP to a list that's checked whenever someone joins.

### Auto-update

1. On connect, the server sends the newest version number.
2. If it's higher than the client's `VERSION`, the client downloads the new jar and saves it as `e-chat-new.jar`.
3. Windows locks a running jar, so the program can't overwrite itself. Instead, `start.bat` swaps the files the next time the chat starts.

Only someone with SSH access to the server can upload a new version.

### Country lookup

When someone joins, the server asks the free [ip-api.com](https://ip-api.com) API which country their IP is in. It runs on that user's own thread with a 3-second timeout, so a slow API never holds anyone else up. If anything fails, it just shows "Unknown".

## Classes

| Class | What it does |
|---|---|
| `Server` | Keeps the online users, ban list, chat history and commands. Sends messages to everyone |
| `ClientHandler` | One thread per user on the server. Reads their messages and runs commands |
| `Client` | The program people run. Checks for updates, asks for your name, sends and receives |
| `ChatWindow` | The Swing window: buttons, chat log, text box, Send button |
| `Encryptor` | AES encryption and decryption |
| `CountryLookup` | Gets a user's country from their IP |
| `User`, `Admin` | A person in the chat. An `Admin` is a `User` who can kick and ban |
| `Message` | Abstract base for anything shown in the chat |
| `ChatMessage`, `SystemMessage`, `PrivateMessage` | The kinds of message. Each one formats itself |
| `Command` | Interface for every `/` command |
| `WhoCommand`, `MsgCommand`, `AdminCommand`, `KickCommand`, `BanCommand` | One class per command |

## Run it locally

You need a JDK (8 or newer). On Windows, in the project folder:

```
build.bat
mkdir update
echo 1 > update\version.txt
```

Put the SHA-256 hash of a test password into `admin.txt`, then start the server:

```
java -cp e-chat.jar Server
```

Double-click `start.bat` two or three times to open a few chat windows and talk to yourself.

`SERVER` in `src/Client.java` is set to `localhost`. For a real setup, change it to your server's IP. See [DEPLOY.md](DEPLOY.md) for putting the server online.

## Limitations and what I'd do next

- **Everyone shares one AES key**, read from `key.txt`. Without that file it falls back to a default key that's public in this repo, so that's only for local testing. It's also not end-to-end: the server can read every message. Next step: use TLS, so each connection agrees on its own key.
- **Bans and chat history only live in memory**, so a server restart clears them. Next step: save them to a file.
- **Banning by IP** also blocks other people on the same network.
- **Emojis show in one colour**, because Swing can't draw colour emojis.
