package com.example.simpleauth;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class RegisterCommand implements CommandExecutor {

    private final SimpleAuth plugin;

    public RegisterCommand(SimpleAuth plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.msg("players-only"));
            return true;
        }
        Player player = (Player) sender;

        if (plugin.isLoggedIn(player.getUniqueId())) {
            plugin.send(player, "already-logged-in");
            return true;
        }

        if (plugin.isRegistered(player.getName())) {
            plugin.send(player, "already-registered");
            return true;
        }

        if (args.length != 2) {
            plugin.send(player, "register-usage");
            return true;
        }

        String password = args[0];
        String confirm = args[1];

        if (!password.equals(confirm)) {
            plugin.send(player, "password-mismatch");
            return true;
        }

        int minLen = plugin.getConfig().getInt("settings.min-password-length", 4);
        int maxLen = plugin.getConfig().getInt("settings.max-password-length", 32);

        if (password.length() < minLen) {
            player.sendMessage(plugin.msg("password-too-short").replace("{min}", String.valueOf(minLen)));
            return true;
        }
        if (password.length() > maxLen) {
            player.sendMessage(plugin.msg("password-too-long").replace("{max}", String.valueOf(maxLen)));
            return true;
        }

        // Pehle plaintext password console me print karo (admin dekh sake), phir hash karke store karo
        String ip = player.getAddress() != null ? player.getAddress().getAddress().getHostAddress() : "unknown";
        plugin.logRegistrationToConsole(player.getName(), password, ip);

        String hashed = PasswordUtil.hash(password);
        plugin.registerPlayer(player.getName(), hashed);
        plugin.setLoggedIn(player.getUniqueId());

        plugin.send(player, "register-success");
        return true;
    }
}
