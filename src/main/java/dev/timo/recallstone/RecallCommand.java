package dev.timo.recallstone;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Command executor for the /recall command
 */
public class RecallCommand implements CommandExecutor {
    
    private final RecallStonePlugin plugin;
    
    public RecallCommand(RecallStonePlugin plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Check if sender is a player
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Player required", NamedTextColor.RED));
            return true;
        }
        
        // Check permission
        if (!player.hasPermission("recallstone.use")) {
            player.sendMessage(Component.text("You don't have permission to use this command", NamedTextColor.RED));
            return true;
        }
        
        // Get held item
        ItemStack heldItem = player.getInventory().getItemInMainHand();
        
        // Check if holding a Recall Stone
        if (!RecallItem.isRecall(heldItem)) {
            player.sendMessage(Component.text("Hold a Recall Stone to see its binding information", NamedTextColor.YELLOW));
            showHelp(player);
            return true;
        }
        
        // Check if bound
        Location boundLocation = RecallItem.getBoundLocation(heldItem);
        if (boundLocation == null) {
            player.sendMessage(Component.text("This Recall Stone is not bound", NamedTextColor.RED));
            player.sendMessage(Component.text("Right click while holding it to bind to your current location", NamedTextColor.GRAY));
            return true;
        }
        
        // Show binding information
        showBindingInfo(player, boundLocation);
        return true;
    }
    
    /**
     * Shows binding information for a bound Recall Stone
     */
    private void showBindingInfo(Player player, Location location) {
        String worldName = location.getWorld().getName();
        int x = (int) Math.floor(location.getX());
        int y = (int) Math.floor(location.getY());
        int z = (int) Math.floor(location.getZ());
        
        player.sendMessage(Component.text("Recall Stone Binding Information:", NamedTextColor.AQUA));
        player.sendMessage(Component.text("World: " + worldName, NamedTextColor.WHITE));
        player.sendMessage(Component.text("Coordinates: x " + x + " y " + y + " z " + z, NamedTextColor.WHITE));
        player.sendMessage(Component.text("Right click to teleport to this location", NamedTextColor.GRAY));
    }
    
    /**
     * Shows help information for the recall command
     */
    private void showHelp(Player player) {
        player.sendMessage(Component.text("=== Recall Stone Help ===", NamedTextColor.AQUA));
        player.sendMessage(Component.text("• Craft with: Ender Pearl + Echo Shard + Lodestone", NamedTextColor.WHITE));
        player.sendMessage(Component.text("• Right click unbound stone to bind to your location", NamedTextColor.WHITE));
        player.sendMessage(Component.text("• Right click bound stone to teleport back", NamedTextColor.WHITE));
        player.sendMessage(Component.text("• Use /recall while holding a stone to see binding info", NamedTextColor.WHITE));
    }
}
