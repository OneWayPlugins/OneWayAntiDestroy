package net.onewaycraft.oneWayAntiDestroy.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Utilit\u00e1rio para executar tarefas de forma compat\u00edvel com Folia.
 * No Folia, cada regi\u00e3o/entidade tem seu pr\u00f3prio thread, ent\u00e3o devemos usar
 * os schedulers regionais ao inv\u00e9s do scheduler global.
 */
public class SchedulerUtil {
    
    /**
     * Executa uma tarefa na pr\u00f3xima tick do scheduler da entidade.
     * Compat\u00edvel com Folia - usa o scheduler regional da entidade.
     * 
     * @param plugin Plugin instance
     * @param entity Entidade para executar a tarefa
     * @param task Tarefa a ser executada
     */
    public static void runEntityTask(JavaPlugin plugin, Entity entity, Runnable task) {
        if (isFolia()) {
            // Folia: usa o scheduler da entidade
            entity.getScheduler().run(plugin, (scheduledTask) -> task.run(), null);
        } else {
            // Bukkit/Spigot/Paper: usa o scheduler global
            Bukkit.getScheduler().runTask(plugin, task);
        }
    }
    
    /**
     * Executa uma tarefa com delay na pr\u00f3xima tick do scheduler da entidade.
     * 
     * @param plugin Plugin instance
     * @param entity Entidade para executar a tarefa
     * @param task Tarefa a ser executada
     * @param delayTicks Delay em ticks
     */
    public static void runEntityTaskLater(JavaPlugin plugin, Entity entity, Runnable task, long delayTicks) {
        if (isFolia()) {
            // Folia: usa o scheduler da entidade com delay
            entity.getScheduler().runDelayed(plugin, (scheduledTask) -> task.run(), null, delayTicks);
        } else {
            // Bukkit/Spigot/Paper: usa o scheduler global com delay
            Bukkit.getScheduler().runTaskLater(plugin, task, delayTicks);
        }
    }
    
    /**
     * Executa uma tarefa no scheduler da regi\u00e3o da localiza\u00e7\u00e3o.
     * 
     * @param plugin Plugin instance
     * @param location Localiza\u00e7\u00e3o para executar a tarefa
     * @param task Tarefa a ser executada
     */
    public static void runLocationTask(JavaPlugin plugin, Location location, Runnable task) {
        if (isFolia()) {
            // Folia: usa o scheduler da regi\u00e3o
            Bukkit.getRegionScheduler().run(plugin, location, (scheduledTask) -> task.run());
        } else {
            // Bukkit/Spigot/Paper: usa o scheduler global
            Bukkit.getScheduler().runTask(plugin, task);
        }
    }
    
    /**
     * Executa uma tarefa ass\u00edncrona (global).
     * Funciona igual em Folia e Bukkit.
     * 
     * @param plugin Plugin instance
     * @param task Tarefa a ser executada
     */
    public static void runAsync(JavaPlugin plugin, Runnable task) {
        if (isFolia()) {
            // Folia: usa o scheduler ass\u00edncrono global
            Bukkit.getAsyncScheduler().runNow(plugin, (scheduledTask) -> task.run());
        } else {
            // Bukkit/Spigot/Paper: usa o scheduler ass\u00edncrono
            Bukkit.getScheduler().runTaskAsynchronously(plugin, task);
        }
    }
    
    /**
     * Verifica se o servidor est\u00e1 rodando Folia.
     * 
     * @return true se for Folia, false caso contr\u00e1rio
     */
    private static boolean isFolia() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
