package com.simpleutils.command;

import com.simpleutils.model.Warp;
import com.simpleutils.storage.WarpStorage;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;

/**
 * Handles /warp <name>.
 */
public class WarpCommand implements CommandExecutor, TabCompleter {

    private final WarpStorage storage;

    public WarpCommand(WarpStorage storage) {
        this.storage = storage;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can teleport to warps.", NamedTextColor.RED));
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage(Component.text("Usage: /warp <name>", NamedTextColor.RED));
            return true;
        }

        Optional<Warp> optionalWarp = storage.getWarp(args[0]);
        if (optionalWarp.isEmpty()) {
            sender.sendMessage(Component.text("Warp '" + args[0] + "' does not exist.", NamedTextColor.RED));
            return true;
        }

        Warp warp = optionalWarp.get();
        Optional<Location> optionalLocation = warp.toLocation();
        if (optionalLocation.isEmpty()) {
            sender.sendMessage(Component.text(
                    "The world '" + warp.worldName() + "' for warp '" + warp.name() + "' is not loaded.",
                    NamedTextColor.RED
            ));
            return true;
        }

        player.teleportAsync(optionalLocation.get()).thenAccept(success -> {
            if (success) {
                player.sendMessage(Component.text("Teleported to '", NamedTextColor.GREEN)
                        .append(Component.text(warp.name(), NamedTextColor.GOLD))
                        .append(Component.text("'.", NamedTextColor.GREEN)));
            } else {
                player.sendMessage(Component.text("Failed to teleport to '" + warp.name() + "'.", NamedTextColor.RED));
            }
        });
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return storage.getMatchingWarpNames(args[0]);
        }
        return List.of();
    }
}
