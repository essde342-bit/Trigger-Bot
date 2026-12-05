package com.essde342.altmanager;

import com.essde342.altmanager.mixin.MinecraftClientAccessor;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

public final class AltProfiles {
    private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z0-9_]{3,16}");
    private static final List<String> PROFILES = new ArrayList<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("trigger-alt-manager.txt");
    private static boolean loaded;

    private AltProfiles() {}

    public static void load() {
        if (loaded) return;
        loaded = true;
        PROFILES.clear();
        if (!Files.exists(FILE)) return;

        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String name = line.trim();
                if (isValidName(name) && !contains(name)) PROFILES.add(name);
            }
        } catch (IOException exception) {
            System.err.println("[Trigger Alt Manager] Could not read profiles: " + exception.getMessage());
        }
    }

    public static void save() {
        load();
        try {
            Files.createDirectories(FILE.getParent());
            Files.write(FILE, PROFILES, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.err.println("[Trigger Alt Manager] Could not save profiles: " + exception.getMessage());
        }
    }

    public static boolean add(String name) {
        load();
        String normalized = name == null ? "" : name.trim();
        if (!isValidName(normalized) || contains(normalized)) return false;
        PROFILES.add(normalized);
        save();
        return true;
    }

    public static boolean remove(String name) {
        load();
        boolean removed = PROFILES.removeIf(profile -> profile.equalsIgnoreCase(name));
        if (removed) save();
        return removed;
    }

    public static List<String> all() {
        load();
        return Collections.unmodifiableList(new ArrayList<>(PROFILES));
    }

    public static boolean isValidName(String name) {
        return name != null && VALID_NAME.matcher(name).matches();
    }

    public static String currentName() {
        return MinecraftClient.getInstance().getSession().getUsername();
    }

    /**
     * Changes only the local client profile. This creates an offline UUID and
     * an empty token; it does not authenticate with Mojang/Microsoft or grant
     * access to online-mode servers.
     */
    public static boolean select(String name) {
        if (!isValidName(name)) return false;

        UUID offlineUuid = UUID.nameUUIDFromBytes(
                ("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
        Session localSession = new Session(
                name,
                offlineUuid,
                "",
                java.util.Optional.empty(),
                java.util.Optional.empty(),
                Session.AccountType.LEGACY
        );

        MinecraftClient client = MinecraftClient.getInstance();
        ((MinecraftClientAccessor) client).triggerAltManager$setSession(localSession);
        return client.getSession().getUsername().equals(name);
    }

    private static boolean contains(String name) {
        return PROFILES.stream().anyMatch(existing ->
                existing.toLowerCase(Locale.ROOT).equals(name.toLowerCase(Locale.ROOT)));
    }
}
