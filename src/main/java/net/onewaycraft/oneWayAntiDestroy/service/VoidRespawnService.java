package net.onewaycraft.oneWayAntiDestroy.service;

import net.onewaycraft.oneWayAntiDestroy.config.LanguageManager;
import net.onewaycraft.oneWayAntiDestroy.config.VoidRespawnConfig;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;

public class VoidRespawnService {

    private final VoidRespawnConfig config;
    private final LanguageManager languageManager;
    private final Logger logger;

    public VoidRespawnService(VoidRespawnConfig config, LanguageManager languageManager, Logger logger) {
        this.config = config;
        this.languageManager = languageManager;
        this.logger = logger;
    }

    public boolean shouldRespawn(Item item) {
        if (!config.isEnabled()) {
            return false;
        }

        World itemWorld = item.getWorld();
        return config.isWorldAllowed(itemWorld.getName());
    }

    public Location generateRespawnLocation() {
        World targetWorld = Bukkit.getWorld(config.getTargetWorld());

        if (targetWorld == null) {
            logger.warning("Mundo alvo para respawn não encontrado: " + config.getTargetWorld());
            return null;
        }

        int radius = config.getRadius();
        ThreadLocalRandom random = ThreadLocalRandom.current();

        int x = random.nextInt(-radius, radius + 1);
        int z = random.nextInt(-radius, radius + 1);

        int highestY = targetWorld.getHighestBlockYAt(x, z);

        if (highestY < targetWorld.getMinHeight()) {
            Location spawnLoc = targetWorld.getSpawnLocation();
            logger.info("[VoidRespawn] Nenhum bloco encontrado em X=" + x + " Z=" + z + ", usando spawn do mundo");
            return spawnLoc.clone().add(0, 1, 0);
        }

        return new Location(targetWorld, x + 0.5, highestY + 1, z + 0.5);
    }

    public void respawn(Item item) {
        Location respawnLoc = generateRespawnLocation();

        if (respawnLoc == null) {
            logger.warning("[VoidRespawn] Não foi possível gerar localização de respawn");
            return;
        }

        ItemStack itemStack = item.getItemStack();
        Material material = itemStack.getType();

        if (config.isPlaceBlock() && material.isBlock()) {
            placeBlockAt(item, respawnLoc, material);
        } else {
            teleportItem(item, respawnLoc);
        }
    }

    private void placeBlockAt(Item item, Location location, Material material) {
        Location blockLoc = new Location(
                location.getWorld(),
                location.getBlockX(),
                location.getBlockY(),
                location.getBlockZ()
        );

        Block block = blockLoc.getBlock();
        block.setType(material);

        logger.info("[VoidRespawn] Bloco " + material + " colocado em X=" + blockLoc.getBlockX()
                + " Y=" + blockLoc.getBlockY()
                + " Z=" + blockLoc.getBlockZ()
                + " no mundo " + blockLoc.getWorld().getName());

        item.remove();

        broadcastLocation(material.name(), blockLoc, "protection.void-respawn-placed");
    }

    private void teleportItem(Item item, Location respawnLoc) {
        Material material = item.getItemStack().getType();

        logger.info("[VoidRespawn] Respawnando item " + material
                + " em X=" + respawnLoc.getBlockX()
                + " Y=" + respawnLoc.getBlockY()
                + " Z=" + respawnLoc.getBlockZ()
                + " no mundo " + respawnLoc.getWorld().getName());

        item.teleportAsync(respawnLoc).thenAccept(success -> {
            if (success) {
                item.setVelocity(item.getVelocity().zero());
                logger.info("[VoidRespawn] Item respawnado com sucesso!");
                broadcastLocation(material.name(), respawnLoc, "protection.void-respawn");
            } else {
                logger.warning("[VoidRespawn] Falha ao teleportar item para respawn");
            }
        });
    }

    private void broadcastLocation(String itemName, Location location, String messageKey) {
        if (!config.isBroadcastChat()) {
            return;
        }

        String message = languageManager.getMessage(messageKey,
                "{item}", itemName,
                "{x}", String.valueOf(location.getBlockX()),
                "{y}", String.valueOf(location.getBlockY()),
                "{z}", String.valueOf(location.getBlockZ()),
                "{world}", location.getWorld().getName());

        Bukkit.broadcastMessage(message);
    }
}
