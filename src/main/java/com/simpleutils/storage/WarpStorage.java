package com.simpleutils.storage;

import com.simpleutils.model.Warp;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.regex.Pattern;

/**
 * Handles loading, saving, and querying warps in warps.yml.
 */
public class WarpStorage {

    private static final Pattern ALPHANUMERIC_PATTERN = Pattern.compile("^[A-Za-z0-9]+$");

    private final JavaPlugin plugin;
    private final File warpsFile;
    private final Map<String, Warp> warps = new ConcurrentHashMap<>();

    public WarpStorage(JavaPlugin plugin) {
        this.plugin = plugin;
        this.warpsFile = new File(plugin.getDataFolder(), "warps.yml");
    }

    /**
     * Checks whether a warp name consists solely of ASCII alphanumeric characters [A-Za-z0-9].
     */
    public static boolean isValidName(String name) {
        return name != null && ALPHANUMERIC_PATTERN.matcher(name).matches();
    }

    /**
     * Loads all warps from warps.yml into memory.
     */
    public void load() {
        warps.clear();
        if (!warpsFile.exists()) {
            return;
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(warpsFile);
        ConfigurationSection section = config.getConfigurationSection("warps");
        if (section == null) {
            return;
        }

        for (String key : section.getKeys(false)) {
            ConfigurationSection entry = section.getConfigurationSection(key);
            if (entry == null) {
                continue;
            }

            String name = entry.getString("name", key);
            if (!isValidName(name)) {
                plugin.getLogger().warning("Skipping invalid warp name in warps.yml: " + name);
                continue;
            }

            String worldName = entry.getString("world");
            UUID worldUuid = parseUuid(entry.getString("world-uuid"));
            double x = entry.getDouble("x");
            double y = entry.getDouble("y");
            double z = entry.getDouble("z");
            float yaw = (float) entry.getDouble("yaw");
            float pitch = (float) entry.getDouble("pitch");
            String creatorName = entry.getString("creator-name", "Unknown");
            UUID creatorUuid = parseUuid(entry.getString("creator-uuid"));

            Warp warp = new Warp(name, worldName, worldUuid, x, y, z, yaw, pitch, creatorName, creatorUuid);
            warps.put(normalizeKey(name), warp);
        }
    }

    /**
     * Persists all in-memory warps to warps.yml.
     */
    public synchronized void save() {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            plugin.getLogger().severe("Could not create plugin data folder: " + plugin.getDataFolder());
            return;
        }

        YamlConfiguration config = new YamlConfiguration();
        List<Warp> sorted = getWarpsSortedByName();
        for (Warp warp : sorted) {
            String path = "warps." + normalizeKey(warp.name());
            config.set(path + ".name", warp.name());
            config.set(path + ".world", warp.worldName());
            config.set(path + ".world-uuid", warp.worldUuid() != null ? warp.worldUuid().toString() : null);
            config.set(path + ".x", warp.x());
            config.set(path + ".y", warp.y());
            config.set(path + ".z", warp.z());
            config.set(path + ".yaw", warp.yaw());
            config.set(path + ".pitch", warp.pitch());
            config.set(path + ".creator-name", warp.creatorName());
            config.set(path + ".creator-uuid", warp.creatorUuid() != null ? warp.creatorUuid().toString() : null);
        }

        try {
            config.save(warpsFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save warps.yml", e);
        }
    }

    /**
     * Creates or updates a warp and saves it to disk.
     *
     * @return true if an existing warp was overwritten, false if this is a new warp.
     */
    public boolean setWarp(Warp warp) {
        boolean existed = warps.put(normalizeKey(warp.name()), warp) != null;
        save();
        return existed;
    }

    /**
     * Looks up a warp by name (case-insensitive).
     */
    public Optional<Warp> getWarp(String name) {
        if (name == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(warps.get(normalizeKey(name)));
    }

    /**
     * Deletes a warp by name (case-insensitive) and saves if removed.
     */
    public Optional<Warp> deleteWarp(String name) {
        if (name == null) {
            return Optional.empty();
        }
        Warp removed = warps.remove(normalizeKey(name));
        if (removed != null) {
            save();
        }
        return Optional.ofNullable(removed);
    }

    /**
     * Returns all warps sorted alphabetically by warp name (case-insensitive).
     */
    public List<Warp> getWarpsSortedByName() {
        List<Warp> list = new ArrayList<>(warps.values());
        list.sort(Comparator.comparing(Warp::name, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    /**
     * Returns all warps sorted alphabetically by creator username, then by warp name.
     */
    public List<Warp> getWarpsSortedByCreator() {
        List<Warp> list = new ArrayList<>(warps.values());
        list.sort(Comparator.comparing(Warp::creatorName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Warp::name, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    /**
     * Returns warp names matching the given prefix, sorted alphabetically.
     */
    public List<String> getMatchingWarpNames(String prefix) {
        String lowerPrefix = prefix == null ? "" : prefix.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (Warp warp : warps.values()) {
            if (warp.name().toLowerCase(Locale.ROOT).startsWith(lowerPrefix)) {
                matches.add(warp.name());
            }
        }
        matches.sort(String.CASE_INSENSITIVE_ORDER);
        return matches;
    }

    /**
     * Returns distinct creator usernames matching the given prefix, sorted alphabetically.
     */
    public List<String> getMatchingCreatorNames(String prefix) {
        String lowerPrefix = prefix == null ? "" : prefix.toLowerCase(Locale.ROOT);
        return warps.values().stream()
                .map(Warp::creatorName)
                .filter(name -> name != null && name.toLowerCase(Locale.ROOT).startsWith(lowerPrefix))
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    private static String normalizeKey(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    private static UUID parseUuid(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}
