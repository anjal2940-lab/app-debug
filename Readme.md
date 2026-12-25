# Redmi Note 12 — ROM Updates

Android app (package `com.tapas.redminote12`, branch `tapas`) with a clean,
single-screen Material 3 feed showing ROM update posts pulled live from the
Telegram channel [@RedmiNote12Updates](https://t.me/RedmiNote12Updates),
including any download links found in each post.

## How it works

- Posts are fetched through the **official Telegram Bot API** (`getUpdates`,
  filtered to `channel_post`), not scraping.
- This requires a bot (created via `@BotFather`) that has been added as an
  **administrator** of the channel — that's the only way Telegram delivers
  a channel's posts to a bot.
- The bot token is never committed. It's read from a local, gitignored
  `local.properties` file at build time and exposed to the app only via
  `BuildConfig.TELEGRAM_BOT_TOKEN`.

## Setup

1. Message `@BotFather` on Telegram → `/newbot` → copy the token it gives you.
2. Add that bot as an **admin** of `RedmiNote12Updates`.
3. Copy `local.properties.example` to `local.properties` and paste your
   token in:
   ```
   TELEGRAM_BOT_TOKEN=your_token_here
   ```
4. Open the project in Android Studio (Hedgehog+ / AGP 8.6) and run it —
   Studio will auto-generate the Gradle wrapper jar on first sync if it's
   not already present.

## Structure

```
app/src/main/java/com/tapas/redminote12/
├── MainActivity.kt           # entry point, opens download links via Intent
├── model/Post.kt             # UI-facing post + link model
├── network/
│   ├── TelegramApi.kt        # Retrofit interface over the Bot API
│   └── TelegramRepository.kt # polls + maps channel posts → Post
└── ui/
    ├── feed/                 # FeedViewModel + FeedScreen (the whole UI)
    └── theme/                # Compose Material 3 theme
```

## Notes

- `minSdk 26`, `targetSdk 34`, Kotlin + Jetpack Compose, Retrofit/OkHttp
  for networking.
- No tokens, keys, or secrets live in source control — see `.gitignore`.

