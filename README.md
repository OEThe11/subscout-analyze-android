# Subscout Analyze (Android)

Tap Analyze, and Claude reviews a list of subscriptions and answers KEEP, CUT or ASK for each one, with a reason.

This is a small public demo of one feature from Subscout, my subscription app. It uses stub data and no bank connection.

![Demo](docs/demo.gif)

## How it fits together

```
Android app  ->  Cloudflare Worker  ->  Claude (claude-haiku-5-5)
 prompt only      adds the key            streams the reply back
```

| Repo | What it does |
|---|---|
| subscout-analyze-android | Builds the prompt, reads the stream, parses the verdicts |
| [subscout-proxy](https://github.com/OEThe11/subscout-proxy) | Holds the API key and limits requests |
| [subscout-ai](https://github.com/OEThe11/subscout-ai) | Scores the feature against 48 labeled decisions |

## Does it work?

I labeled 48 decisions myself and scored the same prompt and model the app uses.

| | Tuned set | Held-out set |
|---|---|---|
| Agreed with my label | 17 of 26 (65.4%) | 11 of 22 (50.0%) |
| Replies parsed | 14 of 14 | 11 of 11 |

It misses cuts more than it makes bad ones: 9 of its 10 CUT answers matched mine, and it found half of the subscriptions I would cut. Its weakest answer is ASK, and part of that is a conflict between my prompt and my own labels. The [evaluation](https://github.com/OEThe11/subscout-ai) has the full breakdown and the limits.

## Design decisions

- **The key never ships in the app.** Anything compiled into an APK can be pulled back out. The app sends a prompt and the Worker adds the key. I unpacked the debug APK and searched for the key to confirm it was gone.
- **Streaming is read by event type, never by position.** Haiku can send a thinking block before the answer, so the app keeps only `text_delta` events.
- **Verdicts appear once the reply is complete.** The app reads the stream as it arrives, but a verdict can't be trusted until the JSON parses, so the cards fill in at the end.
- **A cut-off reply is a failure.** The app checks `stop_reason` and shows an error for anything except `end_turn`, even if part of the answer looks usable.
- **The parser cuts from the first `{` to the last `}`.** Haiku 5.5 rejects a pre-filled reply, so the app can't force the first character to be JSON.
- **Money is stored as whole cents.** Floating point drifts.
- **No usage claims.** The app only knows what a bank statement shows, and the prompt says so.

## Run it

Open the project in Android Studio and run it on an emulator or device. No API key needed.

Parser tests: `./gradlew testDebugUnitTest`

## Built with

Kotlin, Jetpack Compose, coroutines, StateFlow, `HttpURLConnection` and `org.json`. Claude Code scaffolded the screens and ViewModel. I worked through the streaming client, prompt port and parser with Claude as a coach and reviewer.
