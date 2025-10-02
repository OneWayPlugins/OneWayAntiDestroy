package net.onewaycraft.oneWayAntiDestroy.listener;

import net.onewaycraft.oneWayAntiDestroy.OneWayAntiDestroy;
import net.onewaycraft.oneWayAntiDestroy.enums.DestructionType;
import net.onewaycraft.oneWayAntiDestroy.service.ProtectionService;
import net.onewaycraft.oneWayAntiDestroy.service.VoidRespawnService;
import net.onewaycraft.oneWayAntiDestroy.util.SchedulerUtil;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.ItemSpawnEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class VoidProtectionListener implements Listener {

    private final ProtectionService protectionService;
    private final VoidRespawnService voidRespawnService;
    private final OneWayAntiDestroy plugin;
    private final Set<UUID> monitoredItems;

    public VoidProtectionListener(ProtectionService protectionService, VoidRespawnService voidRespawnService, OneWayAntiDestroy plugin) {
        this.protectionService = protectionService;
        this.voidRespawnService = voidRespawnService;
        this.plugin = plugin;
        this.monitoredItems = new HashSet<>();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onItemSpawn(ItemSpawnEvent event) {
        if (!protectionService.isProtectionEnabled(DestructionType.VOID)) {
            return;
        }

        Item item = event.getEntity();
        if (protectionService.shouldProtect(item, DestructionType.VOID)) {
            monitoredItems.add(item.getUniqueId());
            startMonitoring(item);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    public void onItemVoid(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Item)) {
            return;
        }

        if (event.getCause() != EntityDamageEvent.DamageCause.VOID) {
            return;
        }

        Item item = (Item) event.getEntity();

        if (protectionService.shouldProtect(item, DestructionType.VOID)) {
            event.setCancelled(true);
            handleVoidProtection(item);
        }
    }

    private void startMonitoring(Item item) {
        SchedulerUtil.runEntityTaskLater(plugin, item, () -> {
            if (item.isValid() && !item.isDead() && monitoredItems.contains(item.getUniqueId())) {
                checkVoidPosition(item);
                startMonitoring(item);
            } else {
                monitoredItems.remove(item.getUniqueId());
            }
        }, 5L);
    }

    private void checkVoidPosition(Item item) {
        Location loc = item.getLocation();
        World world = loc.getWorld();

        if (world == null) {
            return;
        }

        if (loc.getY() < world.getMinHeight() + 10) {
            if (plugin.getConfigManager().isDebugEnabled()) {
                plugin.getLogger().info("[DEBUG] Item detectado perto/no void em Y=" + loc.getY());
            }
            handleVoidProtection(item);
        }
    }

    private void handleVoidProtection(Item item) {
        if (voidRespawnService.shouldRespawn(item)) {
            voidRespawnService.respawn(item);
        } else {
            teleportToSafety(item);
        }
    }

    private void teleportToSafety(Item item) {
        Location currentLoc = item.getLocation();
        World world = currentLoc.getWorld();

        if (world == null) {
            return;
        }

        if (plugin.getConfigManager().isDebugEnabled()) {
            plugin.getLogger().info("[DEBUG] Iniciando teleporte de segurança para item: " + item.getItemStack().getType());
        }

        Location safeLoc = findSafeLocation(currentLoc, world);

        if (safeLoc == null) {
            if (plugin.getConfigManager().isDebugEnabled()) {
                plugin.getLogger().info("[DEBUG] Nenhum bloco sólido encontrado, usando spawn");
            }
            safeLoc = world.getSpawnLocation();
        } else if (plugin.getConfigManager().isDebugEnabled()) {
            plugin.getLogger().info("[DEBUG] Bloco sólido encontrado em Y=" + safeLoc.getY());
        }

        Location finalSafeLoc = safeLoc;
        item.teleportAsync(finalSafeLoc).thenAccept(success -> {
            if (success) {
                if (plugin.getConfigManager().isDebugEnabled()) {
                    plugin.getLogger().info("[DEBUG] Teleporte bem-sucedido para Y=" + finalSafeLoc.getY());
                }
                if (item.isValid() && !item.isDead()) {
                    item.setVelocity(item.getVelocity().zero());
                }
            } else {
                plugin.getLogger().warning("[DEBUG] Falha no teleporte!");
            }
        });
    }

    private Location findSafeLocation(Location fromLoc, World world) {
        int startY = world.getMinHeight();
        int maxY = Math.min(world.getMaxHeight(), 320);

        if (plugin.getConfigManager().isDebugEnabled()) {
            plugin.getLogger().info("[DEBUG] Procurando bloco sólido de Y=" + startY + " até Y=" + maxY);
        }

        for (int y = startY; y < maxY; y++) {
            Location checkLoc = new Location(world, fromLoc.getBlockX() + 0.5, y, fromLoc.getBlockZ() + 0.5);

            if (checkLoc.getBlock().getType().isSolid()) {
                if (plugin.getConfigManager().isDebugEnabled()) {
                    plugin.getLogger().info("[DEBUG] Bloco sólido encontrado: " + checkLoc.getBlock().getType() + " em Y=" + y);
                }
                return checkLoc.add(0, 1, 0);
            }
        }

        if (plugin.getConfigManager().isDebugEnabled()) {
            plugin.getLogger().info("[DEBUG] Nenhum bloco sólido encontrado na coluna X=" + fromLoc.getBlockX() + " Z=" + fromLoc.getBlockZ());
        }
        return null;
    }
}
