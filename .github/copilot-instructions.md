<!-- Guidance for AI coding assistants working on this Android Wi‑Fi P2P chat app -->
# Copilot instructions — wifi_chat24

Summary
- Small Android app implementing a local Wi‑Fi P2P (Wi‑Fi Direct) chat.
- Key behavior: peer discovery -> automatic connection -> one peer becomes group owner (server) while the other is client. Simple text chat over TCP sockets on port 8888.

Quick architecture notes
- UI: `LoginActivity.java` (username saved to `SharedPreferences`) and `MainActivity.java` (chat UI in `activity_main.xml`).
- P2P logic: `WiFiDirectBroadcastReceiver.java` listens for peer/connection events and triggers `manager.connect(...)` or notifies `MainActivity` of connection info.
- Networking: `MainActivity` opens a `ServerSocket` when group owner (`startServer`) or a `Socket` when client (`startClient`) and uses `BufferedReader`/`PrintWriter` for line-based messaging.
- Manifest: `AndroidManifest.xml` declares permissions required at runtime (INTERNET, WIFI_STATE, CHANGE_WIFI_STATE, ACCESS_FINE_LOCATION). Note: runtime permission checks are not implemented in code — add them when targeting Android 6.0+.

What to change and why (practical guidance)
- Preserve the simple one-file networking approach when making small fixes — `MainActivity.java` centralizes server/client lifecycle, stream setup (`setupStreams`) and message loop (`listenForMessages`). When refactoring, keep TCP handshake logic equivalent and maintain `PORT = 8888`.
- When working on connection flow, inspect `WiFiDirectBroadcastReceiver.java` and `MainActivity` together: connection-info handling in the receiver calls `activity.startServer()` or `activity.startClient(...)`.
- UI changes should update `activity_main.xml` / `activity_login.xml` and corresponding `findViewById` calls in activities.

Project-specific conventions and gotchas
- Threading: networking is done on background threads but `StrictMode.setThreadPolicy(...)` is relaxed in `MainActivity.onCreate` to permit network ops on the main thread — avoid adding heavy work to UI thread; prefer `Thread`/`Executor`/`AsyncTask`/`Coroutines` as appropriate.
- No runtime permission handling: the app requests `ACCESS_FINE_LOCATION` in the manifest but doesn't ask at runtime. Any PR adding permissions must also add runtime permission checks for Android 6.0+.
- Arabic UI strings: some hints/messages are Arabic (e.g., login toast and EditText hints). Keep localized strings or externalize to `strings.xml` if internationalizing.
- Error handling/logging: current code prints stack traces. Prefer returning clear UI state via `statusText` or using `Log.e(...)` when adding features.

Files to reference for common tasks
- Start/stop P2P discovery: `MainActivity.java` (calls `manager.discoverPeers(...)`).
- Connect to a peer: `WiFiDirectBroadcastReceiver.java` (iterates `peers.getDeviceList()` and calls `manager.connect(...)`).
- Start server/client and IO: `MainActivity.startServer()`, `startClient(String hostIP)`, `setupStreams()`, `listenForMessages()`.
- Layouts: `activity_main.xml`, `activity_login.xml` — UI IDs used by activities: `statusText`, `chatView`, `messageInput`, `sendBtn`, `usernameInput`, `loginBtn`.

Testing and manual verification
- Emulators usually do not support Wi‑Fi P2P; test on real devices (two devices) to verify discovery and connection.
- Quick manual smoke test: install APK on two devices, set usernames, wait for discovery, verify group owner becomes server and messages flow.

Small, safe refactor suggestions an AI may implement
- Add runtime permission checks around `ACCESS_FINE_LOCATION` before starting peer discovery.
- Move hard-coded strings into `res/values/strings.xml`.
- Replace `StrictMode.setThreadPolicy(...)` with proper background threading for any new blocking work.

When opening a PR
- Include device test notes (what devices/emulator used, steps to reproduce). If you added runtime permission flows, include which Android API levels were used.

Examples (copyable intent)
- To find where to change connection logic: open `WiFiDirectBroadcastReceiver.java` and `MainActivity.java` in the same review.
- To change the chat send behavior: modify `MainActivity`'s `sendBtn.setOnClickListener(...)` and preserve `output.println(...)` semantics.

If you are unsure
- Prefer conservative, minimal changes that keep existing runtime behavior on real devices. Call out missing tests and recommend manual device verification in PR description.

End of instructions