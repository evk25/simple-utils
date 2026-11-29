package com.simpleutils.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;

/**
 * Handles /fly [player] to toggle survival-mode flight.
 */
public class FlyCommand implements CommandExecutor, TabCompleter {

    private static final String OTHERS_PERMISSION = "simpleutils.fly.others";

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 1) {
            sender.sendMessage(Component.text("Usage: /fly [player]", NamedTextColor.RED));
            return true;
        }

        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(Component.text("Usage: /fly <player>", NamedTextColor.RED));
                return true;
            }
            boolean enabled = toggleFlight(player);
            sendToggleMessage(player, enabled);
            return true;
        }

        if (!sender.hasPermission(OTHERS_PERMISSION)) {
            sender.sendMessage(Component.text("You do not have permission to toggle flight for other players.", NamedTextColor.RED));
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            sender.sendMessage(Component.text("Player '" + args[0] + "' is not online.", NamedTextColor.RED));
            return true;
        }

        boolean enabled = toggleFlight(target);
        sendToggleMessage(target, enabled);
        if (!target.equals(sender)) {
            String state = enabled ? "enabled" : "disabled";
            sender.sendMessage(Component.text("Flight " + state + " for ", NamedTextColor.GREEN)
                    .append(Component.text(target.getName(), NamedTextColor.GOLD))
                    .append(Component.text(".", NamedTextColor.GREEN)));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && sender.hasPermission(OTHERS_PERMISSION)) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(prefix))
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .toList();
        }
        return List.of();
    }

    private static boolean toggleFlight(Player player) {
        boolean newState = !player.getAllowFlight();
        player.setAllowFlight(newState);
        if (!newState) {
            player.setFlying(false);
        }
        return newState;
    }

    private static void sendToggleMessage(Player player, boolean enabled) {
        if (enabled) {
            player.sendMessage(Component.text("Flight enabled.", NamedTextColor.GREEN));
        } else {
            player.sendMessage(Component.text("Flight disabled.", NamedTextColor.YELLOW));
        }
    }
}
