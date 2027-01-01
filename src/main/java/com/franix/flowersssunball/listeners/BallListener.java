package com.franix.flowersssunball.listeners;

import com.franix.flowersssunball.commands.BallCommand;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Slime;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

/**
 * Слушатель событий, связанных с мячиком
 * @author Franix
 */
public class BallListener implements Listener {

    private final JavaPlugin plugin;

    public BallListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Проверка, является ли предмет нашим мячиком
     */
    private boolean isBallItem(ItemStack item) {
        if (item == null || item.getType() != Material.SNOWBALL) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) {
            return false;
        }

        return meta.getDisplayName().equals(ChatColor.YELLOW + "Мячик Flowersssun");
    }

    /**
     * Проверка, является ли сущность нашим мячиком
     */
    private boolean isBallEntity(Entity entity) {
        if (!(entity instanceof Slime)) {
            return false;
        }

        Slime slime = (Slime) entity;
        return slime.getSize() == 1 && slime.hasMetadata("flowersssun_ball");
    }

    /**
     * Обработка ПКМ с мячиком в руке (установка мяча)
     */
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR &&
            event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if (!isBallItem(itemInHand)) {
            return;
        }

        // Отмена стандартного действия (чтобы снежок не летел)
        event.setCancelled(true);

        // Уменьшение количества предметов в руке
        if (itemInHand.getAmount() > 1) {
            itemInHand.setAmount(itemInHand.getAmount() - 1);
        } else {
            player.getInventory().setItemInMainHand(null);
        }

        // Спавн сущности мяча (маленький слайм)
        Location spawnLoc = player.getEyeLocation()
            .add(player.getLocation().getDirection().multiply(2));
        Slime ball = player.getWorld().spawn(spawnLoc, Slime.class);

        // Настройка слайма
        ball.setSize(1);
        ball.setAI(false);
        ball.setGravity(true);
        ball.setInvulnerable(true);
        ball.setSilent(true);
        ball.setCustomName(ChatColor.YELLOW + "Мячик");
        ball.setCustomNameVisible(false);
        ball.setCollidable(false);

        // Добавляем метаданные для идентификации
        ball.setMetadata("flowersssun_ball", new FixedMetadataValue(plugin, true));

        player.sendMessage(ChatColor.GREEN + "Мяч установлен!");
    }

    /**
     * Обработка удара по мячу (пинок)
     */
    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) {
            return;
        }

        Entity entity = event.getEntity();

        if (!isBallEntity(entity)) {
            return;
        }

        // Отменяем урон
        event.setCancelled(true);

        Player player = (Player) event.getDamager();
        Slime ball = (Slime) entity;

        // Вычисляем направление пинка (взгляд игрока)
        Vector direction = player.getLocation().getDirection().normalize();

        // Применяем импульс к мячу
        Vector velocity = direction.multiply(1.5);
        velocity.setY(0.5);

        ball.setVelocity(velocity);

        player.sendMessage(ChatColor.YELLOW + "Вы пнули мяч!");
    }

    /**
     * Обработка взаимодействия с мячом (подбор через Shift + ЛКМ)
     */
    @EventHandler
    public void onPlayerInteractAtEntity(PlayerInteractAtEntityEvent event) {
        Entity entity = event.getRightClicked();

        if (!isBallEntity(entity)) {
            return;
        }

        Player player = event.getPlayer();

        // Проверка: Shift + ЛКМ
        if (player.isSneaking()) {
            event.setCancelled(true);

            // Удаляем сущность мяча
            entity.remove();

            // Выдаем предмет мячика обратно в инвентарь
            ItemStack ballItem = BallCommand.createBallItem();
            player.getInventory().addItem(ballItem);

            player.sendMessage(ChatColor.GREEN + "Вы подобрали мяч!");
        }
    }
}
