# LUNA

LUNA is a voice and screen assistant for Android. You talk to it (or type), it
thinks with Gemini, and it can open apps, search, read the screen, and tap,
type, or scroll for you.

This is a from-scratch project. It takes the idea of AirPilot-style phone
agents, but none of its code.

## What works in this first version

- Chat screen with text input and voice input (Android's built-in speech recognizer)
- Gemini brain (REST, your own free API key, stored on the device)
- Actions: `open_app`, `web_search`, `open_url`, `tap_text`, `type_text`,
  `scroll`, `back`, `home`, `recents`
- Screen reading and control through an Accessibility Service
- Sensitive actions (send, delete, pay, buy) are NOT executed; LUNA asks first

## Not built yet (next phases)

1. Confirmation buttons for risky actions (right now this only comes from the prompt)
2. Wake word and continuous listening
3. Text-to-speech replies
4. Memory of preferences across sessions
5. Encrypted API key storage
6. Screenshot-based vision (currently it uses the accessibility text only)

## Setup

1. Install **Android Studio** (Koala or newer).
2. Open the `luna/` folder. Let Gradle sync. Android Studio creates the Gradle
   wrapper automatically the first time.
3. Run the app on a phone (Android 8.0+) or emulator.
4. In the app, tap **Key** and paste a Gemini API key from
   <https://aistudio.google.com/apikey>.
5. Tap **Access** and turn on **LUNA** under Accessibility. This lets LUNA read and
   control the screen. Without it, app opening and web search still work.
6. Talk or type, for example: "open YouTube", "search best biryani in Chennai",
   "scroll down".

## Notes

- The model name is in `GeminiClient.MODEL`. Change it if Google retires it.
- The code was written without a local Android build. The first build may need
  small fixes. Send me the error and I will fix it.
- Some phones (Xiaomi, Samsung) need extra permission steps to keep accessibility
  services running. Check the phone's battery settings if LUNA stops working in
  the background.
