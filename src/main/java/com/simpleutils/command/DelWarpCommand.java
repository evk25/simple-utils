package com.simpleutils.command;

import com.simpleutils.model.Warp;
import com.simpleutils.storage.WarpStorage;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;
import java.util.Optional;

/**
 * Handles /delwarp <name>.
 */
public class DelWarpCommand implements CommandExecutor, TabCompleter {

    private final WarpStorage storage;

    public DelWarpCommand(WarpStorage storage) {
        this.storage = storage;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            sender.sendMessage(Component.text("Usage: /delwarp <name>", NamedTextColor.RED));
            return true;
        }

        Optional<Warp> removed = storage.deleteWarp(args[0]);
        if (removed.isEmpty()) {
            sender.sendMessage(Component.text("Warp '" + args[0] + "' does not exist.", NamedTextColor.RED));
            return true;
        }

        sender.sendMessage(Component.text("Deleted warp '", NamedTextColor.GREEN)
                .append(Component.text(removed.get().name(), NamedTextColor.GOLD))
                .append(Component.text("'.", NamedTextColor.GREEN)));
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
