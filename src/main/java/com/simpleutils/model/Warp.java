package com.simpleutils.model;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.Optional;
import java.util.UUID;

/**
 * Immutable data model representing a saved warp point.
 */
public record Warp(
        String name,
        String worldName,
        UUID worldUuid,
        double x,
        double y,
        double z,
        float yaw,
        float pitch,
        String creatorName,
        UUID creatorUuid
) {
    /**
     * Creates a Warp from a Bukkit Location and creator metadata.
     */
    public static Warp fromLocation(String name, Location location, String creatorName, UUID creatorUuid) {
        World world = location.getWorld();
        if (world == null) {
            throw new IllegalArgumentException("Warp location must have a loaded world.");
        }
        return new Warp(
                name,
                world.getName(),
                world.getUID(),
                location.getX(),
                location.getY(),
                location.getZ(),
                location.getYaw(),
                location.getPitch(),
                creatorName,
                creatorUuid
        );
    }

    /**
     * Resolves this warp into a Bukkit Location if the target world is currently loaded.
     */
    public Optional<Location> toLocation() {
        World world = resolveWorld();
        if (world == null) {
            return Optional.empty();
        }
        return Optional.of(new Location(world, x, y, z, yaw, pitch));
    }

    /**
     * Returns a human-readable dimension name (Overworld, Nether, End, or the world name for custom/unloaded worlds).
     */
    public String dimensionName() {
        World world = resolveWorld();
        if (world == null) {
            return worldName != null ? worldName : "Unknown";
        }
        return switch (world.getEnvironment()) {
            case NORMAL -> "Overworld";
            case NETHER -> "Nether";
            case THE_END -> "End";
            case CUSTOM -> world.getName();
        };
    }

    private World resolveWorld() {
        World world = worldUuid != null ? Bukkit.getWorld(worldUuid) : null;
        if (world == null && worldName != null) {
            world = Bukkit.getWorld(worldName);
        }
        return world;
    }
}
