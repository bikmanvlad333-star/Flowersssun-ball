package com.franix.flowersssunball.commands;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

/**
 * Обработчик команды /ball
 * @author Franix
 */
public class BallCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Проверка, что команду выполняет игрок
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Эту команду может использовать только игрок!");
            return true;
        }

        Player player = (Player) sender;

        // Проверка прав
        if (!player.hasPermission("flowersssun.ball.give")) {
            player.sendMessage(ChatColor.RED + "У вас нет прав для использования этой команды!");
            return true;
        }

        // Создание предмета мячика
        ItemStack ballItem = createBallItem();

        // Выдача предмета игроку
        player.getInventory().addItem(ballItem);
        player.sendMessage(ChatColor.GREEN + "Вы получили мячик Flowersssun!");

        return true;
    }

    /**
     * Создаёт предмет мячика с нужными метаданными
     * @return ItemStack мячика
     */
    public static ItemStack createBallItem() {
        ItemStack ballItem = new ItemStack(Material.SNOWBALL);
        ItemMeta meta = ballItem.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(ChatColor.YELLOW + "Мячик Flowersssun");
            meta.setLore(Arrays.asList(
                ChatColor.GRAY + "Нажмите ПКМ, чтобы поставить мяч",
                ChatColor.GRAY + "Ударьте мяч, чтобы пнуть его",
                ChatColor.GRAY + "Shift + ЛКМ, чтобы подобрать"
            ));
            ballItem.setItemMeta(meta);
        }

        return ballItem;
    }
}
