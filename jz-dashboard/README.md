# Jz Dashboard

Three docks for the Dashboard of [Casterlabs Caffeinated](https://casterlabs.co), with everything in blocks of the colour of its
platform: purple for Twitch, green for Kick, red for YouTube, pink for TikTok, and more.

- **[Jz Chat](#jz-chat)**: the chat, with the box to send messages.
- **[Jz Activity Feed](#jz-activity-feed)**: follows, subscriptions, raids and donations.
- **[Jz Viewers List](#jz-viewers-list)**: who is watching, separated by platform.

The names in the pictures are made up.

## Install

1. Close Caffeinated.
2. Copy [`target/jz-dashboard-1.0.0.jar`](target/jz-dashboard-1.0.0.jar) to `%APPDATA%\casterlabs-caffeinated\plugins`.
3. Open Caffeinated and go to **Dashboard**. Move the mouse to the top right corner and click the padlock to unlock the layout.
4. In the list at the top of each area, change *Stream Chat* to **Jz Chat**, *Activity Feed* to **Jz Activity Feed** and *Viewers List* to **Jz Viewers List**.
5. Click the padlock again.

The app's own docks are not changed. To go back, pick them in the same lists. The new docks also work in OBS, with the links on the **Docks** page.

When Caffeinated opens, it shows the Dashboard before it loads the plugins, so these docks are empty for a moment. As soon as the
plugin is loaded, it reloads the Dashboard once to show them.

## Jz Chat

<img src="images/chat.png" width="430" alt="Jz Chat with a dark grey block for a Casterlabs message and purple, green, red and pink blocks for the messages of each platform">

- Each message has the viewer's picture with the platform's icon over it. Without a picture, the first letter of the name is shown.
- Casterlabs' own messages are dark grey.
- Subscribers and events (follows, raids, subscriptions, donations) also glow on the right side.
- Gifts and donations show the picture, when the platform sends one, and the value: the name and coins of a TikTok gift, the amount of a Super Chat or Super Sticker, Bits, Kicks. The activity feed does the same.
- It is the app's own chat page with new looks, so sending, replies, the right-click menu, text to speech and the history of a viewer (click the name) keep working.

The gear has the same options as the app's chat, but they are saved separately: set them once in the new dock.

- Channel points redemptions are shown only in the activity feed.

## Jz Activity Feed

<img src="images/activity-feed.png" width="430" alt="Jz Activity Feed with a Super Chat of R$ 20,00, a TikTok Rose x5 with its picture, a Super Sticker, 500 Bits, 100 Kicks and a channel points redemption">

## Jz Viewers List

<img src="images/viewers-list.png" width="430" alt="Jz Viewers List with one block for Twitch, Kick, YouTube and TikTok, each with its count and the names of the viewers">

- One block per platform, with its count and the names in alphabetical order.
- The counts follow the same rules as [Jz Viewers](../jz-viewers): the ones Caffeinated receives, except Kick's, asked to kick.com every 30 seconds.
  A platform that is offline, or has no count, shows `–` and is left out of the total.
- The names are the ones Caffeinated receives. When a platform sends none, the block says so.
- Double-click or right-click to copy the names, each with its platform.
- The top line, always in sight, shows the total and the count of each platform.
- Known chat bots (Nightbot, StreamElements, BotRix and the like) are left out of the names.
- Casterlabs checks YouTube only every 30 minutes, so its count can be behind.

## Compatibility

Made for Caffeinated 1.2 (build `f7cac60`). It uses the app's own dock pages, so an update of the app may break it. If something
looks wrong after an update, pick the app's docks again or delete the jar.

## Build

Needs JDK 11 or newer, Maven, and Caffeinated installed (it compiles against the installed app and bundles none of it):

    mvn clean package

The looks are in `src/main/resources/jz/dashboard`: `colours.html` (the colour of each platform), `cards.html` (chat and activity feed) and `viewers.html`.
