# Jz Platform Colours

A plugin for [Casterlabs Caffeinated](https://casterlabs.co) that adds a **Theme** option to the built-in **Chat** widget.
The theme puts every message in a dark card with the viewer's picture and the colour of the platform it came from:
purple for Twitch, green for Kick, red for YouTube, pink for TikTok, and more. The area around the cards stays transparent.

<img src="images/chat.png" width="600" alt="Chat widget preview with one green card from Kick and two purple cards from Twitch">

In the picture, the green message came from Kick and the purple ones from Twitch. Each card has:

- on the left, the viewer's picture with the platform's icon over it. Without a picture, the first letter of the name is shown;
- the badges and the name on the first line, and the message with its emotes below;
- the time on the right;
- a second glow on the right side for subscribers and for events, such as follows, gifts, subscriptions and raids.

## Install

1. Close Caffeinated.
2. Copy [`target/jz-platform-colours-1.0.0.jar`](target/jz-platform-colours-1.0.0.jar) to `%APPDATA%\casterlabs-caffeinated\plugins`.
3. Open Caffeinated, go to **Widgets & Alerts** and edit your Chat widget, or create one.
4. In the **Message Style** tab, set **Theme**, the first option, to **Jz Platform Colours**:

   <img src="images/theme-setting.png" width="560" alt="Message Style tab of the Chat widget with Theme set to Jz Platform Colours">

5. If the chat was already open in OBS, refresh the browser source.

For the full look, also turn on **Show User Platform Icon** and set **Display Name Color** to **Match Platform's Theme**, in the same tab.
All the other settings of the widget keep working. To remove the theme, pick **Default** or delete the jar.

## Compatibility

Made for Caffeinated 1.2 (build `f7cac60`). The plugin SDK has no way to extend a built-in widget, so this plugin
uses internals of the app and an update may break it. If the theme looks wrong after an update, pick **Default**.

## Build

Needs JDK 11 or newer, Maven, and Caffeinated installed (it compiles against the installed app and bundles none of it):

    mvn package

The jar is created in `target/`. The look is all in `src/main/resources/jz/theme.html`.
