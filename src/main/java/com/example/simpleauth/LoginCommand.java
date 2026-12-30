package com.example.simpleauth;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class LoginCommand implements CommandExecutor {

    private final SimpleAuth plugin;

    public LoginCommand(SimpleAuth plugin) {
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

        if (!plugin.isRegistered(player.getName())) {
            plugin.send(player, "not-registered");
            return true;
        }

        if (args.length != 1) {
            plugin.send(player, "login-usage");
            return true;
        }

        String password = args[0];
        String stored = plugin.getStoredHash(player.getName());

        if (PasswordUtil.verify(password, stored)) {
            plugin.setLoggedIn(player.getUniqueId());
            plugin.send(player, "login-success");
            plugin.getLogger().info(player.getName() + " successfully logged in.");
        } else {
            int attempts = plugin.addLoginAttempt(player.getUniqueId());
            int max = plugin.getConfig().getInt("settings.max-login-attempts", 3);
            player.sendMessage(plugin.msg("login-wrong-password")
                    .replace("{attempts}", String.valueOf(attempts))
                    .replace("{max}", String.valueOf(max)));

            if (attempts >= max) {
                player.kickPlayer(plugin.msg("kicked-too-many-attempts"));
            }
        }
        return true;
    }
}
