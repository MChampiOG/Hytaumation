package org.example.docs.coreconcepts;

// Example from: hytale-docs/content/core-concepts/assets.en.md
// This file tests that ALL assets documentation examples compile correctly

import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.logger.HytaleLogger;
import java.util.logging.Level;

/**
 * Tests ALL assets.en.md documentation examples
 */
public class AssetsExample {

    // ============================================
    // From "Working with Items" section (lines 27-37)
    // ============================================
    public void getItemExample(HytaleLogger logger) {
        // Get an item by identifier
        Item sword = Item.getAssetMap().getAsset("hytale:iron_sword");

        // Check if item exists
        if (sword != null) {
            logger.at(Level.INFO).log("Found item: " + sword.getId());
        }
    }

    // ============================================
    // From "Creating ItemStacks" section (lines 41-54)
    // ============================================
    public void createItemStackExample() {
        // Create an ItemStack with quantity
        ItemStack stack = new ItemStack("hytale:iron_sword", 5);

        // Or with just the item ID (quantity defaults to 1)
        ItemStack singleItem = new ItemStack("hytale:iron_sword");

        // Access properties
        String itemId = stack.getItemId();
        int quantity = stack.getQuantity();
    }

    // ============================================
    // From "Getting a BlockType" section (lines 60-63)
    // ============================================
    public void getBlockTypeExample() {
        BlockType stone = BlockType.getAssetMap().getAsset("hytale:stone");
    }

    // ============================================
    // From "Block in World" section (lines 67-75)
    // Note: Requires Player and World context
    // ============================================
    public void blockInWorldExample(Player player) {
        int x = 0, y = 0, z = 0;

        // Get block at position
        World world = player.getWorld();
        BlockType blockType = world.getBlockType(x, y, z);

        // Set block at position
        world.setBlock(x, y, z, "hytale:stone");
    }
}
