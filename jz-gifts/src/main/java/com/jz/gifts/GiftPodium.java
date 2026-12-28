package com.jz.gifts;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import co.casterlabs.caffeinated.pluginsdk.widgets.Widget;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetDetails;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetDetails.WidgetDetailsCategory;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetInstance;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetInstanceMode;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.WidgetSettingsButton;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.WidgetSettingsLayout;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.WidgetSettingsSection;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.items.*;
import co.casterlabs.koi.api.listener.KoiEventHandler;
import co.casterlabs.koi.api.listener.KoiEventListener;
import co.casterlabs.koi.api.types.events.RichMessageEvent;
import co.casterlabs.koi.api.types.events.StreamStatusEvent;
import co.casterlabs.rakurai.json.Rson;
import co.casterlabs.rakurai.json.element.JsonArray;
import co.casterlabs.rakurai.json.element.JsonElement;
import co.casterlabs.rakurai.json.element.JsonObject;
import co.casterlabs.rakurai.json.serialization.JsonParseException;

/**
 * Events are read through their JSON, which is the same in every app version;
 * the Java getters are not.
 */
public class GiftPodium extends Widget implements KoiEventListener {
    static final WidgetDetails DETAILS = JzGifts.withTestButton(
        new WidgetDetails()
            .withNamespace("com.jz.gift_podium")
            .withIcon("trophy")
            .withCategory(WidgetDetailsCategory.INTERACTION)
            .withFriendlyName("Gift Podium")
            .withShowDemo(true, 3 / 4d)
    );

    // shortcut: one coin, Bit and Kick rank as equals and real money is left out, convert to money if a mixed podium must be exact
    private static final Set<String> CURRENCIES = Set.of("TIKTOK_COINS", "TWITCH_BITS", "KICK_KICKS");

    private static final String TALLY_KEY = "podium.tally";
    private static final long CLOCK_TOLERANCE_MS = 60_000;

    /** UPID -> {name, image, platform, currency, total, first}. The settings only hold a copy, to survive an app restart. */
    private JsonObject tally = new JsonObject();
    private final Set<String> livePlatforms = new HashSet<>();

    @Override
    public synchronized void onInit() {
        JsonObject saved = this.settings().getObject(TALLY_KEY);
        if (saved != null) this.tally = saved;

        this.render();
        this.addKoiListener(this);
    }

    private void render() {
        this.setSettingsLayout(
            new WidgetSettingsLayout()
                .addSection(
                    new WidgetSettingsSection("style", "Style")
                        .addItem(new WidgetSettingsTextBuilder().withId("title").withName("Title").withDefaultValue("Top Gifters").withPlaceholder("").build())
                        .addItem(new WidgetSettingsFontBuilder().withId("font").withName("Font").withDefaultValue("Poppins").build())
                        .addItem(new WidgetSettingsRangeBuilder().withId("font_size").withName("Size").withDefaultValue(13).withStep(1).withMin(8).withMax(64).build())
                        .addItem(new WidgetSettingsColorBuilder().withId("text_color").withName("Text Color").withDefaultValue("#ffffff").build())
                )
                .addSection(JzGifts.unitsSection())
                .addSection(JzGifts.platformSection(this, "Use from (coins, Bits and Kicks only)", "TIKTOK"))
                .addButton(
                    new WidgetSettingsButton("reset")
                        .withIcon("no-symbol")
                        .withIconTitle("Reset Podium")
                        .withText("Reset Podium")
                        .withOnClick(this::reset)
                )
        );
    }

