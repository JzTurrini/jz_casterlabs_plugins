# Jz Casterlabs Plugins

![Casterlabs Caffeinated](https://img.shields.io/badge/Casterlabs-Caffeinated-ea4c4c)
![Windows](https://img.shields.io/badge/Windows-0078d4)
![Java 11+](https://img.shields.io/badge/Java-11%2B-e76f00)
![Maven](https://img.shields.io/badge/build-Maven-c71a36)
[![License: MIT](https://img.shields.io/badge/license-MIT-green)](LICENSE)

Plugins for [Casterlabs Caffeinated](https://casterlabs.co), for people who stream on Twitch, Kick, YouTube and TikTok.
Each plugin works on its own: install only the ones you want.

| Plugin | What it adds | Ready to use |
| --- | --- | --- |
| [Jz Dashboard](jz-dashboard) | Three docks for the Dashboard: chat, activity feed and viewers list, in blocks of the colour of each platform | [jz-dashboard-1.0.0.jar](https://github.com/JzTurrini/jz_casterlabs_plugins/raw/main/jz-dashboard/target/jz-dashboard-1.0.0.jar) |
| [Jz Gifts](jz-gifts) | Three widgets: a podium with the top 3 gifters, a gift alert and a YouTube Super Chat highlight | [jz-gifts-1.0.0.jar](https://github.com/JzTurrini/jz_casterlabs_plugins/raw/main/jz-gifts/target/jz-gifts-1.0.0.jar) |
| [Jz Platform Colours](jz-platform-colours) | A theme for the built-in Chat widget, with each message in the colour of its platform | [jz-platform-colours-1.0.0.jar](https://github.com/JzTurrini/jz_casterlabs_plugins/raw/main/jz-platform-colours/target/jz-platform-colours-1.0.0.jar) |
| [Jz Viewers](jz-viewers) | A dock with the number of people watching: the total and each platform | [jz-viewers-1.0.0.jar](https://github.com/JzTurrini/jz_casterlabs_plugins/raw/main/jz-viewers/target/jz-viewers-1.0.0.jar) |

## Install (no build needed)

The compiled jar of each plugin is in its `target` folder, so you do not need Java or Maven.

1. Download the jar from the table above. If you downloaded the whole repository, use `<plugin>/target/<plugin>-1.0.0.jar`.
2. Close Casterlabs Caffeinated.
3. Copy the jar to `%APPDATA%\casterlabs-caffeinated\plugins` ([Casterlabs docs](https://docs.casterlabs.co/caffeinated/sdk/getting-started)).
4. Open Caffeinated and follow the plugin's own page to set it up: [Jz Dashboard](jz-dashboard#install), [Jz Gifts](jz-gifts#install), [Jz Platform Colours](jz-platform-colours#install) or [Jz Viewers](jz-viewers#install).

To uninstall, close Caffeinated and delete the jar from that folder.

## Good to know

- **Jz Platform Colours** uses internals of the app and was made for Caffeinated 1.2 (build `f7cac60`). An update of the app may break it; see [Compatibility](jz-platform-colours#compatibility).
- **Jz Dashboard** uses the app's own dock pages and was made for the same build; see [Compatibility](jz-dashboard#compatibility).
- **Jz Viewers** asks kick.com for the Kick viewer count, through an address that Kick does not document. If Kick closes it, the Kick count stops working.

## Build from source

Needs Windows, JDK 11 or newer, Maven, and Caffeinated installed: the plugins compile against the installed app, in
`%APPDATA%\casterlabs-caffeinated\app\Caffeinated.jar`, and bundle none of it.

    cd jz-gifts
    mvn clean package

`clean` deletes that plugin's `target` folder and the build creates it again with the new jar.

## Folders

    jz-dashboard/
    jz-gifts/
    jz-platform-colours/
    jz-viewers/
        README.md     pictures, settings and details of the plugin
        images/       pictures of the README
        pom.xml       Maven build
        src/          source code
        target/       compiled jar, ready to install

## Tags

`casterlabs` `caffeinated` `casterlabs-caffeinated` `caffeinated-plugin` `streaming` `livestream` `obs` `obs-studio`
`twitch` `kick` `youtube` `tiktok` `stream-widgets` `stream-alerts` `chat-overlay` `super-chat` `viewer-count` `java`

## License

[MIT](LICENSE)
