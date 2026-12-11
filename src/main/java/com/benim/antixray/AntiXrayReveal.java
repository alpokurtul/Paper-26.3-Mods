package com.benim.antixray;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Paper'in anti-xray motoru gömülü cevherleri gizler. Bu sınıf, oyuncu gizli bir
 * cevhere yeterince yaklaştığında gerçek bloğu o oyuncuya gönderir.
 *
 * Mağaraya açık (havaya bakan) cevherlere dokunulmaz: onlar zaten Paper tarafından
 * görünür bırakılır, mağaralar olduğu gibi kalır.
 */
public class AntiXrayReveal implements Listener {

    static final String BYPASS_PERMISSION = "antixray.bypass";

    private record Pos(int x, int y, int z) {}

    private final JavaPlugin plugin;
    private final boolean enabled;
    private final int radius;
    private final long interval;
    private final Set<Material> ores;
    private final Set<String> worlds;
    private final Map<UUID, Set<Pos>> revealed = new HashMap<>();
    private BukkitTask task;

    public AntiXrayReveal(JavaPlugin plugin) {
        this.plugin = plugin;
        this.enabled = plugin.getConfig().getBoolean("antixray.enabled", true);
        this.radius = Math.max(1, plugin.getConfig().getInt("antixray.reveal-radius", 5));
        this.interval = Math.max(1, plugin.getConfig().getLong("antixray.check-interval-ticks", 10L));

        List<String> names = plugin.getConfig().getStringList("antixray.ores");
        this.ores = names.stream()
                .map(Material::matchMaterial)
                .filter(m -> m != null)
                .collect(Collectors.toCollection(HashSet::new));

        this.worlds = new HashSet<>(plugin.getConfig().getStringList("antixray.worlds"));
    }

    public void start() {
        if (!enabled || ores.isEmpty()) return;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, interval, interval);
    }

    public void stop() {
        if (task != null) task.cancel();
        revealed.clear();
    }

    private void tick() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.hasPermission(BYPASS_PERMISSION)) continue;
            if (!worlds.isEmpty() && !worlds.contains(player.getWorld().getName())) continue;
            scan(player);
        }
    }

    private void scan(Player player) {
        World world = player.getWorld();
        int cx = player.getLocation().getBlockX();
        int cy = player.getLocation().getBlockY();
        int cz = player.getLocation().getBlockZ();
        Set<Pos> seen = revealed.computeIfAbsent(player.getUniqueId(), k -> new HashSet<>());

        int minY = world.getMinHeight();
        int maxY = world.getMaxHeight() - 1;
        int r2 = radius * radius;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                int y = cy + dy;
                if (y < minY || y > maxY) continue;
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dy * dy + dz * dz > r2) continue;

                    Block block = world.getBlockAt(cx + dx, y, cz + dz);
                    if (!ores.contains(block.getType())) continue;

                    Pos pos = new Pos(block.getX(), block.getY(), block.getZ());
                    if (seen.contains(pos)) continue;
                    seen.add(pos);

                    // Mağaraya açık cevherler zaten görünür; onlara hiç dokunma.
                    if (isExposedToAir(block)) continue;

                    player.sendBlockChange(block.getLocation(), block.getBlockData());
                }
            }
        }
    }

    private boolean isExposedToAir(Block block) {
        return block.getRelative(1, 0, 0).getType().isAir()
                || block.getRelative(-1, 0, 0).getType().isAir()
                || block.getRelative(0, 1, 0).getType().isAir()
                || block.getRelative(0, -1, 0).getType().isAir()
                || block.getRelative(0, 0, 1).getType().isAir()
                || block.getRelative(0, 0, -1).getType().isAir();
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        revealed.remove(event.getPlayer().getUniqueId());
    }
}
