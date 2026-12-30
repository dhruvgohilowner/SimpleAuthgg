package com.example.simpleauth;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class UnregisterCommand implements CommandExecutor {

    private final SimpleAuth plugin;

    public UnregisterCommand(SimpleAuth plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("simpleauth.admin")) {
            sender.sendMessage(ChatColor.RED + "Aapke paas permission nahi hai.");
            return true;
        }
        if (args.length != 1) {
            sender.sendMessage(ChatColor.RED + "Use: /unregister <playername>");
            return true;
        }
        String name = args[0];
        if (!plugin.isRegistered(name)) {
            sender.sendMessage(ChatColor.RED + name + " registered nahi hai.");
            return true;
        }
        plugin.unregisterPlayer(name);
        sender.sendMessage(ChatColor.GREEN + name + " ka registration delete ho gaya.");
        return true;
    }
}
