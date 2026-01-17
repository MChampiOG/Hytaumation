package org.example.docs.inventory;

// Example from: hytale-docs/content/inventory/_index.en.md and itemstacks.en.md
// Tests the inventory documentation examples
//
// FINDINGS:
// - player.getItemInHand() does NOT exist - use player.getInventory().getItemInHand()
// - item.getName() does NOT exist on Item - use item.getId() or stack.getItemId()
// - getQuantity() is correct (not getCount())
// - withQuantity(0) returns null

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;

import java.util.logging.Level;

/**
 * Tests inventory documentation
 */
public class InventoryExample extends JavaPlugin {

    public InventoryExample(JavaPluginInit init) {
        super(init);
    }

    @Override
    public void setup() {
        getEventRegistry().register(PlayerConnectEvent.class, event -> {
            PlayerRef playerRef = event.getPlayerRef();
            Player player = event.getPlayer();

            if (player != null) {
                // =============================================
                // Getting Inventory - CORRECT
                // =============================================
                Inventory inv = player.getInventory();

                // =============================================
                // Getting Item in Hand - CORRECT pattern
                // Note: player.getItemInHand() does NOT exist!
                // Must use inventory method
                // =============================================
                ItemStack hand = inv.getItemInHand();

                // Check if item exists
                if (hand != null && !hand.isEmpty()) {
                    // Item.getName() does NOT exist!
                    // Use getId() or getItemId()
                    String itemId = hand.getItemId();
                    getLogger().at(Level.INFO).log("Holding: " + itemId);

                    // Or via Item asset
                    Item item = hand.getItem();
                    String id = item.getId();
                }
            }
        });
    }

    // =============================================
    // ItemStack Creation - CORRECT
    // =============================================
    public void itemStackCreation() {
        // Create by item ID
        ItemStack sword = new ItemStack("iron_sword");

        // Create with quantity
        ItemStack materials = new ItemStack("wood_plank", 64);

        // Create with full parameters
        ItemStack damagedSword = new ItemStack("iron_sword", 1, 50.0, 100.0, null);
    }

    // =============================================
    // ItemStack Properties - CORRECT
    // =============================================
    public void itemStackProperties() {
        ItemStack stack = new ItemStack("iron_sword", 1);

        // Get the item ID
        String itemId = stack.getItemId();

        // Get the Item asset
        Item item = stack.getItem();

        // Get quantity (NOT getCount!)
        int quantity = stack.getQuantity();

        // Check if empty
        boolean empty = stack.isEmpty();

        // Check validity
        boolean valid = stack.isValid();

        // Durability
        double durability = stack.getDurability();
        double maxDurability = stack.getMaxDurability();
        boolean unbreakable = stack.isUnbreakable();
        boolean broken = stack.isBroken();
    }

    // =============================================
    // Modifying ItemStacks - CORRECT (immutable pattern)
    // =============================================
    public void modifyingItemStacks() {
        ItemStack stack = new ItemStack("iron_sword", 1);

        // Change quantity - returns NEW ItemStack or null if quantity is 0
        ItemStack moreItems = stack.withQuantity(32);

        // Change durability
        ItemStack damaged = stack.withDurability(50.0);

        // Increase durability
        ItemStack repaired = stack.withIncreasedDurability(25.0);

        // Restore full durability
        ItemStack fullyRepaired = stack.withRestoredDurability(100.0);

        // Change max durability
        ItemStack stronger = stack.withMaxDurability(200.0);

        // Change state
        ItemStack newState = stack.withState("activated");
    }

    // =============================================
    // EMPTY constant - CORRECT
    // =============================================
    public void emptyStack() {
        // Static empty instance (singleton)
        ItemStack empty = ItemStack.EMPTY;

        // Static helper method (handles null and empty)
        ItemStack stack = new ItemStack("iron_sword", 1);
        if (ItemStack.isEmpty(stack)) {
            // Handles null and empty stacks
        }
    }

    // =============================================
    // Comparing ItemStacks - CORRECT
    // =============================================
    public void comparingItemStacks() {
        ItemStack a = new ItemStack("iron_sword", 1);
        ItemStack b = new ItemStack("iron_sword", 5);
        ItemStack c = new ItemStack("diamond_sword", 1);

        // Check if stackable
        boolean canStack = a.isStackableWith(b);

        // Check equivalent type
        boolean sameType = a.isEquivalentType(b);

        // Check same item type only
        boolean sameItem = ItemStack.isSameItemType(a, c);

        // Static helpers (handle nulls safely)
        ItemStack.isStackableWith(a, b);
        ItemStack.isEquivalentType(a, b);
    }

    // =============================================
    // Working with Metadata - CORRECT
    // =============================================
    public void metadataExample() {
        ItemStack stack = new ItemStack("iron_sword", 1);

        // Create metadata codec
        KeyedCodec<String> OWNER_KEY = new KeyedCodec<>("Owner", Codec.STRING);

        // Add metadata
        ItemStack withOwner = stack.withMetadata(OWNER_KEY, "PlayerName");

        // Read metadata
        String owner = withOwner.getFromMetadataOrNull(OWNER_KEY);

        // Read with key and codec
        Integer level = stack.getFromMetadataOrNull("Level", Codec.INTEGER);
    }

    // =============================================
    // Common Patterns - CORRECT
    // =============================================
    public ItemStack consumeOne(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }

        int newQuantity = stack.getQuantity() - 1;

        // withQuantity returns null if quantity is 0
        return stack.withQuantity(newQuantity);
    }

    public void useItem(ItemContainer container, short slot) {
        ItemStack current = container.getItemStack(slot);
        ItemStack remaining = consumeOne(current);

        // remaining may be null if stack was depleted
        container.setItemStackForSlot(slot, remaining);
    }
}
