package com.benim;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class Mine3x3x3 extends JavaPlugin implements Listener {

    private NamespacedKey enchantKey;

    @Override
    public void onEnable() {
        enchantKey = new NamespacedKey(this, "kazma_3x3x3");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Bu komutu sadece oyuncular kullanabilir!");
            return true;
        }

        if (!player.isOp()) {
            player.sendMessage(Component.text("Bu komutu kullanmak için OP yetkin olmalı!", NamedTextColor.RED));
            return true;
        }

        if (args.length != 1 || !args[0].equalsIgnoreCase("3x3x3")) {
            player.sendMessage(Component.text("Kullanım: /echant 3x3x3", NamedTextColor.YELLOW));
            return true;
        }

        ItemStack item = player.getInventory().getItemInMainHand();
        if (!item.getType().name().endsWith("_PICKAXE")) {
            player.sendMessage(Component.text("Eline bir kazma almalısın!", NamedTextColor.RED));
            return true;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return true;

        if (meta.getPersistentDataContainer().has(enchantKey, PersistentDataType.BYTE)) {
            player.sendMessage(Component.text("Bu kazmada zaten 3x3x3 büyüsü var!", NamedTextColor.YELLOW));
            return true;
        }

        meta.getPersistentDataContainer().set(enchantKey, PersistentDataType.BYTE, (byte) 1);
        meta.setEnchantmentGlintOverride(true);

        List<Component> lore = meta.lore() != null ? new ArrayList<>(meta.lore()) : new ArrayList<>();
        lore.add(Component.text("3x3x3 I", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);

        item.setItemMeta(meta);
        player.sendMessage(Component.text("Kazmana 3x3x3 I büyüsü eklendi!", NamedTextColor.GREEN));
        return true;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        ItemMeta meta = item.getItemMeta();

        if (meta != null && meta.getPersistentDataContainer().has(enchantKey, PersistentDataType.BYTE)) {
            Block center = event.getBlock();
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        if (x == 0 && y == 0 && z == 0) continue;
                        Block target = center.getRelative(x, y, z);
                        if (target.getType() != Material.AIR && target.getType() != Material.BEDROCK) {
                            target.breakNaturally(item);
                        }
                    }
                }
            }
        }
    }
}
