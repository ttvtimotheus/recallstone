package dev.timo.recallstone;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Arrays;

/**
 * Utility class for creating and managing Recall Stone items
 */
public class RecallItem {
    
    // Persistent Data Container keys
    public static final NamespacedKey MARKER_KEY = new NamespacedKey("recallstone", "marker");
    public static final NamespacedKey WORLD_KEY = new NamespacedKey("recallstone", "world");
    public static final NamespacedKey X_KEY = new NamespacedKey("recallstone", "x");
    public static final NamespacedKey Y_KEY = new NamespacedKey("recallstone", "y");
    public static final NamespacedKey Z_KEY = new NamespacedKey("recallstone", "z");
    
    /**
     * Creates a blank unbound Recall Stone item
     * @return The blank Recall Stone ItemStack
     */
    public static ItemStack createBlank() {
        ItemStack item = new ItemStack(Material.ENDER_EYE);
        ItemMeta meta = item.getItemMeta();
        
        // Set display name
        meta.displayName(Component.text("Recall Stone", NamedTextColor.AQUA));
        
        // Set lore
        meta.lore(Arrays.asList(
            Component.text("Right click binds to your position", NamedTextColor.GRAY),
            Component.text("Not bound", NamedTextColor.RED)
        ));
        
        // Add marker to PersistentDataContainer
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(MARKER_KEY, PersistentDataType.BYTE, (byte) 1);
        
        item.setItemMeta(meta);
        return item;
    }
    
    /**
     * Checks if an ItemStack is a Recall Stone
     * @param item The item to check
     * @return True if the item is a Recall Stone
     */
    public static boolean isRecall(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        
        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        return pdc.has(MARKER_KEY, PersistentDataType.BYTE);
    }
    
    /**
     * Binds a Recall Stone to a location
     * @param item The Recall Stone item
     * @param location The location to bind to
     */
    public static void bind(ItemStack item, Location location) {
        if (!isRecall(item)) {
            return;
        }
        
        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        
        // Store location data
        pdc.set(WORLD_KEY, PersistentDataType.STRING, location.getWorld().getName());
        pdc.set(X_KEY, PersistentDataType.DOUBLE, location.getX());
        pdc.set(Y_KEY, PersistentDataType.DOUBLE, location.getY());
        pdc.set(Z_KEY, PersistentDataType.DOUBLE, location.getZ());
        
        // Update lore to show bound location
        World world = location.getWorld();
        int x = (int) Math.floor(location.getX());
        int y = (int) Math.floor(location.getY());
        int z = (int) Math.floor(location.getZ());
        
        meta.lore(Arrays.asList(
            Component.text("Right click binds to your position", NamedTextColor.GRAY),
            Component.text("Bound to " + world.getName() + " x " + x + " y " + y + " z " + z, NamedTextColor.GREEN)
        ));
        
        item.setItemMeta(meta);
    }
    
    /**
     * Gets the bound location from a Recall Stone
     * @param item The Recall Stone item
     * @return The bound Location, or null if unbound or invalid
     */
    public static Location getBoundLocation(ItemStack item) {
        if (!isRecall(item)) {
            return null;
        }
        
        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        
        if (!pdc.has(WORLD_KEY, PersistentDataType.STRING)) {
            return null;
        }
        
        String worldName = pdc.get(WORLD_KEY, PersistentDataType.STRING);
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            return null;
        }
        
        double x = pdc.get(X_KEY, PersistentDataType.DOUBLE);
        double y = pdc.get(Y_KEY, PersistentDataType.DOUBLE);
        double z = pdc.get(Z_KEY, PersistentDataType.DOUBLE);
        
        return new Location(world, x, y, z);
    }
    
    /**
     * Checks if a Recall Stone is bound to a location
     * @param item The Recall Stone item
     * @return True if the item is bound
     */
    public static boolean isBound(ItemStack item) {
        return getBoundLocation(item) != null;
    }
    
    /**
     * Registers the crafting recipe for the Recall Stone
     * @param plugin The plugin instance
     */
    public static void addRecipe(RecallStonePlugin plugin) {
        NamespacedKey key = new NamespacedKey(plugin, "recall_stone");
        ShapedRecipe recipe = new ShapedRecipe(key, createBlank());
        
        // Set the recipe pattern: PEP / ESE / PEP
        // P = Ender Pearl, E = Echo Shard, S = Lodestone
        recipe.shape("PEP", "ESE", "PEP");
        recipe.setIngredient('P', Material.ENDER_PEARL);
        recipe.setIngredient('E', Material.ECHO_SHARD);
        recipe.setIngredient('S', Material.LODESTONE);
        
        Bukkit.addRecipe(recipe);
    }
}
