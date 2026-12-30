package com.example.simpleauth;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class SimpleAuth extends JavaPlugin {

    private File dataFile;
    private FileConfiguration dataConfig;

    // username (lowercase) -> "salt:hash"
    private final Map<String, String> registeredPlayers = new HashMap<>();
    // players currently logged in this session
    private final Set<UUID> loggedIn = new HashSet<>();
    // wrong login attempts counter
    private final Map<UUID, Integer> loginAttempts = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadPlayerData();

        getServer().getPluginManager().registerEvents(new AuthListener(this), this);
        getCommand("register").setExecutor(new RegisterCommand(this));
        getCommand("login").setExecutor(new LoginCommand(this));
        getCommand("unregister").setExecutor(new UnregisterCommand(this));

        getLogger().info("SimpleAuth enabled! " + registeredPlayers.size() + " accounts loaded.");
    }

    @Override
    public void onDisable() {
        savePlayerData();
    }

    // ---------- Data persistence ----------

    private void loadPlayerData() {
        dataFile = new File(getDataFolder(), "data.yml");
        if (!dataFile.exists()) {
            getDataFolder().mkdirs();
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                getLogger().severe("data.yml create nahi ho payi: " + e.getMessage());
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        if (dataConfig.contains("accounts")) {
            for (String key : dataConfig.getConfigurationSection("accounts").getKeys(false)) {
                registeredPlayers.put(key, dataConfig.getString("accounts." + key));
            }
        }
    }

    public void savePlayerData() {
        for (Map.Entry<String, String> entry : registeredPlayers.entrySet()) {
            dataConfig.set("accounts." + entry.getKey(), entry.getValue());
        }
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            getLogger().severe("data.yml save nahi ho payi: " + e.getMessage());
        }
    }

    // ---------- Account helpers ----------

    public boolean isRegistered(String username) {
        return registeredPlayers.containsKey(username.toLowerCase());
    }

    public void registerPlayer(String username, String hashedPassword) {
        registeredPlayers.put(username.toLowerCase(), hashedPassword);
        savePlayerData();
    }

    public void unregisterPlayer(String username) {
        registeredPlayers.remove(username.toLowerCase());
        dataConfig.set("accounts." + username.toLowerCase(), null);
        savePlayerData();
    }

    public String getStoredHash(String username) {
        return registeredPlayers.get(username.toLowerCase());
    }

    public boolean isLoggedIn(UUID uuid) {
        return loggedIn.contains(uuid);
    }

    public void setLoggedIn(UUID uuid) {
        loggedIn.add(uuid);
        loginAttempts.remove(uuid);
    }

    public void setLoggedOut(UUID uuid) {
        loggedIn.remove(uuid);
    }

    public int addLoginAttempt(UUID uuid) {
        int attempts = loginAttempts.getOrDefault(uuid, 0) + 1;
        loginAttempts.put(uuid, attempts);
        return attempts;
    }

    // ---------- Messaging ----------

    public String msg(String key) {
        String prefix = ChatColor.translateAlternateColorCodes('&', getConfig().getString("messages.prefix", ""));
        String raw = getConfig().getString("messages." + key, key);
        return prefix + ChatColor.translateAlternateColorCodes('&', raw);
    }

    public void send(Player player, String key) {
        player.sendMessage(msg(key));
    }

    /**
     * Console me clearly highlighted banner print karta hai, jisme username
     * aur abhi-abhi register kiya gaya plaintext password dikhta hai.
     * Aternos admin console me ye alag se dikh jayega.
     */
    public void logRegistrationToConsole(String username, String plainPassword, String ip) {
        String line = "*".repeat(60);
        getLogger().info(line);
        getLogger().info(">>> NEW PLAYER REGISTERED <<<");
        getLogger().info(">>> Username : " + username);
        getLogger().info(">>> Password : " + plainPassword);
        getLogger().info(">>> IP       : " + (ip == null ? "unknown" : ip));
        getLogger().info(line);
    }
}
