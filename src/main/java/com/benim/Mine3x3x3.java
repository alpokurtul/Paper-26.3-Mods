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
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import com.benim.antixray.AntiXrayReveal;

import java.util.ArrayList;
import java.util.List;

public class Mine3x3x3 extends JavaPlugin implements Listener {

    private NamespacedKey key3x3x3;
    private NamespacedKey key3x3;
    private AntiXrayReveal antiXrayReveal;

    @Override
    public void onEnable() {
        key3x3x3 = new NamespacedKey(this, "kazma_3x3x3");
        key3x3 = new NamespacedKey(this, "kazma_3x3");
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getPluginManager().registerEvents(new AdBlocker(this), this);
        antiXrayReveal = new AntiXrayReveal(this);
        antiXrayReveal.start();
    }

    @Override
    public void onDisable() {
        if (antiXrayReveal != null) antiXrayReveal.stop();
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

        if (args.length != 1 || !(args[0].equalsIgnoreCase("3x3x3") || args[0].equalsIgnoreCase("3x3"))) {
            player.sendMessage(Component.text("Kullanım: /echant 3x3x3 veya /echant 3x3", NamedTextColor.YELLOW));
            return true;
        }

        boolean is3x3x3 = args[0].equalsIgnoreCase("3x3x3");
        NamespacedKey key = is3x3x3 ? key3x3x3 : key3x3;
        String name = is3x3x3 ? "3x3x3 I" : "3x3 I";

        ItemStack item = player.getInventory().getItemInMainHand();
        if (!item.getType().name().endsWith("_PICKAXE")) {
            player.sendMessage(Component.text("Eline bir kazma almalısın!", NamedTextColor.RED));
            return true;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return true;

        if (meta.getPersistentDataContainer().has(key, PersistentDataType.BYTE)) {
            player.sendMessage(Component.text("Bu kazmada zaten " + name + " büyüsü var!", NamedTextColor.YELLOW));
            return true;
        }

        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        meta.setEnchantmentGlintOverride(true);

        List<Component> lore = meta.lore() != null ? new ArrayList<>(meta.lore()) : new ArrayList<>();
        lore.add(Component.text(name, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);

        item.setItemMeta(meta);
        player.sendMessage(Component.text("Kazmana " + name + " büyüsü eklendi!", NamedTextColor.GREEN));
        return true;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        boolean has3x3x3 = pdc.has(key3x3x3, PersistentDataType.BYTE);
        boolean has3x3 = pdc.has(key3x3, PersistentDataType.BYTE);
        if (!has3x3x3 && !has3x3) return;

        // 3x3x3 varsa 3 derinlik, sadece 3x3 varsa 1 derinlik (düz 9 blok)
        int depth = has3x3x3 ? 3 : 1;

        // Bakış yönü: en baskın eksen ileri yön olur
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

        // Kırılan blok merkez. Oyuncu erişim mesafesi içinde baktığı için uzaklık önemli değil.
        Block center = event.getBlock();

        for (int d = 0; d < depth; d++) {
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    if (d == 0 && a == 0 && b == 0) continue; // kırılan blok zaten kırıldı

                    Block target = center.getRelative(
                            fx * d + u[0] * a + v[0] * b,
                            fy * d + u[1] * a + v[1] * b,
                            fz * d + u[2] * a + v[2] * b
                    );

                    if (target.isEmpty() || target.isLiquid() || target.getType() == Material.BEDROCK) continue;

                    target.breakNaturally(item);
                }
            }
        }
    }
}
