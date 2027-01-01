package com.franix.flowersssunball;

import com.franix.flowersssunball.commands.BallCommand;
import com.franix.flowersssunball.listeners.BallListener;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Основной класс плагина Flowersssun-ball
 * @author Franix
 * @version 1.21.11
 */
public class Main extends JavaPlugin {

    @Override
    public void onEnable() {
        // Регистрация команды /ball
        if (getCommand("ball") != null) {
            getCommand("ball").setExecutor(new BallCommand());
        }

        // Регистрация слушателя событий
        getServer().getPluginManager().registerEvents(new BallListener(this), this);

        getLogger().info("§a[Flowersssun-ball] Плагин успешно загружен!");
        getLogger().info("§7Автор: §eFranix §7| §7Версия: §e" + getDescription().getVersion());
    }

    @Override
    public void onDisable() {
        getLogger().info("§c[Flowersssun-ball] Плагин выключен!");
    }
}
