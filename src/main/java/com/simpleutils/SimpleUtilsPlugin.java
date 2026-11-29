package com.simpleutils;

import com.simpleutils.command.DelWarpCommand;
import com.simpleutils.command.FlyCommand;
import com.simpleutils.command.ItemCommand;
import com.simpleutils.command.ListWarpsCommand;
import com.simpleutils.command.SetWarpCommand;
import com.simpleutils.command.WarpCommand;
import com.simpleutils.storage.WarpStorage;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main entrypoint for the SimpleUtils plugin.
 */
public class SimpleUtilsPlugin extends JavaPlugin {

    private WarpStorage warpStorage;

    @Override
    public void onEnable() {
        warpStorage = new WarpStorage(this);
        warpStorage.load();

        SetWarpCommand setWarpCommand = new SetWarpCommand(warpStorage);
        WarpCommand warpCommand = new WarpCommand(warpStorage);
        ListWarpsCommand listWarpsCommand = new ListWarpsCommand(warpStorage);
        DelWarpCommand delWarpCommand = new DelWarpCommand(warpStorage);
        FlyCommand flyCommand = new FlyCommand();
        ItemCommand itemCommand = new ItemCommand();

        registerCommand("setwarp", setWarpCommand, setWarpCommand);
        registerCommand("warp", warpCommand, warpCommand);
        registerCommand("listwarps", listWarpsCommand, listWarpsCommand);
        registerCommand("delwarp", delWarpCommand, delWarpCommand);
        registerCommand("fly", flyCommand, flyCommand);
        registerCommand("i", itemCommand, itemCommand);

        getLogger().info("SimpleUtils enabled.");
    }

    @Override
    public void onDisable() {
        if (warpStorage != null) {
            warpStorage.save();
        }
    }

    private void registerCommand(String name, CommandExecutor executor, TabCompleter completer) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().warning("Command '" + name + "' is missing from plugin.yml.");
            return;
        }
        command.setExecutor(executor);
        command.setTabCompleter(completer);
    }
}