    @KoiEventHandler
    public synchronized void onGift(RichMessageEvent e) {
        JsonObject event = Rson.DEFAULT.toJson(e).getAsObject();
        String platform = event.getObject("streamer").getString("platform");
        if (platform.equals("CASTERLABS_SYSTEM")) return; // A test: only the page shows it.

        JsonObject sender = event.getObject("sender");
        String id = sender.getString("UPID");
        boolean changed = false;

        for (JsonElement element : event.getArray("donations")) {
            JsonObject donation = element.getAsObject();
            String currency = donation.getString("currency");
            // Same as the built-in donation widgets: the amount is the price of one.
            double value = donation.getNumber("amount").doubleValue() * donation.getNumber("count").intValue();
            if (!CURRENCIES.contains(currency) || !(value > 0)) continue;

            JsonObject old = this.tally.containsKey(id) ? this.tally.getObject(id) : null;

            this.tally.put(
                id,
                new JsonObject()
                    .put("name", sender.getString("displayname"))
                    .put("image", sender.get("image_link"))
                    .put("platform", platform)
                    .put("currency", currency)
                    .put("total", value + (old == null ? 0 : old.getNumber("total").doubleValue()))
                    .put("first", old == null ? System.currentTimeMillis() : old.getNumber("first").longValue())
            );
            changed = true;
        }

        if (changed) this.save();
    }

    /** When a platform goes live, gifts older than that live belong to an earlier one. */
    @KoiEventHandler
    public synchronized void onStreamStatus(StreamStatusEvent e) {
        JsonObject event = Rson.DEFAULT.toJson(e).getAsObject();
        String platform = event.getObject("streamer").getString("platform");

        if (!event.getBoolean("is_live")) {
            this.livePlatforms.remove(platform);
            return;
        }

        JsonElement start = event.get("start_time");
        if (start == null || start.isJsonNull() || !this.livePlatforms.add(platform)) return;

        long startedAt = Instant.parse(start.getAsString()).toEpochMilli() - CLOCK_TOLERANCE_MS;
        JsonObject kept = new JsonObject();

        for (Map.Entry<String, JsonElement> entry : this.tally.entrySet()) {
            JsonObject gifter = entry.getValue().getAsObject();
            if (!gifter.getString("platform").equals(platform) || gifter.getNumber("first").longValue() >= startedAt) {
                kept.put(entry.getKey(), gifter);
            }
        }

        if (kept.size() != this.tally.size()) {
            this.tally = kept;
            this.save();
        }
    }

    private synchronized void reset() {
        this.tally = new JsonObject();
        this.save();
    }

    private void save() {
        try {
            // A copy, because the app may read the settings while a gift changes the tally.
            this.settings().set(TALLY_KEY, Rson.DEFAULT.fromJson(this.tally.toString(), JsonObject.class));
        } catch (JsonParseException e) {
            throw new IllegalStateException(e);
        }
        this.broadcastToAll("podium", this.top());
    }

    private synchronized JsonArray top() {
        Set<String> selected = new HashSet<>();
        JsonArray platforms = this.settings().getArray("platform.platforms");
        if (platforms != null) platforms.forEach((p) -> selected.add(p.getAsString()));

        List<JsonObject> gifters = new ArrayList<>();
        for (Map.Entry<String, JsonElement> entry : this.tally.entrySet()) {
            JsonObject gifter = entry.getValue().getAsObject();
            if (selected.contains(gifter.getString("platform"))) gifters.add(gifter);
        }

        // On a tie, whoever got there first stays ahead.
        gifters.sort((a, b) -> {
            int byTotal = Double.compare(b.getNumber("total").doubleValue(), a.getNumber("total").doubleValue());
            return byTotal != 0 ? byTotal : Long.compare(a.getNumber("first").longValue(), b.getNumber("first").longValue());
        });

        JsonArray top = new JsonArray();
        gifters.stream().limit(3).forEach(top::add);
        return top;
    }

    /** The app empties the settings of a new widget after onInit, and an edit may carry an old tally. */
    @Override
    protected synchronized void onSettingsUpdate() {
        this.render();
        this.save();
    }

    @Override
    public void onNewInstance(WidgetInstance instance) {
        // The page asks once it is listening; anything sent now could be lost.
        instance.on("get-podium", () -> {
            try {
                instance.emit("podium", this.top());
            } catch (IOException ignored) {}
        });
    }

    @Override
    public String getWidgetBasePath(WidgetInstanceMode mode) {
        return "/podium.html";
    }

}
