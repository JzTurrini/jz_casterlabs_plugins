package com.jz.gifts;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

import co.casterlabs.koi.api.listener.KoiEventHandler;
import co.casterlabs.koi.api.listener.KoiEventListener;
import co.casterlabs.koi.api.types.events.RichMessageEvent;
import co.casterlabs.koi.api.types.events.StreamStatusEvent;
import co.casterlabs.rakurai.json.Rson;
import co.casterlabs.rakurai.json.element.JsonArray;
import co.casterlabs.rakurai.json.element.JsonElement;
import co.casterlabs.rakurai.json.element.JsonObject;

/**
 * Who sent how much in the current live. It belongs to the plugin, so gifts
 * count from the moment the app opens, with or without a podium widget.
 *
 * Events are read through their JSON, which is the same in every app version;
 * the Java getters are not.
 */
public class GiftTally implements KoiEventListener {
    // shortcut: one coin, Bit and Kick rank as equals and real money is left out, convert to money if a mixed podium must be exact
    private static final Set<String> CURRENCIES = Set.of("TIKTOK_COINS", "TWITCH_BITS", "KICK_KICKS");

    private static final long CLOCK_TOLERANCE_MS = 60_000;

    private final Path file;
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();
    private final Set<String> livePlatforms = new HashSet<>();

    /** UPID -> {name, image, platform, currency, total, first}. The file only holds a copy, to survive an app restart. */
    private JsonObject tally = new JsonObject();

    GiftTally(Path file) {
        this.file = file;

        try {
            if (Files.exists(file)) {
                this.tally = Rson.DEFAULT.fromJson(Files.readString(file, StandardCharsets.UTF_8), JsonObject.class);
            }
        } catch (Exception e) {
            e.printStackTrace(); // Starts an empty podium.
        }
    }

    void addListener(Runnable listener) {
        this.listeners.add(listener);
    }

    void removeListener(Runnable listener) {
        this.listeners.remove(listener);
    }

    @KoiEventHandler
    public void onGift(RichMessageEvent e) {
        JsonObject event = Rson.DEFAULT.toJson(e).getAsObject();
        String platform = event.getObject("streamer").getString("platform");
        if (platform.equals("CASTERLABS_SYSTEM")) return; // A test: only the page shows it.

        JsonObject sender = event.getObject("sender");
        String id = sender.getString("UPID");
        boolean changed = false;

        synchronized (this) {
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
        }

        if (changed) this.changed();
    }

    /** When a platform goes live, gifts older than that live belong to an earlier one. */
    @KoiEventHandler
    public void onStreamStatus(StreamStatusEvent e) {
        JsonObject event = Rson.DEFAULT.toJson(e).getAsObject();
        String platform = event.getObject("streamer").getString("platform");

        synchronized (this) {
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

            if (kept.size() == this.tally.size()) return;
            this.tally = kept;
        }

        this.changed();
    }

    /** Only the platforms of the podium that asked, so the others keep their totals. */
    void reset(Set<String> platforms) {
        synchronized (this) {
            JsonObject kept = new JsonObject();
            for (Map.Entry<String, JsonElement> entry : this.tally.entrySet()) {
                if (!platforms.contains(entry.getValue().getAsObject().getString("platform"))) {
                    kept.put(entry.getKey(), entry.getValue());
                }
            }
            this.tally = kept;
        }
        this.changed();
    }

    synchronized JsonArray top(Set<String> platforms, int limit) {
        List<JsonObject> gifters = new ArrayList<>();
        for (Map.Entry<String, JsonElement> entry : this.tally.entrySet()) {
            JsonObject gifter = entry.getValue().getAsObject();
            if (platforms.contains(gifter.getString("platform"))) gifters.add(gifter);
        }

        // On a tie, whoever got there first stays ahead.
        gifters.sort((a, b) -> {
            int byTotal = Double.compare(b.getNumber("total").doubleValue(), a.getNumber("total").doubleValue());
            return byTotal != 0 ? byTotal : Long.compare(a.getNumber("first").longValue(), b.getNumber("first").longValue());
        });

        JsonArray top = new JsonArray();
        gifters.stream().limit(limit).forEach(top::add);
        return top;
    }

    private void changed() {
        this.save();
        this.listeners.forEach(Runnable::run);
    }

    private synchronized void save() {
        try {
            Files.createDirectories(this.file.getParent());
            Path temp = this.file.resolveSibling(this.file.getFileName() + ".tmp");
            Files.writeString(temp, this.tally.toString(), StandardCharsets.UTF_8);
            Files.move(temp, this.file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace(); // The podium still works until the app closes.
        }
    }

    /** The folder where the app keeps its own preferences. */
    static Path defaultFile() {
        String home = System.getProperty("user.home");
        String os = System.getProperty("os.name").toLowerCase();

        Path base;
        if (os.startsWith("windows")) {
            base = Path.of(System.getenv("APPDATA"));
        } else if (os.startsWith("mac")) {
            base = Path.of(home, "Library", "Application Support");
        } else {
            base = Path.of(home, ".config");
        }

        return base.resolve("casterlabs-caffeinated").resolve("preferences").resolve("jz-gifts-podium.json");
    }

}
