# Jz Gifts

Three widgets for [Casterlabs Caffeinated](https://casterlabs.co):

- **[Gift Podium](#gift-podium)**: the top 3 gifters of the current live and how much each one sent.
- **[Gift Alert](#gift-alert)**: the gift's image in the centre of the screen, with the viewer's name and your own text.
- **[Super Chat](#super-chat)**: highlights YouTube Super Chats and Super Stickers on screen, one at a time, with the viewer's picture, name, amount and message.

## Install

1. Close Caffeinated.
2. Copy [`target/jz-gifts-1.0.0.jar`](target/jz-gifts-1.0.0.jar) to `%APPDATA%\casterlabs-caffeinated\plugins`.
3. Open Caffeinated, go to **Widgets & Alerts** and click **Create a new widget**. *Gift Podium* is under Interaction, *Gift Alert* and *Super Chat* under Alerts.
4. Adjust the settings and press **Donation**, under the preview, to see an example.
5. Use **Copy Link** and add the link to OBS as a **Browser** source.

## Gift Podium

<img src="images/gift-podium.png" width="500" alt="Gift Podium preview with three made-up gifters, the winner in the middle with a crown, and the Donation test button below">

The winner is in the middle, with the crown, and second and third place are on the sides. Each step shows the viewer's
picture (or the first letter of the name), the name, the total and the currency, in the colour of the platform.

- A gift counts as its price times the quantity.
- Gifts count from the moment Caffeinated opens, even before the widget exists, and survive a restart of the app.
- Each platform's gifts are cleared when Caffeinated reports that a new live started there. If a platform does not report it, use **Reset Podium**, which clears the platforms selected in that podium.
- The podium is hidden until the first gift. Use the test button to see and position it.
- One TikTok coin, Bit and Kick rank as equals. Real money (such as Super Chats) is not counted.

| Tab | What you can change |
| --- | --- |
| Style | Title, font, size and text colour |
| Currency Names | What to call TikTok `coins`, Twitch `Bits` and Kick `Kicks` |
| Platform | Which platforms count. Starts with TikTok, Twitch and Kick |

## Gift Alert

<img src="images/gift-alert.png" width="600" alt="Gift Alert settings with the Platform tab open, the preview of a TikTok Rose alert and the Donation test button">

At the top are the settings tabs, here with **Platform** open. The preview shows an alert: the gift's picture, glowing in the
colour of the platform, and your text below it. A gift without a picture shows 🎁.

- The whole text is yours to write: `{name}` becomes the viewer's name, `{gift}` becomes the gift and its quantity (`Rose x5`, `500 Bits`) and `{amount}` its total value (`5 coins`). The picture uses the default, `{name} sent {gift}!`.
- Alerts wait in line. Repeats of a gift by the same viewer are added up in one alert.

| Tab | What you can change |
| --- | --- |
| Text | The text of the alert |
| Style | Duration (5 seconds at first), gift image size, font, font size and text colour |
| Alert Audio | A sound to play with each alert, and its volume |
| Filter | **Minimum Value** hides alerts for smaller gifts |
| Currency Names | What to call TikTok `coins`, Twitch `Bits` and Kick `Kicks` |
| Platform | Which platforms show alerts. Starts with TikTok, Twitch and Kick |

## Super Chat

<img src="images/super-chat.png" width="560" alt="Super Chat preview: a green card with the name Maria Clara, the amount R$ 20,00 and a message, with the Donation test button below">

Each Super Chat is a card with the viewer's picture (or first letter), name, amount and message. Super Stickers also show the sticker.

- The amount is shown in the currency the viewer paid in; it is not converted.
- The colour follows the amount, as on YouTube. YouTube does not publish the limits, so they are approximate. Currencies other than BRL, USD, EUR, GBP, CAD and AUD are always red.
- Each one stays for **Duration** seconds (10 at first) and the next ones wait in line. Refreshing OBS empties the line.
- Messages removed by a moderator disappear. Long messages shrink to fit.

The duration, font, font size, text colour and **Vertical Position** (top, center or bottom of the widget) can be changed in the settings.

## Testing

The **Donation** button under the preview, the same as in the built-in alerts, sends a made-up gift. In the podium and the gift
alert it comes from one of the platforms you selected. The names and amounts in the pictures above are these examples.

- *Gift Alert*: one alert per press, taking turns between the selected platforms.
- *Gift Podium*: shows made-up gifters and moves them on each press. It goes away 30 seconds after the last press or settings change, or when a real gift arrives, and never touches the real podium.
- *Super Chat*: one example per press, with different amounts.

Tests also show in OBS. Long names are cut with `…`.

## Build

Needs JDK 11+, Maven and Caffeinated installed: `mvn clean package`.
