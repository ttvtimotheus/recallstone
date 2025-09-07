package dev.timo.recallstone;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Event listener for handling Recall Stone interactions
 */
public class RecallListener implements Listener {
    
    private final RecallStonePlugin plugin;
    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private final Map<UUID, WarmupTask> warmups = new HashMap<>();
    
    public RecallListener(RecallStonePlugin plugin) {
        this.plugin = plugin;
    }
    
    /**
     * Handles player interaction with Recall Stones
     */
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        // Only handle main hand interactions
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        
        // Check if item is a Recall Stone
        if (!RecallItem.isRecall(item)) {
            return;
        }
        
        event.setCancelled(true);
        
        // Check if item is bound
        if (!RecallItem.isBound(item)) {
            bindRecallStone(player, item);
            return;
        }
        
        // Check cooldown
        if (isOnCooldown(player)) {
            long remainingSeconds = getCooldownRemaining(player);
            sendCoolingMessage(player, remainingSeconds);
            return;
        }
        
        // Start warmup
        startWarmup(player, item);
    }
    
    /**
     * Handles entity damage to cancel warmup if configured
     */
    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        
        FileConfiguration config = plugin.getConfig();
        if (!config.getBoolean("cancel-on-damage", true)) {
            return;
        }
        
        WarmupTask warmup = warmups.get(player.getUniqueId());
        if (warmup != null) {
            cancelWarmup(player, "canceled");
        }
    }
    
    /**
     * Binds a Recall Stone to the player's current location
     */
    private void bindRecallStone(Player player, ItemStack item) {
        Location location = player.getLocation();
        RecallItem.bind(item, location);
        
        // Send bound message
        FileConfiguration config = plugin.getConfig();
        String message = config.getString("messages.bound", "<green>Recall Stone bound to %world% x %x% y %y% z %z%");
        message = message.replace("%world%", location.getWorld().getName())
                        .replace("%x%", String.valueOf((int) Math.floor(location.getX())))
                        .replace("%y%", String.valueOf((int) Math.floor(location.getY())))
                        .replace("%z%", String.valueOf((int) Math.floor(location.getZ())));
        
        player.sendMessage(plugin.parseMessage(message));
        player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1.0f, 1.0f);
    }
    
    /**
     * Starts the warmup countdown for teleportation
     */
    private void startWarmup(Player player, ItemStack item) {
        Location target = RecallItem.getBoundLocation(item);
        if (target == null) {
            return;
        }
        
        FileConfiguration config = plugin.getConfig();
        int warmupSeconds = config.getInt("warmup-seconds", 3);
        
        WarmupTask task = new WarmupTask(player, item, target, warmupSeconds);
        warmups.put(player.getUniqueId(), task);
        task.runTaskTimer(plugin, 0, 20); // Run every second (20 ticks)
    }
    
    /**
     * Cancels an active warmup
     */
    private void cancelWarmup(Player player, String messageKey) {
        WarmupTask task = warmups.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
            
            FileConfiguration config = plugin.getConfig();
            String message = config.getString("messages." + messageKey, "<red>Canceled");
            player.sendMessage(plugin.parseMessage(message));
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
        }
    }
    
    /**
     * Checks if a player is on cooldown
     */
    private boolean isOnCooldown(Player player) {
        Long cooldownEnd = cooldowns.get(player.getUniqueId());
        return cooldownEnd != null && System.currentTimeMillis() < cooldownEnd;
    }
    
    /**
     * Gets remaining cooldown time in seconds
     */
    private long getCooldownRemaining(Player player) {
        Long cooldownEnd = cooldowns.get(player.getUniqueId());
        if (cooldownEnd == null) return 0;
        return Math.max(0, (cooldownEnd - System.currentTimeMillis()) / 1000);
    }
    
    /**
     * Sends cooling message to player
     */
    private void sendCoolingMessage(Player player, long seconds) {
        FileConfiguration config = plugin.getConfig();
        String message = config.getString("messages.cooling", "<red>Cooldown %seconds%s remaining");
        message = message.replace("%seconds%", String.valueOf(seconds));
        
        player.sendMessage(plugin.parseMessage(message));
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
    }
    
    /**
     * Sets cooldown for a player
     */
    private void setCooldown(Player player) {
        FileConfiguration config = plugin.getConfig();
        int cooldownSeconds = config.getInt("cooldown-seconds", 120);
        cooldowns.put(player.getUniqueId(), System.currentTimeMillis() + (cooldownSeconds * 1000L));
    }
    
    /**
     * Draws a particle ring around a location
     */
    private void drawParticleRing(Location center, Particle particle, double radius, int points) {
        World world = center.getWorld();
        if (world == null) return;
        
        for (int i = 0; i < points; i++) {
            double angle = 2 * Math.PI * i / points;
            double x = center.getX() + radius * Math.cos(angle);
            double z = center.getZ() + radius * Math.sin(angle);
            Location particleLocation = new Location(world, x, center.getY() + 1, z);
            world.spawnParticle(particle, particleLocation, 1, 0, 0, 0, 0);
        }
    }
    
    /**
     * Draws a spiral particle effect around a location
     */
    private void drawParticleSpiral(Location center, Particle particle, double radius, int points, double height) {
        World world = center.getWorld();
        if (world == null) return;
        
        for (int i = 0; i < points; i++) {
            double angle = 4 * Math.PI * i / points; // Two full rotations
            double currentRadius = radius * (1.0 - (double) i / points); // Shrinking radius
            double currentHeight = height * i / points; // Rising height
            
            double x = center.getX() + currentRadius * Math.cos(angle);
            double z = center.getZ() + currentRadius * Math.sin(angle);
            double y = center.getY() + currentHeight;
            
            Location particleLocation = new Location(world, x, y, z);
            world.spawnParticle(particle, particleLocation, 1, 0, 0, 0, 0);
        }
    }
    
    /**
     * Creates a dramatic teleportation portal effect
     */
    private void createPortalEffect(Location location, boolean isDestination) {
        World world = location.getWorld();
        if (world == null) return;
        
        // Main portal ring
        for (int i = 0; i < 32; i++) {
            double angle = 2 * Math.PI * i / 32;
            double radius = 2.5;
            double x = location.getX() + radius * Math.cos(angle);
            double z = location.getZ() + radius * Math.sin(angle);
            
            Location particleLocation = new Location(world, x, location.getY() + 1, z);
            world.spawnParticle(Particle.PORTAL, particleLocation, 3, 0.1, 0.1, 0.1, 0.5);
        }
        
        // Inner swirling effect
        for (int i = 0; i < 20; i++) {
            double angle = System.currentTimeMillis() / 100.0 + i * 0.3;
            double radius = 1.0 + Math.sin(angle) * 0.5;
            double x = location.getX() + radius * Math.cos(angle);
            double z = location.getZ() + radius * Math.sin(angle);
            double y = location.getY() + 0.5 + Math.sin(angle * 2) * 0.5;
            
            Location particleLocation = new Location(world, x, y, z);
            if (isDestination) {
                world.spawnParticle(Particle.ENCHANT, particleLocation, 2, 0.1, 0.1, 0.1, 0.1);
            } else {
                world.spawnParticle(Particle.DRAGON_BREATH, particleLocation, 1, 0.1, 0.1, 0.1, 0.1);
            }
        }
        
        // Vertical energy beam
        for (double y = 0; y < 4; y += 0.3) {
            Location beamLocation = location.clone().add(0, y, 0);
            world.spawnParticle(Particle.END_ROD, beamLocation, 1, 0.1, 0, 0.1, 0);
        }
    }
    
    /**
     * Shows a compass effect pointing to the bound location
     */
    private void showCompassEffect(Player player, Location target) {
        Location playerLoc = player.getLocation();
        Vector direction = target.toVector().subtract(playerLoc.toVector()).normalize();
        
        // Create particles in a line pointing towards target
        for (int i = 1; i <= 5; i++) {
            Location particleLocation = playerLoc.clone().add(direction.clone().multiply(i * 0.5)).add(0, 2, 0);
            player.getWorld().spawnParticle(Particle.VILLAGER_HAPPY, particleLocation, 1, 0, 0, 0, 0);
        }
        
        // Distance indicator
        double distance = playerLoc.distance(target);
        String distanceColor = distance > 1000 ? "<red>" : distance > 500 ? "<yellow>" : "<green>";
        Component message = player.getServer().getPlugin("RecallStone") != null ? 
            ((RecallStonePlugin) player.getServer().getPlugin("RecallStone")).parseMessage(
                distanceColor + "→ " + Math.round(distance) + "m away") :
            Component.text("→ " + Math.round(distance) + "m away");
        player.sendActionBar(message);
    }
    
    /**
     * Creates pulsing glow effect around bound stones
     */
    private void createGlowEffect(Player player) {
        Location loc = player.getLocation().add(0, 1, 0);
        double pulse = Math.sin(System.currentTimeMillis() / 500.0) * 0.5 + 1.0;
        
        for (int i = 0; i < 8; i++) {
            double angle = 2 * Math.PI * i / 8;
            double radius = 0.8 * pulse;
            double x = loc.getX() + radius * Math.cos(angle);
            double z = loc.getZ() + radius * Math.sin(angle);
            
            Location particleLocation = new Location(loc.getWorld(), x, loc.getY(), z);
            loc.getWorld().spawnParticle(Particle.ENCHANT, particleLocation, 1, 0, 0, 0, 0);
        }
    }
    
    /**
     * Cancels all active warmups (used when plugin disables)
     */
    public void cancelAllWarmups() {
        for (WarmupTask task : warmups.values()) {
            task.cancel();
        }
        warmups.clear();
    }
    
    /**
     * Task for handling warmup countdown and teleportation
     */
    private class WarmupTask extends BukkitRunnable {
        
        private final Player player;
        private final ItemStack item;
        private final Location target;
        private int remainingSeconds;
        
        public WarmupTask(Player player, ItemStack item, Location target, int seconds) {
            this.player = player;
            this.item = item;
            this.target = target;
            this.remainingSeconds = seconds;
        }
        
        @Override
        public void run() {
            if (!player.isOnline()) {
                cancel();
                warmups.remove(player.getUniqueId());
                return;
            }
            
            if (remainingSeconds <= 0) {
                // Warmup complete, teleport
                teleportPlayer();
                cancel();
                warmups.remove(player.getUniqueId());
                return;
            }
            
            // Show warmup progress
            showWarmupProgress();
            remainingSeconds--;
        }
        
        private void showWarmupProgress() {
            FileConfiguration config = plugin.getConfig();
            
            // Action bar message
            String warmupMessage = config.getString("messages.warmup", "<gray>Charging %seconds%s");
            warmupMessage = warmupMessage.replace("%seconds%", String.valueOf(remainingSeconds));
            player.sendActionBar(plugin.parseMessage(warmupMessage));
            
            // Title
            String titleText = config.getString("titles.warmup", "Recall charging");
            Component title = plugin.parseMessage(titleText);
            Component subtitle = Component.text(remainingSeconds + "s");
            
            Title titleObj = Title.title(title, subtitle, 
                Title.Times.times(Duration.ofMillis(250), Duration.ofSeconds(1), Duration.ofMillis(250)));
            player.showTitle(titleObj);
            
            // Enhanced particle effects based on remaining time
            double intensity = (double) (plugin.getConfig().getInt("warmup-seconds", 3) - remainingSeconds + 1) / 3.0;
            
            // Spiral effect getting more intense
            drawParticleSpiral(player.getLocation(), Particle.END_ROD, 2.0 * intensity, 20, 3.0);
            
            // Ring effect
            drawParticleRing(player.getLocation(), Particle.ENCHANT, 1.5, 16);
            
            // Compass pointing to target
            showCompassEffect(player, target);
            
            // Sound with increasing pitch
            player.playSound(player.getLocation(), Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, 
                0.5f, 1.0f + (intensity * 0.5f));
            
            // Extra dramatic effect for final second
            if (remainingSeconds == 1) {
                createPortalEffect(player.getLocation(), false);
                player.playSound(player.getLocation(), Sound.BLOCK_PORTAL_AMBIENT, 1.0f, 2.0f);
            }
        }
        
        private void teleportPlayer() {
            // Pre-teleport portal effect
            createPortalEffect(player.getLocation(), false);
            
            // Teleport asynchronously
            player.teleportAsync(target).thenRun(() -> {
                // Handle post-teleport effects on main thread
                Bukkit.getScheduler().runTask(plugin, () -> {
                    handlePostTeleport();
                });
            });
        }
        
        private void handlePostTeleport() {
            FileConfiguration config = plugin.getConfig();
            
            // Dramatic arrival effect
            createPortalEffect(player.getLocation(), true);
            
            // Show teleported title
            String titleText = config.getString("titles.teleported", "Recall");
            Component title = plugin.parseMessage(titleText);
            
            Title titleObj = Title.title(title, Component.empty(),
                Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(2), Duration.ofMillis(500)));
            player.showTitle(titleObj);
            
            // Send teleported message
            String message = config.getString("messages.teleported", "<green>Recalled");
            player.sendMessage(plugin.parseMessage(message));
            
            // Enhanced sound and particle effects
            player.playSound(player.getLocation(), Sound.ITEM_CHORUS_FRUIT_TELEPORT, 1.0f, 1.0f);
            player.playSound(player.getLocation(), Sound.BLOCK_PORTAL_TRAVEL, 0.5f, 1.5f);
            
            // Multi-layered particle effects
            drawParticleRing(player.getLocation(), Particle.DRAGON_BREATH, 2.5, 20);
            drawParticleSpiral(player.getLocation(), Particle.ENCHANT, 3.0, 30, 2.0);
            
            // Explosion of particles
            player.getWorld().spawnParticle(Particle.FIREWORK, player.getLocation().add(0, 1, 0), 
                20, 1, 1, 1, 0.1);
            
            // Handle consumption
            if (config.getBoolean("consume-on-use", false)) {
                int amount = item.getAmount();
                if (amount <= 1) {
                    player.getInventory().setItemInMainHand(null);
                } else {
                    item.setAmount(amount - 1);
                }
            }
            
            // Set cooldown
            setCooldown(player);
        }
    }
}
