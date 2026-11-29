package com.simpleutils.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Handles /i <item> [qty].
 */
public class ItemCommand implements CommandExecutor, TabCompleter {

    private static final int MAX_QUANTITY = 2304; // 36 inventory slots * 64
    private static final List<String> QUANTITY_SUGGESTIONS = List.of("1", "16", "32", "64");

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can spawn items.", NamedTextColor.RED));
            return true;
        }

        if (args.length < 1 || args.length > 2) {
            sender.sendMessage(Component.text("Usage: /i <item> [qty]", NamedTextColor.RED));
            return true;
        }

        Material material = Material.matchMaterial(args[0]);
        if (material == null || !material.isItem() || material.isAir()) {
            sender.sendMessage(Component.text("Unknown or non-obtainable item '" + args[0] + "'.", NamedTextColor.RED));
            return true;
        }

        int quantity = 1;
        if (args.length == 2) {
            try {
                quantity = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                sender.sendMessage(Component.text("Invalid quantity '" + args[1] + "'.", NamedTextColor.RED));
                return true;
            }
            if (quantity <= 0 || quantity > MAX_QUANTITY) {
                sender.sendMessage(Component.text(
                        "Quantity must be between 1 and " + MAX_QUANTITY + ".",
                        NamedTextColor.RED
                ));
                return true;
            }
        }

        int maxStack = Math.max(1, material.getMaxStackSize());
        int remaining = quantity;
        boolean droppedAny = false;

        while (remaining > 0) {
            int stackSize = Math.min(remaining, maxStack);
            ItemStack stack = new ItemStack(material, stackSize);
            Map<Integer, ItemStack> leftovers = player.getInventory().addItem(stack);
            for (ItemStack leftover : leftovers.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), leftover);
                droppedAny = true;
            }
            remaining -= stackSize;
        }

        String itemName = material.key().value();
        Component message = Component.text("Given ", NamedTextColor.GREEN)
                .append(Component.text(quantity + "x ", NamedTextColor.GOLD))
                .append(Component.text(itemName, NamedTextColor.GOLD))
                .append(Component.text(".", NamedTextColor.GREEN));

        if (droppedAny) {
            message = message.append(Component.text(" (Excess dropped at your feet.)", NamedTextColor.GRAY));
        }

        player.sendMessage(message);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String raw = args[0].toLowerCase(Locale.ROOT);
            String prefix = raw.startsWith("minecraft:") ? raw.substring("minecraft:".length()) : raw;
            return Arrays.stream(Material.values())
                    .filter(material -> material.isItem() && !material.isAir())
                    .map(material -> material.key().value())
                    .filter(name -> name.startsWith(prefix))
                    .limit(50)
                    .toList();
        }
        if (args.length == 2) {
            return QUANTITY_SUGGESTIONS.stream()
                    .filter(q -> q.startsWith(args[1]))
                    .toList();
        }
        return List.of();
    }
}
