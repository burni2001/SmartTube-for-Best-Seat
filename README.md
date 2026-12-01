<p align="center">
<img src="images/fork/banner_dark.png" width="480" alt="SmartTube for Best Seat">
</p>

# SmartTube for Best Seat

An unofficial, personal fork of [SmartTube](https://github.com/yuliskov/SmartTube) by yuliskov, maintained by Börni ([burni2001](https://github.com/burni2001)). It is not the official app. Please report problems of the original app upstream. Licensed under the same MIT license as upstream.

![Sidebar and content area](images/fork/sidebar.png)

## Why this fork

SmartTube is a great player, but its interface is built for maximum options, not for the couch. This fork keeps the app and its features and changes how it looks and feels: **better usability and a more modern, calmer interface** on the TV. Everything below is a change to existing behaviour; the playback, the sources and the settings of SmartTube stay as they are.

## What is different

### Sidebar

- **Compact and steady.** Text and icons are 25% smaller than upstream, the panel keeps its width. The search and the avatar are always visible, the list stays still and only scrolls when the focus reaches the edge. The first entry sits on the same line as the first headline of the content area, at any UI scale.
- **Separators.** Group entries with thin lines. Long press an entry and choose *Add separator* (or *Remove separator*).
- **Edit mode.** Long press an entry and choose *Edit sidebar ...*. Move through the entries (separators included), press OK to pick one up, move it with up/down, press OK to drop it. Back leaves the mode. While editing, no content is loaded and a hint is shown at the bottom.

| Edit mode: the focused entry | Picked up, ready to move |
|---|---|
| ![Edit mode](images/fork/sidebar-edit.png) | ![Picked up entry](images/fork/sidebar-edit-pick.png) |

### Content area

- **Focus without zoom.** The focused video gets a white frame with rounded corners around its thumbnail instead of zooming and highlighting the text below. This is calmer and shows what is selected at a glance.
- **Tighter rows.** The gap between the sections (*Recommended*, *Recently uploaded*, ...) is smaller, so more fits on the screen.

![Focus frame](images/fork/content-focus.png)

### Settings

- **Smaller and calmer.** Settings dialogs, lists and the player dialogs are 25% smaller than upstream. The content area keeps its scale.
- **List or big icons.** *User interface > Show settings interface as list* switches the main settings between a list and the big icon tiles. The list zooms the focused entry to the right and keeps its left edge, like the sidebar. The big icon tiles use the full width of the screen.

![Settings as list](images/fork/settings-list.png)

### Accounts

- **No "none" account.** The account switcher cycles only between real accounts, *Account* and *Backup* settings do not offer "none" as a fake user.
- **Account picker.** With *Select account on boot* enabled, the app starts with a full screen picker. The focused user gets a white ring around the avatar, *Guest* sits below. The choice is remembered until the app process ends, so reopening the app does not ask again.
- **User name next to the avatar.** The name is shown as plain bold text to the right of the avatar.

### Tile and app

- **Best Seat tile.** The launcher tile follows the proportions of the YouTube tile and comes in a light and a dark variant. The editable SVG sources are in [`images/fork`](images/fork).

| Light | Dark |
|---|---|
| ![Light tile](images/fork/banner_light.png) | ![Dark tile](images/fork/banner_dark.png) |

- **Installs next to the original.** Package `org.smarttube.fork`, app name *SmartTube for Best Seat*, build flavor `stfork`. The app checks this repository's releases for updates.

## Installation

Download the APK for your device (`arm64-v8a`, `armeabi-v7a` or `x86`) from the [releases](https://github.com/burni2001/SmartTube-for-Best-Seat/releases/latest) and install it on your Android TV, for example with `adb install`. The original SmartTube stays installed.

## Compatibility

SmartTube requires Android 4.3 or above. It does not work on non-Android devices (incl. LG or Samsung TVs). On unsupported TVs, you can use a TV stick or TV box. Though this app technically runs on smartphones and tablets, it is not optimized for such and offers no official support!

> [!IMPORTANT]
> Starting in October 2025 new Amazon FireTV devices no longer run Android under the hood. SmartTube will **not** be compatible with the Fire Stick 4k Select and newer devices which run Amazon's own VegaOS.

It has been successfully tested on TVs, TV boxes and TV sticks that are based on Android, including:

- Android TVs & Google TVs (e.g. Philips, Sony)
- Chromecast with Google TV & TVs with _Chromecast built-in_
- Amazon FireTV stick (all generations)
- NVIDIA Shield
- TV boxes running Android (many cheap chinese no-name boxes)
- Xiaomi Mi Box

This fork is developed and tested on a Philips Google TV.

## About SmartTube

SmartTube is a free and open-source media client for Android TVs and TV boxes. For the full feature list, the FAQ, codec notes and the changelog see the [original project](https://github.com/yuliskov/SmartTube#readme).

## Developers

- **SmartTube** is developed by [@yuliskov](https://github.com/yuliskov). It is an open source hobby project; there is no larger team or company behind it. Translations and help come from the community.
- **Major contributors** to the project:
  - [@pixkk](https://github.com/pixkk): SABR streaming, TV PoToken/Challenge generation
  - [@Jupiops](https://github.com/Jupiops): SABR CDN support
- **This fork** is maintained by Börni ([@burni2001](https://github.com/burni2001)).

## Support

- **Problems with this fork** (look, sidebar, account picker, settings, tile): please open an [issue in this repository](https://github.com/burni2001/SmartTube-for-Best-Seat/issues).
- **Problems with the original app** (playback, sources, features): please report them upstream, and check the [FAQ](https://github.com/yuliskov/SmartTube#faq) first.
  - **Telegram group (international)**: [@SmartTubeEN](http://t.me/SmartTubeEN)
  - **Discord group (international)**: [SmartTube Official](https://discord.gg/Wt8HDDej5z)
  - **Telegram group (RU/UA)**: [@SmartTubeUA](http://t.me/SmartTubeUA)
  - [Issue tracker of the original](https://github.com/yuliskov/SmartTube/issues)

The international group is in **English only**, but don't worry if your English is not perfect.
