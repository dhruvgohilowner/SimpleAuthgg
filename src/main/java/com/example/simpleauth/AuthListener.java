package com.example.simpleauth;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Locale;

public class AuthListener implements Listener {

    private final SimpleAuth plugin;

    public AuthListener(SimpleAuth plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        boolean registered = plugin.isRegistered(player.getName());

        if (registered) {
            plugin.send(player, "need-login");
        } else {
            plugin.send(player, "need-register");
        }

        int timeout = plugin.getConfig().getInt("settings.auth-timeout-seconds", 60);
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline() && !plugin.isLoggedIn(player.getUniqueId())) {
                String kickKey = registered ? "kicked-no-login" : "kicked-no-register";
                player.kickPlayer(plugin.msg(kickKey));
            }
        }, timeout * 20L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.setLoggedOut(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onMove(PlayerMoveEvent event) {
        if (plugin.isLoggedIn(event.getPlayer().getUniqueId())) {
            return;
        }
        if (event.getFrom().getX() != event.getTo().getX()
                || event.getFrom().getZ() != event.getTo().getZ()) {
            event.setTo(event.getFrom());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        if (plugin.isLoggedIn(event.getPlayer().getUniqueId())) {
            return;
        }
        String msg = event.getMessage().toLowerCase(Locale.ROOT);
        if (msg.startsWith("/register") || msg.startsWith("/login")) {
            return;
        }
        event.setCancelled(true);
        plugin.send(event.getPlayer(), "not-allowed-yet");
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        if (!plugin.isLoggedIn(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
            plugin.send(event.getPlayer(), "not-allowed-yet");
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            if (!plugin.isLoggedIn(player.getUniqueId())) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (!plugin.isLoggedIn(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        if (!plugin.isLoggedIn(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (!plugin.isLoggedIn(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }
}
