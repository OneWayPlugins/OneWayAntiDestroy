package net.onewaycraft.oneWayAntiDestroy.listener;

import net.onewaycraft.oneWayAntiDestroy.OneWayAntiDestroy;
import net.onewaycraft.oneWayAntiDestroy.enums.DestructionType;
import net.onewaycraft.oneWayAntiDestroy.service.ProtectionService;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class EnderChestProtectionListener implements Listener {

    private final ProtectionService protectionService;
    private final OneWayAntiDestroy plugin;

    public EnderChestProtectionListener(ProtectionService protectionService, OneWayAntiDestroy plugin) {
        this.protectionService = protectionService;
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEnderChestOpen(PlayerInteractEvent event) {
        // Verifica se a proteção está habilitada
        if (!protectionService.isProtectionEnabled(DestructionType.ENDERCHEST)) {
            return;
        }

        // Verifica se é clique direito em bloco
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Block block = event.getClickedBlock();
        if (block == null || block.getType() != Material.ENDER_CHEST) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        // Verifica se o jogador está segurando um item protegido
        if (itemInHand != null && itemInHand.getType() != Material.AIR) {
            if (protectionService.isItemProtected(itemInHand.getType())) {
                event.setCancelled(true);
                String message = plugin.getLanguageManager().getMessage(
                    "protection.enderchest-blocked",
                    "{item}", itemInHand.getType().name()
                );
                player.sendMessage(message);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEnderChestClick(InventoryClickEvent event) {
        // Verifica se a proteção está habilitada
        if (!protectionService.isProtectionEnabled(DestructionType.ENDERCHEST)) {
            return;
        }

        // Verifica se é um inventário de enderchest
        if (event.getInventory().getType() != InventoryType.ENDER_CHEST) {
            return;
        }

        ItemStack currentItem = event.getCurrentItem();
        ItemStack cursorItem = event.getCursor();

        // Verifica se está clicando no slot do enderchest (tentando colocar)
        if (event.getClickedInventory() != null &&
            event.getClickedInventory().getType() == InventoryType.ENDER_CHEST) {

            // Se tem item no cursor, está tentando colocar
            if (cursorItem != null && cursorItem.getType() != Material.AIR) {
                if (protectionService.isItemProtected(cursorItem.getType())) {
                    event.setCancelled(true);

                    if (event.getWhoClicked() instanceof Player) {
                        Player player = (Player) event.getWhoClicked();
                        String message = plugin.getLanguageManager().getMessage(
                            "protection.enderchest-blocked",
                            "{item}", cursorItem.getType().name()
                        );
                        player.sendMessage(message);
                    }
                    return;
                }
            }
        }

        // Verifica shift-click (movendo item para o enderchest)
        if (event.isShiftClick()) {
            if (currentItem != null && currentItem.getType() != Material.AIR) {
                if (event.getClickedInventory() != null &&
                    event.getClickedInventory().getType() != InventoryType.ENDER_CHEST) {
                    // Tentando mover do inventário do jogador para o enderchest
                    if (protectionService.isItemProtected(currentItem.getType())) {
                        event.setCancelled(true);

                        if (event.getWhoClicked() instanceof Player) {
                            Player player = (Player) event.getWhoClicked();
                            String message = plugin.getLanguageManager().getMessage(
                                "protection.enderchest-blocked",
                                "{item}", currentItem.getType().name()
                            );
                            player.sendMessage(message);
                        }
                        return;
                    }
                }
            }
        }

        // Verifica número/hotbar keys
        if (event.getHotbarButton() != -1) {
            if (event.getClickedInventory() != null &&
                event.getClickedInventory().getType() == InventoryType.ENDER_CHEST) {

                Player player = (Player) event.getWhoClicked();
                ItemStack hotbarItem = player.getInventory().getItem(event.getHotbarButton());

                if (hotbarItem != null && hotbarItem.getType() != Material.AIR) {
                    if (protectionService.isItemProtected(hotbarItem.getType())) {
                        event.setCancelled(true);

                        String message = plugin.getLanguageManager().getMessage(
                            "protection.enderchest-blocked",
                            "{item}", hotbarItem.getType().name()
                        );
                        player.sendMessage(message);
                        return;
                    }
                }
            }
        }
    }
}
