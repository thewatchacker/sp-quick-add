# SP Quick Add

> **This page describes the 0.3.0 preview.** For the regular app, see the
> [main page](https://github.com/thewatchacker/sp-quick-add).
>
> The preview installs as a separate app, **SP Quick Add Debug** (orange icon),
> next to the regular one, and doesn't share its settings. To get it, open
> [Releases](https://github.com/thewatchacker/sp-quick-add/releases), find the
> newest one marked **Pre-release**, and download its `.apk` file instead of the
> one in step 2 below. Where this page says SP Quick Add, look for SP Quick
> Add Debug.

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
   [Releases](https://github.com/thewatchacker/sp-quick-add/releases) page and
   open it. Android asks once to allow installs from your browser or file
   manager.
3. Open **SP Quick Add** and tap **Add tile to Quick Settings**.

Updates install the same way, over the top, and keep your settings.

## Other ways in

- **Long-press the app icon** for **Speak a task**, **Type a task** and
  **Settings**. Drag any of them onto the home screen for a one-tap icon.
- **Widget:** add the 1×1 **SP Quick Add** widget from your home screen's
  widget list. Placing it asks where it sends tasks and how it starts; a
  widget set to a project shows the project's name. Add several for several
  projects. Long-press a widget to change it, where your home screen offers
  that.
- **Pin a project:** in Settings, tap **Pin** next to a project and choose
  how the icon starts. The icon is labelled with the project's name and
  opens the box with that project already chosen.

The picture on a pinned icon or widget says what it does: a microphone always
listens, a pencil always opens the keyboard, and a plus follows **Start with
voice**. The small logo in the corner is SP Quick Add's; most launchers add
it to shortcuts themselves.

Give a project a color when you add or edit it, and all its pinned icons and
widgets use it, so you can tell projects apart at a glance. The default is
the app's blue.

Every way in answers two questions: which project, and whether to start
listening. Out of the box, everything uses your settings: your default
project (the Inbox to start with) and **Start with voice**. When you pin a
project or place a widget, you can fix either answer for that one icon.
**Speak a task** and **Type a task** in the long-press menu are ready-made:
always voice, always typing. Whichever way you came in, saying "project"
and a project's name sends the task there, if that setting is on, and
**Add spoken tasks without confirming** decides whether a spoken task waits
for **Add**. Widgets placed before 0.3.0 keep always listening.

## Sending tasks to a project

Tasks go to the default project, the Inbox to start with; tap another in
Settings to make it the default. To use others, tap **Add a project** in
Settings and give each a name (yours, used only in this app) and its ID. Once there is more than one, the add box shows
a dropdown to change the project for that task, and **Pin** puts an icon for
that project on the home screen. Super Productivity doesn't let
other apps read its project list on Android, which is why each project is
added by hand.

Super Productivity doesn't show IDs anywhere in its interface either, so here
is where to find one:

- **In a browser:** open
  [app.super-productivity.com](https://app.super-productivity.com). It keeps
  its own data, so if your projects aren't there, set up sync in it first.
  Open the project under **Projects** in the sidebar. The address bar then
  ends in `#/project/<ID>/tasks`. Paste the **whole address** into the ID
  field; the app takes the ID out of it.
- **From the Local REST API**, if you already use it on the desktop app:
  `GET /projects` lists each project's `id` with its `title`. It needs the
  API's access token, so it won't open in a plain browser tab.

Things that trip people up:

- **Use a browser, not the installed website.** Your browser may have offered
  to install app.super-productivity.com as an app. If you did, the link in
  **Add a project** opens that copy, which has no address bar to copy from.
  Type app.super-productivity.com into your browser instead, uninstall the
  copy, or use a computer. The Super Productivity Android app has no address
  bar either.
- **It must be a project, not a tag.** If the address reads `#/tag/…`, you
  opened a tag. Super Productivity can't put a task "in" a tag this way, so
  the app refuses a tag's address and says so.
- **Copy and paste the ID rather than retyping it.** IDs are case-sensitive,
  and a lowercase `l` and a capital `I` look the same in many fonts.
- The ID is the same on every device you sync, so one found on a computer
  works on the phone.
- If the project is later deleted in Super Productivity, tasks sent to it stop
  arriving and Super Productivity shows an error. Edit or remove it here.
  Removing a project here greys out its pinned icons.

### Choosing the project by voice

Turn on **Send to a project by voice** in Settings. Then start what you say
with the word "project" and a project's name: "project shopping, milk" adds
"Milk" to Shopping. Capitals, accents and the recognizer's punctuation don't
matter, and when names overlap ("Home" and "Home repair") the longer one
wins. Anything that doesn't start that way goes to the chosen project
exactly as you said it, so a task that merely begins with a project's name
is never moved. With **Add spoken tasks without confirming** on, the task is
sent straight away and a message names the project; otherwise the dropdown
switches and you tap **Add**. Only the first thing you say can choose the
project; speaking again adds to the title.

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
