# SP Quick Add

An unofficial Android companion for [Super Productivity](https://github.com/super-productivity/super-productivity):
a Quick Settings tile that adds a task to your Inbox from anywhere, optionally by voice.

Pull down Quick Settings, tap **Add task**, say or type the task, tap **Add**.
Super Productivity opens with the task created.

Not affiliated with or endorsed by the Super Productivity project; the name is
used with its maintainer's okay.

## Install

1. Install [Super Productivity](https://github.com/super-productivity/super-productivity)
   on the phone (Play Store or F-Droid build).
2. Download `sp-quick-add-<version>.apk` from this repository's
   [Releases](../../releases) page and open it. Android asks once to allow
   installs from your browser or file manager.
3. Open **SP Quick Add** and tap **Add tile to Quick Settings**.

Updates install the same way, over the top, and keep your settings.

## Other ways in

- **Long-press the app icon** for **Speak a task**, **Type a task** and
  **Settings**. Drag any of them onto the home screen for a one-tap icon.
- **Widget:** add the 1×1 **SP Quick Add** widget from your home screen's
  widget list. One tap opens the box already listening.

Speak a task and the widget always start with voice, and Type a task never
does, whatever the "Start with voice" setting says. The setting still
decides whether a spoken task waits for **Add**.

## How it works

The app builds Super Productivity's documented `create-task` link
(see "URL Scheme Actions" in the project's
[API wiki page](https://github.com/super-productivity/super-productivity/blob/master/docs/wiki/3.01-API.md))
and hands it straight to the Super Productivity app on the same phone. Nothing
else is involved.

- **Voice** uses the phone's own speech recognizer, so the app needs no
  microphone permission. What it hears appears in the box for you to correct
  before adding. Phones without a recognizer just get the text box.
- **Hands-off voice:** an optional setting, off by default, adds the task the
  moment you stop speaking, with no chance to correct it first.
- **Where tasks go:** the Inbox by default, or any project by its ID, chosen
  in Settings.
- **Long dictations** are kept: the title is shortened to Super Productivity's
  limit and the full text goes into the task's notes.

## Privacy

No permissions at all, including no internet access. The only data that
leaves the app is the task you add, sent to Super Productivity on your phone.

## Requirements

- Android 14 or newer
- Super Productivity installed (Play Store or F-Droid build)

## Building

Open the folder in Android Studio and run the `app` configuration on a
connected phone. Command line: `gradlew assembleDebug`, then install
`app/build/outputs/apk/debug/app-debug.apk`.

Unit tests for the link builder: `gradlew test`.

## License

MIT, see [LICENSE](LICENSE). The icon is this app's own artwork; it uses
Super Productivity's blue so the two sit together on a home screen.
