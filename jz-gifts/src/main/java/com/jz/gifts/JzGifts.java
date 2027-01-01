package com.jz.gifts;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

import co.casterlabs.caffeinated.pluginsdk.Caffeinated;
import co.casterlabs.caffeinated.pluginsdk.CaffeinatedPlugin;
import co.casterlabs.caffeinated.pluginsdk.CaffeinatedPluginImplementation;
import co.casterlabs.caffeinated.pluginsdk.widgets.Widget;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetDetails;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.WidgetSettingsSection;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.items.WidgetSettingsPlatformDropdownBuilder;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.items.WidgetSettingsTextBuilder;
import co.casterlabs.commons.functional.tuples.Pair;
import co.casterlabs.koi.api.KoiIntegrationFeatures;
import co.casterlabs.rakurai.json.element.JsonArray;

@CaffeinatedPluginImplementation
public class JzGifts extends CaffeinatedPlugin {
    private static GiftTally tally;

    @Override
    public void onInit() {
        tally = new GiftTally(GiftTally.defaultFile());
        this.addKoiListener(tally);

        Caffeinated.getInstance().getPlugins()
            .registerWidgetFactory(this, GiftPodium.DETAILS, (d) -> new GiftPodium())
            .registerWidgetFactory(this, GiftAlert.DETAILS, (d) -> new GiftAlert())
            .registerWidgetFactory(this, SuperChat.DETAILS, (d) -> new SuperChat());
    }

    @Override
    public void onClose() {}

    static GiftTally tally() {
        return tally;
    }

    @Override
    public String getName() {
        return "Jz Gifts";
    }

    @Override
    public String getId() {
        return "com.jz.gifts";
    }

    @Override
    public Pair<String, String> getResource(String resource) throws IOException {
        String file = resource.substring(resource.lastIndexOf('/') + 1).split("\\?")[0];

        try (InputStream in = JzGifts.class.getResourceAsStream("/jz/" + file)) {
            if (file.isEmpty() || in == null) throw new FileNotFoundException(resource);

            return new Pair<>(
                new String(in.readAllBytes(), StandardCharsets.UTF_8),
                file.endsWith(".js") ? "text/javascript" : "text/html"
            );
        }
    }

    /**
     * Shows the app's own test button under the preview, as the built-in alerts do.
     * By reflection, because the event type's class has another package in the next app version.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    static WidgetDetails withTestButton(WidgetDetails details) {
        try {
            for (Method method : WidgetDetails.class.getMethods()) {
                if (!method.getName().equals("withTestEvents")) continue;

                Class type = method.getParameterTypes()[0].getComponentType();
                Object events = Array.newInstance(type, 1);
                Array.set(events, 0, Enum.valueOf(type, "DONATION"));
                return (WidgetDetails) method.invoke(details, events);
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {}

        return details; // The widgets work without the button.
    }

    /** What each platform's own currency is called on screen. */
    static WidgetSettingsSection unitsSection() {
        return new WidgetSettingsSection("units", "Currency Names")
            .addItem(new WidgetSettingsTextBuilder().withId("tiktok_coins").withName("TikTok").withDefaultValue("coins").withPlaceholder("").build())
            .addItem(new WidgetSettingsTextBuilder().withId("twitch_bits").withName("Twitch").withDefaultValue("Bits").withPlaceholder("").build())
            .addItem(new WidgetSettingsTextBuilder().withId("kick_kicks").withName("Kick").withDefaultValue("Kicks").withPlaceholder("").build());
    }

    /** The same platform selector the built-in widgets have, with our own first choice. */
    static WidgetSettingsSection platformSection(Widget widget, String label, String... defaults) {
        if (!widget.settings().has("platform.platforms")) {
            JsonArray platforms = new JsonArray();
            for (String platform : defaults) platforms.add(platform);
            widget.settings().set("platform.platforms", platforms);
        }

        return new WidgetSettingsSection("platform", "Platform")
            .addItem(
                new WidgetSettingsPlatformDropdownBuilder()
                    .withId("platforms")
                    .withName(label)
                    .withAllowMultiple(true)
                    .withRequiredFeatures(new KoiIntegrationFeatures[] {
                            KoiIntegrationFeatures.DONATION_ALERT
                    })
                    .build()
            );
    }

}
