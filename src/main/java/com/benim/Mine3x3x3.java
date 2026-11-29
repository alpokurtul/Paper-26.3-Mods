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
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class Mine3x3x3 extends JavaPlugin implements Listener {

    private NamespacedKey enchantKey;

    @Override
    public void onEnable() {
    enchantKey = new NamespacedKey(this, "kazma_3x3x3");
    saveDefaultConfig();
    getServer().getPluginManager().registerEvents(this, this);
    getServer().getPluginManager().registerEvents(new AdBlocker(this), this);
    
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

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        ItemMeta meta = item.getItemMeta();

        if (meta == null || !meta.getPersistentDataContainer().has(enchantKey, PersistentDataType.BYTE)) {
            return;
        }

        // Bakış yönü (ileri yön)
        Vector look = player.getEyeLocation().getDirection();
        double ax = Math.abs(look.getX());
        double ay = Math.abs(look.getY());
        double az = Math.abs(look.getZ());

        int fx = 0, fy = 0, fz = 0;
        if (ax >= ay && ax >= az) fx = look.getX() > 0 ? 1 : -1;
        else if (ay >= ax && ay >= az) fy = look.getY() > 0 ? 1 : -1;
        else fz = look.getZ() > 0 ? 1 : -1;

        // İleri yöne dik iki eksen (genişlik ve yükseklik)
        int[] u, v;
        if (fx != 0) {
            u = new int[]{0, 1, 0};
            v = new int[]{0, 0, 1};
        } else if (fy != 0) {
            u = new int[]{1, 0, 0};
            v = new int[]{0, 0, 1};
        } else {
            u = new int[]{1, 0, 0};
            v = new int[]{0, 1, 0};
        }

        // Oyuncunun bulunduğu blok (ayak hizası). Küp bu bloktan başlamaz.
        Block playerBlock = player.getLocation().getBlock();
        Block brokenBlock = event.getBlock();

        // Yukarı kazarken baş bloğu bir kat yukarıda olduğu için bir kat atlanır
        int start = (fy > 0) ? 2 : 1;

        for (int d = start; d <= start + 2; d++) {
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    Block target = playerBlock.getRelative(
                            fx * d + u[0] * a + v[0] * b,
                            fy * d + u[1] * a + v[1] * b,
                            fz * d + u[2] * a + v[2] * b
                    );

                    if (target.equals(brokenBlock)) continue; // zaten kırılan blok
                    if (target.isEmpty() || target.isLiquid() || target.getType() == Material.BEDROCK) continue;

                    target.breakNaturally(item);
                }
            }
        }
    }
}
