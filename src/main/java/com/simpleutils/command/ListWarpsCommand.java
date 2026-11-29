package com.simpleutils.command;

import com.simpleutils.model.Warp;
import com.simpleutils.storage.WarpStorage;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Handles /listwarps [username].
 */
public class ListWarpsCommand implements CommandExecutor, TabCompleter {

    private final WarpStorage storage;

    public ListWarpsCommand(WarpStorage storage) {
        this.storage = storage;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 1) {
            sender.sendMessage(Component.text("Usage: /listwarps [username]", NamedTextColor.RED));
            return true;
        }

        List<Warp> warps;
        if (args.length == 0) {
            warps = storage.getWarpsSortedByName();
        } else {
            String arg = args[0];
            String lower = arg.toLowerCase(Locale.ROOT);
            if (lower.equals("username") || lower.equals("user") || lower.equals("creator")) {
                warps = storage.getWarpsSortedByCreator();
            } else if (lower.equals("name")) {
                warps = storage.getWarpsSortedByName();
            } else {
                warps = storage.getWarpsSortedByName().stream()
                        .filter(w -> w.creatorName() != null && w.creatorName().equalsIgnoreCase(arg))
                        .toList();
                if (warps.isEmpty()) {
                    sender.sendMessage(Component.text(
                            "No warps found for player '" + arg + "'.",
                            NamedTextColor.RED
                    ));
                    return true;
                }
            }
        }

        if (warps.isEmpty()) {
            sender.sendMessage(Component.text("No warps have been set yet.", NamedTextColor.GRAY));
            return true;
        }

        sender.sendMessage(Component.text("--- Warp List ---", NamedTextColor.WHITE));
        for (Warp warp : warps) {
            Component clickableName = Component.text("[" + warp.name() + "]", NamedTextColor.GOLD, TextDecoration.BOLD)
                    .clickEvent(ClickEvent.runCommand("/warp " + warp.name()))
                    .hoverEvent(HoverEvent.showText(
                            Component.text("Click to teleport to " + warp.name(), NamedTextColor.GRAY)
                    ));

            Component details = Component.text(
                    " - " + warp.dimensionName() + " - (" + warp.creatorName() + ")",
                    NamedTextColor.DARK_GRAY
            );
            sender.sendMessage(clickableName.append(details));
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            List<String> suggestions = new ArrayList<>();
            if ("username".startsWith(prefix)) {
                suggestions.add("username");
            }
            suggestions.addAll(storage.getMatchingCreatorNames(args[0]));
            return suggestions;
        }
        return List.of();
    }
}
