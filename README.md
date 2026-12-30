# Voxolatile

A Discord bot written in Java (with a handful of Kotlin helpers) built on [Discord4J](https://discord4j.com/) (`v13.0`). It supports local-file voice playback, Groq-powered AI chat, persistent AFK tracking, dynamic rotating presences, text utilities, and server automation.

> **Here be dragons.** This is an experimental hobby project with rough edges, hardcoded quirks, and a few known bugs—see [Known Issues & Caveats](#known-issues--caveats) before running it in anything serious.

## Features

- **AI Chat** — Ask questions with `/ai <prompt>`, get automatic replies in a configured server AI channel (`aiChannelId`), or chat directly with the bot in DMs, powered by Groq (`openai/gpt-oss-120b`).
- **Voice & Music Playback** — Upload and queue audio/video files (`.mp3`, `.wav`, `.ogg`, `.flac`, `.aac`, `.m4a`, `.mp4`, `.mkv`, `.webm`, `.m3u`, `.pls`, `.opus`, `.oga`) via Lavaplayer with Discord DAVE/E2EE support (`libdave` native for Linux `x86-64` included by default). Supports volume up to `750%`, live voice channel status updates, and automatic cleanup of played files.
- **AFK System** — Toggle your AFK status with `/afk <reason>`. State is persisted to `system/afkusers.txt` and `system/afkreasons.txt`, and mentioning an AFK user automatically posts their reason.
- **Dynamic Rotating Status** — `StatusThingy` periodically rotates through built-in statuses and custom lines from `dynamic/statuses.txt` (with optional activity prefixes: `play`, `listen`, `watch`, `stream`, `compete`), with manual overrides via `/status set` and `/status reset`.
- **Server Events & Auto-Reactions** — Configurable member join/leave announcements (`welcomeChannel`, `byeChannel` in `kizzyServerId`) and customizable Unicode or custom emoji auto-reactions.
- **Access Control & Read-Only Mode** — User allowlist (`dynamic/fuckingcoolpeople.txt`) for admin commands, user/server blacklists, and automatic read-only filesystem detection that gracefully disables disk-writing features.
- **Logging & Webhooks** — Startup/shutdown notifications via a public webhook, error/stack-trace reporting via private and secondary error webhooks, and shutdown log archives written to `logs/system/syslog-<startupCounter>.log`.

## Tech Stack & Requirements

- **JDK 27** (configured via `jvmToolchain(27)` in `build.gradle.kts`)
- **Kotlin 2.5.0**
- **Gradle 9.9.4** (via the included Gradle Wrapper: `./gradlew` / `gradlew.bat`)
- **Core Libraries**: Discord4J `3.3.4`, Lavaplayer `2.2.7`, `libdave` `0.2.1` (Linux `x86-64` native only by default), Jackson Databind `2.23.1`, Apache Commons
- **Discord Bot Token** with the **Message Content** and **Server Members** privileged intents enabled in the Discord Developer Portal (slash commands register for both guild and user-install contexts)
- **Groq API Key** (for `/ai`, the AI channel, and DM replies)
- **Discord Webhook URLs** (for logging, startup/shutdown notices, and error reporting)

> **Voice Native Support Notice:** Only the **Linux `x86-64` (glibc)** `libdave` native library (`moe.kyokobot.libdave:natives-linux-x86-64:0.2.1`) is included by default. Natives for other operating systems and architectures (such as Windows, macOS, or Linux ARM/32-bit/musl) are **not** bundled by default and must be added manually as `runtimeOnly` dependencies in `build.gradle.kts` if you want Discord voice support across other OSes or architectures.

## Setup & Configuration

### 1. Clone the repository

```sh
git clone https://github.com/kizzy-june/Voxolatile.git
cd Voxolatile
```

### 2. Create `.env` in the project root

> **Warning:** `.env` is parsed **strictly by 0-based line position** (`Util.readLine(".env", index)` takes everything after the first `=`). Do **not** reorder lines, omit lines, or insert comments/blank lines above line 6.

Create a file named `.env` with these exact 6 lines:

```env
DISCORD_TOKEN=your_discord_bot_token
LOG_WEBHOOK_URL=your_private_logging_webhook_url
GROQ_API_KEY=your_groq_api_key
PUBLIC_WEBHOOK_URL=your_public_status_webhook_url
DEBUG=false
ERROR_WEBHOOK_URL=your_secondary_error_webhook_url
```

| Line (Index) | Purpose |
| :--- | :--- |
| 1 (`0`) | Discord bot token |
| 2 (`1`) | Private logging / error-reporter webhook URL |
| 3 (`2`) | Groq API key |
| 4 (`3`) | Public startup/shutdown webhook URL |
| 5 (`4`) | Debug mode boolean (`true` / `false`) |
| 6 (`5`) | Secondary error webhook URL (used by `gb.paintdev.Util`) |

### 3. Runtime directories & files

On first launch, `EarlyRun` and `Properties2` create any missing folders and files (`dynamic/`, `system/conf.properties`, `queued_music/`, `logs/system/`) and exit so you can review and configure them before starting the bot again.

| Path | Description |
| :--- | :--- |
| `dynamic/fuckingcoolpeople.txt` | One Discord user ID per line; grants access to allowlisted admin commands. |
| `dynamic/userblacklist.txt` | One Discord user ID per line; blocks users from running slash commands. |
| `dynamic/serverblacklist.txt` | One Discord guild ID per line; blocks servers from running slash commands. |
| `dynamic/statuses.txt` | One status per line for `StatusThingy`. Optional prefixes: `play`, `listen`, `watch`, `stream`, `compete`. |
| `system/conf.properties` | Main key-value bot configuration (see table below). |
| `system/afkusers.txt` & `system/afkreasons.txt` | Persisted AFK user IDs and reasons. |
| `queued_music/` | Temporary storage for uploaded audio attachments (deleted after playback). |
| `logs/system/` | Shutdown log dumps (`syslog-<startupCounter>.log`). |

### 4. `system/conf.properties` reference

| Key | Default | Description |
| :--- | :--- | :--- |
| `msgReactsForPaint` | `false` | Enable auto-reactions on Paint's messages. |
| `paintEmoji` | `🔏` | Emoji used to react to Paint's messages (Unicode or `<:name:id>` / `<a:name:id>`). |
| `msgReactsKizzy` | `false` | Enable auto-reactions on Kizzy's messages. |
| `kizzyEmojis` | `😳 ☕ <:emogres:1532800065469550872>` | Space- or comma-separated emojis used to react to Kizzy's messages. |
| `startupCounter` | `0` | Incrementing counter used to name shutdown log files. |
| `welcomeChannel` | `0` | Channel ID for member join messages (in `kizzyServerId`). |
| `byeChannel` | `0` | Channel ID for member leave messages (in `kizzyServerId`). |
| `kizzyServerId` | `0` | Primary guild ID for welcome/leave messages and the AI channel. |
| `aiChannelId` | `0` | Channel ID where non-bot messages receive Groq AI replies. |
| `kizzyUserId` | `0` | Discord user ID for Kizzy (`/info`, auto-reactions, and emoji commands). |
| `paintUserId` | `0` | Discord user ID for Paint (`/info`, `/paint`, auto-reactions, and Paint commands). |

## Building & Running

### Run directly with Gradle

**Linux / macOS:**
```sh
./gradlew runBot
```

**Windows (PowerShell / CMD):**
```powershell
.\gradlew.bat runBot
```

### Build a standalone fat JAR (Shadow JAR)

```sh
./gradlew shadowJar
```

(On Windows, use `.\gradlew.bat shadowJar`.)

This outputs `build/libs/Voxolatile.jar`. Run it with:

```sh
java -jar build/libs/Voxolatile.jar
```

> **Note:** Voxolatile forces IPv4 (`java.net.preferIPv4Stack=true`) and waits ~7 seconds (`Thread.sleep(6969)`) before starting initialization.

## Slash Commands

> **Note:** All slash commands are registered to work as both **server (guild)** and **user-install** commands, across guild, bot DM, and private channel contexts. This may cause errors or unexpected behavior with commands that expect a server context (such as voice/music commands).

### General & Utilities

| Command | Description |
| :--- | :--- |
| `/info` | Shows bot version, uptime, startup time, host OS time, Java version, and author/host credits. |
| `/test` | Simple ping/health check. |
| `/afk <reason>` | Toggles your AFK status with the given reason. |
| `/ai <prompt>` | Sends a prompt to Groq AI and replies with the response. |
| `/random` | Generates random primitive values (`byte`, `short`, `int`, `long`, `float`, `double`, `boolean`). |
| `/paint` | Mentions the configured `paintUserId` with a short message. |
| `/reverse-text <text>` | Reverses the provided text. |
| `/randomise-text <text>` | Randomly shuffles the characters in the provided text. |
| `/changetextcase <text> <reverse>` | Alternates letter casing (lower/upper, or upper/lower when `reverse` is `true`). |

### Music & Voice

| Command | Description |
| :--- | :--- |
| `/join-vc` | Joins the voice channel you are currently in. |
| `/leave-vc` | Leaves the current voice channel. |
| `/play-file <file>` | Uploads and plays/queues an attached audio or video file. |
| `/pause` | Pauses the current track. |
| `/resume` | Resumes the current track. |
| `/skip` | Skips the current track. |
| `/stop` | Stops playback and clears the queue. |
| `/volume [level]` | Shows the current volume or sets it between `0` and `750`. |

### Admin & Personalization

| Command | Access | Description |
| :--- | :--- | :--- |
| `/status set <text> [type] [presence]` | Allowlist | Sets a custom activity/presence and pauses auto status. |
| `/status reset` | Allowlist | Clears the custom status and resumes auto status. |
| `/getallprops` | Allowlist | Displays all properties from `Properties2`. |
| `/setprop <prop> <data>` | Allowlist | Updates a property in `Properties2`. |
| `/reloadlists` | Allowlist | Reloads all files in `dynamic/` and AFK data from disk. |
| `/shutdown` | Allowlist | Logs out and stops the bot. |
| `/togglepaintreactions` | Paint | Toggles auto-reactions on Paint's messages. |
| `/setpaintreactionemoji <emoji>` | Paint | Sets the emoji used to react to Paint's messages. |
| `/setpaintuserid <uid>` | Paint / Kizzy | Updates the `paintUserId` property. |
| `/setkizzyreactionemojis <emojis>` | Kizzy | Sets the space- or comma-separated emojis used to react to Kizzy's messages. |

## Known Issues & Caveats

- **Shutdown deadlock after auto-creating properties** — When `Properties2` adds missing keys to `system/conf.properties` during class initialization and calls `System.exit(0)`, the JVM shutdown hook calls back into `Properties2`, which can deadlock and require force-killing the process before restarting.
- **`WatchDog` crash on `dynamic/` edits** — The file watcher on `dynamic/` only treats `ENTRY_CREATE` as a reload trigger; `ENTRY_MODIFY` or `ENTRY_DELETE` raises a `WatchDogError` and terminates the bot.
- **Strict `.env` line ordering** — `.env` entries are read by fixed line index rather than key name.
- **Read-only filesystem limitations** — When running on a read-only filesystem, `/play-file`, AFK persistence, and saving properties/logs are disabled.

### Dependency Vulnerabilities

**These vulnerabilities are patched in this build and are not present in the resolved classpath or packaged `Voxolatile.jar`.**

However, automated scanners (or an IDE before a Gradle reload) may still display warnings on `discord4j-core:3.3.4`, `lavaplayer:2.2.7`, or `com.github.BinaryWriter:discord-webhooks:1.0`. This happens because those libraries still declare older transitive versions in their own published POM metadata, and some scanners inspect upstream POMs rather than Gradle's final resolved dependency graph.

`build.gradle.kts` overrides every affected transitive dependency at resolution time using `io.projectreactor:reactor-bom:2025.0.10` and Gradle `constraints`:

- **Discord4J `3.3.4`** (`reactor-bom:2025.0.8` → `io.netty:*:4.2.19.Final`): Overridden to **Reactor BOM `2025.0.10`** (`reactor-netty:1.3.10`, `reactor-core:3.8.10`, and **`io.netty:*:4.2.22.Final`**), patching Netty CVEs from `4.2.20.Final`–`4.2.22.Final` (including `CVE-2026-147409`, `CVE-2026-147413`, `CVE-2026-147415`–`147420`, `CVE-2026-147422`–`147424`, and `CVE-2026-147429`).
- **Lavaplayer `2.2.7`**: Overridden from `org.jsoup:jsoup:1.16.1` → **`1.24.1`** (`CVE-2026-75140`, `CVE-2026-71497`), `org.json:json:20240303` → **`20261213`** (`CVE-2026-59171`), and `org.mozilla:rhino` / `rhino-engine:1.7.14` → **`1.7.15.1`** (`CVE-2025-66453`).
- **`discord-webhooks:1.0`**: Overridden from `okhttp:4.9.3` / `okio:2.8.0` → **`okhttp:4.12.1`** and **`okio:3.19.0`** (`CVE-2023-3635`).

If you copy these dependencies into another project without the `reactor-bom` and `constraints` block from `build.gradle.kts`, you would re-introduce the unpatched transitive versions.

## Project Structure

```text
src/
├── main/java/de/kizzyjune/
│   ├── Main.java              # Entry point, client setup, command & listener registration
│   ├── PropClass.java         # Base helper class for reading/writing Properties2 keys
│   ├── Commands/              # Slash command implementations (incl. Commands/Music/)
│   ├── EventListeners/        # Message, member join/leave, AI channel, AFK, and reaction listeners
│   ├── System/                # Config, WatchDog, Groq client, music manager, logging, schedulers
│   └── Throwables/            # Custom errors and exceptions
├── main/java/gb/paintdev/     # Subscription joke stubs used during startup checks
└── main/kotlin/gb/paintdev/   # Kotlin helpers (status gag, random bool, error webhook)
```

## Contributing

Contributions are welcome—see [CONTRIBUTE.MD](CONTRIBUTE.MD) before opening a PR (in short: **do not add unnecessary null checks**).

## License

Licensed under the **Mozilla Public License 2.0**. See [LICENCE](LICENCE) for the full text.
