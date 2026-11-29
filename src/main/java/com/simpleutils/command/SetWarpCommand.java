package com.simpleutils.command;

import com.simpleutils.model.Warp;
import com.simpleutils.storage.WarpStorage;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * Handles /setwarp <name>.
 */
public class SetWarpCommand implements CommandExecutor, TabCompleter {

    private final WarpStorage storage;

    public SetWarpCommand(WarpStorage storage) {
        this.storage = storage;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can set warps.", NamedTextColor.RED));
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage(Component.text("Usage: /setwarp <name>", NamedTextColor.RED));
            return true;
        }

        String name = args[0];
        if (!WarpStorage.isValidName(name)) {
            sender.sendMessage(Component.text(
                    "Warp name must only contain alphanumeric characters (A-Z, a-z, 0-9).",
                    NamedTextColor.RED
            ));
            return true;
        }

        Warp warp = Warp.fromLocation(name, player.getLocation(), player.getName(), player.getUniqueId());
        boolean updated = storage.setWarp(warp);

        String action = updated ? "Updated" : "Created";
        sender.sendMessage(Component.text(action + " warp '", NamedTextColor.GREEN)
                .append(Component.text(warp.name(), NamedTextColor.GOLD))
                .append(Component.text("'.", NamedTextColor.GREEN)));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return List.of();
    }
}
