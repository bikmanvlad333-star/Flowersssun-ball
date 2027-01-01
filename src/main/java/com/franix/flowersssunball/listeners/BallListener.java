package com.franix.flowersssunball.listeners;

import com.franix.flowersssunball.commands.BallCommand;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

public class BallListener implements Listener {

    private final JavaPlugin plugin;

    public BallListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    private boolean isBallItem(ItemStack item) {
        if (item == null || item.getType() != Material.SNOWBALL) return false;
        if (!item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) return false;
        return item.getItemMeta().getDisplayName().equals(ChatColor.YELLOW + "Мячик Flowersssun");
    }

    private boolean isBallEntity(Entity entity) {
        return entity.hasMetadata("flowersssun_ball");
    }

    /**
     * Установка мяча (ПКМ с мячом в руке)
     */
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR &&
            event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if (!isBallItem(itemInHand)) return;

        event.setCancelled(true);

        if (itemInHand.getAmount() > 1) {
            itemInHand.setAmount(itemInHand.getAmount() - 1);
        } else {
            player.getInventory().setItemInMainHand(null);
        }

        Location spawnLoc = player.getEyeLocation()
            .add(player.getLocation().getDirection().multiply(2));

        ArmorStand ball = player.getWorld().spawn(spawnLoc, ArmorStand.class);

        ball.setVisible(false);
        ball.setGravity(true);
        ball.setInvulnerable(true);
        ball.setSmall(true);
        ball.setBasePlate(false);
        ball.setArms(false);
        ball.setCanPickupItems(false); // ← ВАЖНО: запретить подбор предметов
        ball.setCustomName(ChatColor.YELLOW + "Мячик");
        ball.setCustomNameVisible(false);

        ball.getEquipment().setHelmet(new ItemStack(Material.RED_WOOL));
        // Запрещаем дроп экипировки
        ball.getEquipment().setHelmetDropChance(0.0F);

        ball.setMetadata("flowersssun_ball", new FixedMetadataValue(plugin, true));

        player.sendMessage(ChatColor.GREEN + "Мяч установлен!");
    }

    /**
     * ЛКМ по мячу: без Shift = пинок, с Shift = подбор
     */
    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        Entity entity = event.getEntity();
        if (!isBallEntity(entity)) return;
        if (!(event.getDamager() instanceof Player)) return;

        event.setCancelled(true);

        Player player = (Player) event.getDamager();

        if (player.isSneaking()) {
            pickupBall(player, entity);
            return;
        }

        Vector direction = player.getLocation().getDirection().normalize();
        Vector velocity = direction.multiply(2.0);
        velocity.setY(0.8);
        entity.setVelocity(velocity);

        player.sendMessage(ChatColor.YELLOW + "Вы пнули мяч!");
    }

    /**
     * ПКМ по мячу с Shift = подбор
     */
    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Entity entity = event.getRightClicked();
        if (!isBallEntity(entity)) return;

        Player player = event.getPlayer();

        if (player.isSneaking()) {
            event.setCancelled(true);
            pickupBall(player, entity);
        }
    }

    /**
     * ⭐ БЛОКИРУЕМ дроп шерсти с нашего мяча
     * На случай, если Minecraft всё же попытается выкинуть экипировку
     */
    @EventHandler
    public void onEntityDropItem(EntityDropItemEvent event) {
        if (isBallEntity(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    /**
     * Подбор мяча в инвентарь
     */
    private void pickupBall(Player player, Entity entity) {
        // ⭐ Очищаем экипировку ПЕРЕД удалением — чтобы шерсть не дропнулась
        if (entity instanceof ArmorStand) {
            ArmorStand armorStand = (ArmorStand) entity;
            armorStand.getEquipment().clear();
        }

        entity.remove();

        ItemStack ballItem = BallCommand.createBallItem();
        player.getInventory().addItem(ballItem);
        player.sendMessage(ChatColor.GREEN + "Вы подобрали мяч!");
    }
}
