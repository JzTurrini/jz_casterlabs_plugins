# Jz Viewers

A dock for [Casterlabs Caffeinated](https://casterlabs.co) with the number of people watching: the total, and each platform with its logo.

<img src="images/viewers.png" alt="Jz Viewers dock showing 19 viewers in total, 19 on Twitch, and a dash for Kick, YouTube and TikTok">

The number next to the eye is the total. Below it, each platform has its own count. In the picture only Twitch has a count, with
19 viewers; Kick, YouTube and TikTok are faded and show `–` because they have no count.

## Install

1. Close Caffeinated.
2. Copy [`target/jz-viewers-1.0.0.jar`](target/jz-viewers-1.0.0.jar) to `%APPDATA%\casterlabs-caffeinated\plugins`.
3. Open Caffeinated, go to **Docks** and click **Jz Viewers** to copy its link. The dock is created by itself and has no settings.
4. In OBS, open **Docks > Custom Browser Docks**, give the dock a name and paste the link.
5. Place the dock wherever you like in the OBS window. Only you see it; it is not part of the stream.

## How it counts

- Shows every platform you are signed in to in Caffeinated, with the count Caffeinated receives from it.
- Caffeinated does not announce a viewer count for Kick, so the dock asks kick.com for it every 30 seconds, by channel name and without signing in.
- A platform that is offline, or has not sent a count yet, shows `–` and is left out of the total.
- Someone watching on two platforms counts twice.

## Build

Needs JDK 11+, Maven and Caffeinated installed: `mvn clean package`.
