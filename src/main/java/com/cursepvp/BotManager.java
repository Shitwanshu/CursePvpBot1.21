package com.cursepvp;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.enchantments.Enchantment;

import java.util.*;

public class BotManager implements Listener {
    
    private final CursePvpBot plugin;
    private final Map<UUID, PvPBot> activeBots;
    private final Random random;
    
    public BotManager(CursePvpBot plugin) {
        this.plugin = plugin;
        this.activeBots = new HashMap<>();
        this.random = new Random();
    }
    
    public void summonBot(Location location, Player summoner) {
        // Create zombie as bot (can be changed to other mob types)
        Zombie bot = (Zombie) location.getWorld().spawnEntity(location, EntityType.ZOMBIE);
        
        // Configure the bot
        setupBot(bot, summoner);
        
        // Create PvPBot wrapper
        PvPBot pvpBot = new PvPBot(bot, summoner, location);
        activeBots.put(bot.getUniqueId(), pvpBot);
        
        // Start bot AI
        startBotAI(pvpBot);
    }
    
    private void setupBot(Zombie bot, Player summoner) {
        // Set custom name
        bot.setCustomName("§c§lCursePvpBot");
        bot.setCustomNameVisible(true);
        
        // Set health and attributes
        if (bot.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH) != null) {
            bot.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).setBaseValue(40.0);
            bot.setHealth(40.0);
        }
        if (bot.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MOVEMENT_SPEED) != null) {
            bot.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MOVEMENT_SPEED).setBaseValue(0.3);
        }
        
        // Equip the bot with armor and weapons
        equipBot(bot);
        
        // Make bot not burn in daylight
        bot.setShouldBurnInDay(false);
        
        // Set bot to be persistent
        bot.setPersistent(true);
        bot.setRemoveWhenFarAway(false);
    }
    
    private void equipBot(Zombie bot) {
        // Create totem of undying for both hands
        ItemStack totem = new ItemStack(Material.TOTEM_OF_UNDYING);
        ItemMeta totemMeta = totem.getItemMeta();
        totemMeta.setDisplayName("§6§lInfinite Totem");
        totemMeta.setLore(Arrays.asList("§7This totem never runs out!"));
        totem.setItemMeta(totemMeta);
        
        // Set equipment
        bot.getEquipment().setItemInMainHand(totem);
        bot.getEquipment().setItemInOffHand(totem);
        
        // Give bot full netherite armor with enchantments
        ItemStack helmet = new ItemStack(Material.NETHERITE_HELMET);
        ItemStack chestplate = new ItemStack(Material.NETHERITE_CHESTPLATE);
        ItemStack leggings = new ItemStack(Material.NETHERITE_LEGGINGS);
        ItemStack boots = new ItemStack(Material.NETHERITE_BOOTS);
        
        // Add enchantments to armor - compatible with both old and new versions
        addSafeEnchantment(helmet, "PROTECTION", 4);
        addSafeEnchantment(helmet, "UNBREAKING", 3);
        
        addSafeEnchantment(chestplate, "PROTECTION", 4);
        addSafeEnchantment(chestplate, "UNBREAKING", 3);
        
        addSafeEnchantment(leggings, "PROTECTION", 4);
        addSafeEnchantment(leggings, "UNBREAKING", 3);
        
        addSafeEnchantment(boots, "PROTECTION", 4);
        addSafeEnchantment(boots, "UNBREAKING", 3);
        addSafeEnchantment(boots, "FEATHER_FALLING", 4);
        
        bot.getEquipment().setHelmet(helmet);
        bot.getEquipment().setChestplate(chestplate);
        bot.getEquipment().setLeggings(leggings);
        bot.getEquipment().setBoots(boots);
        
        // Prevent equipment from dropping
        bot.getEquipment().setHelmetDropChance(0.0f);
        bot.getEquipment().setChestplateDropChance(0.0f);
        bot.getEquipment().setLeggingsDropChance(0.0f);
        bot.getEquipment().setBootsDropChance(0.0f);
        bot.getEquipment().setItemInMainHandDropChance(0.0f);
        bot.getEquipment().setItemInOffHandDropChance(0.0f);
    }
    
    private void startBotAI(PvPBot pvpBot) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (pvpBot.getBot().isDead() || !pvpBot.getBot().isValid()) {
                    activeBots.remove(pvpBot.getBot().getUniqueId());
                    this.cancel();
                    return;
                }
                
                // Bot AI logic
                runBotAI(pvpBot);
                
                // Check if players are too far away
                checkPlayersDistance(pvpBot);
            }
        }.runTaskTimer(plugin, 0L, 10L); // Run every 0.5 seconds
    }
    
    private void runBotAI(PvPBot pvpBot) {
        Zombie bot = pvpBot.getBot();
        Location botLocation = bot.getLocation();
        
        // Find nearby players to target
        Player target = findNearestPlayer(botLocation, 20.0);
        
        if (target != null) {
            // Set target
            bot.setTarget(target);
            
            // Random chance to use abilities
            if (random.nextDouble() < 0.1) { // 10% chance every 0.5 seconds
                useBotAbility(pvpBot, target);
            }
            
            // Shield logic - raise shield when being attacked
            if (pvpBot.isBeingAttacked()) {
                giveShieldToBot(bot);
            }
        }
        
        // Apply slow falling effect occasionally
        if (random.nextDouble() < 0.05) { // 5% chance
            bot.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 100, 0));
        }
    }
    
    private Player findNearestPlayer(Location location, double range) {
        Player nearest = null;
        double nearestDistance = range;
        
        for (Player player : location.getWorld().getPlayers()) {
            if (player.getGameMode() == org.bukkit.GameMode.CREATIVE || 
                player.getGameMode() == org.bukkit.GameMode.SPECTATOR) {
                continue;
            }
            
            double distance = player.getLocation().distance(location);
            if (distance < nearestDistance) {
                nearest = player;
                nearestDistance = distance;
            }
        }
        
        return nearest;
    }
    
    private void useBotAbility(PvPBot pvpBot, Player target) {
        Zombie bot = pvpBot.getBot();
        
        // Random ability selection
        int ability = random.nextInt(3);
        
        switch (ability) {
            case 0:
                // Regeneration
                bot.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 60, 1));
                break;
            case 1:
                // Speed boost
                bot.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 1));
                break;
            case 2:
                // Strength boost
                bot.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 40, 0));
                break;
        }
    }
    
    private void giveShieldToBot(Zombie bot) {
        ItemStack shield = new ItemStack(Material.SHIELD);
        bot.getEquipment().setItemInOffHand(shield);
        
        // Remove shield after a short time
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!bot.isDead() && bot.isValid()) {
                    ItemStack totem = new ItemStack(Material.TOTEM_OF_UNDYING);
                    bot.getEquipment().setItemInOffHand(totem);
                }
            }
        }.runTaskLater(plugin, 60L); // 3 seconds
    }
    
    private void checkPlayersDistance(PvPBot pvpBot) {
        Location botLocation = pvpBot.getBot().getLocation();
        Player summoner = pvpBot.getSummoner();
        
        // Check if summoner is still online and nearby
        if (summoner == null || !summoner.isOnline()) {
            removeBot(pvpBot.getBot().getUniqueId());
            return;
        }
        
        double distance = summoner.getLocation().distance(botLocation);
        if (distance > 50.0) { // Remove bot if summoner is more than 50 blocks away
            summoner.sendMessage("§cCursePvpBot disappeared because you went too far away!");
            removeBot(pvpBot.getBot().getUniqueId());
        }
    }
    
    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Zombie)) return;
        
        Zombie bot = (Zombie) event.getEntity();
        if (!activeBots.containsKey(bot.getUniqueId())) return;
        
        PvPBot pvpBot = activeBots.get(bot.getUniqueId());
        pvpBot.setBeingAttacked(true);
        
        // Reset attack status after a short time
        new BukkitRunnable() {
            @Override
            public void run() {
                pvpBot.setBeingAttacked(false);
            }
        }.runTaskLater(plugin, 40L); // 2 seconds
        
        // Totem effect - prevent death
        if (bot.getHealth() - event.getFinalDamage() <= 0) {
            event.setDamage(0);
            bot.setHealth(bot.getMaxHealth());
            
            // Totem effects
            bot.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 900, 1));
            bot.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 100, 1));
            
            // Play totem effect
            bot.getWorld().spawnParticle(org.bukkit.Particle.TOTEM, bot.getLocation(), 30);
        }
    }
    
    public boolean shouldCloseGUI(Player player) {
        // Find nearest bot to the player
        double minDistance = Double.MAX_VALUE;
        
        for (PvPBot pvpBot : activeBots.values()) {
            if (pvpBot.getBot().isDead() || !pvpBot.getBot().isValid()) continue;
            
            double distance = player.getLocation().distance(pvpBot.getBot().getLocation());
            if (distance < minDistance) {
                minDistance = distance;
            }
        }
        
        return minDistance > 25.0; // Close GUI if more than 25 blocks away from nearest bot
    }
    
    public void removeBot(UUID botId) {
        PvPBot pvpBot = activeBots.remove(botId);
        if (pvpBot != null && pvpBot.getBot().isValid()) {
            pvpBot.getBot().remove();
        }
    }
    
    public void removeAllBots() {
        for (PvPBot pvpBot : activeBots.values()) {
            if (pvpBot.getBot().isValid()) {
                pvpBot.getBot().remove();
            }
        }
        activeBots.clear();
    }
    
    // Inner class to represent a PvP bot
    private static class PvPBot {
        private final Zombie bot;
        private final Player summoner;
        private final Location spawnLocation;
        private boolean beingAttacked = false;
        
        public PvPBot(Zombie bot, Player summoner, Location spawnLocation) {
            this.bot = bot;
            this.summoner = summoner;
            this.spawnLocation = spawnLocation.clone();
        }
        
        public Zombie getBot() { return bot; }
        public Player getSummoner() { return summoner; }
        public Location getSpawnLocation() { return spawnLocation; }
        public boolean isBeingAttacked() { return beingAttacked; }
        public void setBeingAttacked(boolean beingAttacked) { this.beingAttacked = beingAttacked; }
    }
    
    // Helper method for safe enchantment handling across versions
    private void addSafeEnchantment(ItemStack item, String enchantmentName, int level) {
        Enchantment enchantment = null;
        
        // Try new naming first (1.21+), then fall back to legacy names
        switch (enchantmentName.toUpperCase()) {
            case "PROTECTION":
                enchantment = Enchantment.getByKey(org.bukkit.NamespacedKey.minecraft("protection"));
                if (enchantment == null) enchantment = Enchantment.PROTECTION_ENVIRONMENTAL;
                break;
            case "UNBREAKING":
                enchantment = Enchantment.getByKey(org.bukkit.NamespacedKey.minecraft("unbreaking"));
                if (enchantment == null) enchantment = Enchantment.DURABILITY;
                break;
            case "FEATHER_FALLING":
                enchantment = Enchantment.getByKey(org.bukkit.NamespacedKey.minecraft("feather_falling"));
                if (enchantment == null) enchantment = Enchantment.PROTECTION_FALL;
                break;
        }
        
        if (enchantment != null) {
            item.addUnsafeEnchantment(enchantment, level);
        }
    }
}
