package com.benim.adblock;

import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.server.ServerCommandEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;

public class AdBlocker extends JavaPlugin implements Listener {

    private List<String> blockedCommands;
    private List<String> blockedWords;
    private boolean lockChat;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        blockedCommands = getConfig().getStringList("blocked-commands");
        blockedWords = getConfig().getStringList("blocked-words");
        lockChat = getConfig().getBoolean("lock-chat", false);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        if (lockChat) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onServerCommand(ServerCommandEvent event) {
        if (isBlocked(event.getCommand())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
        if (isBlocked(event.getMessage())) {
            event.setCancelled(true);
        }
    }

    private boolean isBlocked(String command) {
        if (blockedWords.isEmpty()) return false;

        String text = command.toLowerCase(Locale.ROOT).replaceFirst("^[/\\d:\\s]+", "");
        boolean isBlockedCommand = blockedCommands.stream()
                .anyMatch(c -> text.startsWith(c.toLowerCase(Locale.ROOT)));
        if (!isBlockedCommand) return false;

        return blockedWords.stream()
                .anyMatch(w -> text.contains(w.toLowerCase(Locale.ROOT)));
    }
}
