package org.example.docs.inventory;

// Example from: hytale-docs/content/inventory/itemstacks.en.md
// Tests the ItemStacks documentation examples

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import org.bson.BsonDocument;

/**
 * Tests ItemStacks documentation
 */
public class ItemStacksExample extends JavaPlugin {

    public ItemStacksExample(JavaPluginInit init) {
        super(init);
    }

    @Override
    public void setup() {
        // All testing done in methods below
    }

    // =============================================
    // Creating ItemStacks - CORRECT
    // =============================================
    public void creatingItemStacks() {
        // Create by item ID
        ItemStack sword = new ItemStack("iron_sword");

        // Create with quantity
        ItemStack materials = new ItemStack("wood_plank", 64);

        // Create with quantity and metadata
        BsonDocument metadata = new BsonDocument();
        ItemStack customItem = new ItemStack("iron_sword", 1, metadata);

        // Create with full parameters (durability)
        ItemStack damagedSword = new ItemStack("iron_sword", 1, 50.0, 100.0, null);
        // Parameters: itemId, quantity, durability, maxDurability, metadata
    }

    // =============================================
    // ItemStack Properties - CORRECT
    // =============================================
    public void itemStackProperties() {
        ItemStack stack = new ItemStack("iron_sword", 1);

        // Get the item ID
        String itemId = stack.getItemId();  // "iron_sword"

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
        boolean unbreakable = stack.isUnbreakable();  // true if maxDurability <= 0
        boolean broken = stack.isBroken();  // true if durability == 0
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

        // Change state (for items with states)
        // ItemStack newState = stack.withState("activated");

        // Add/modify metadata
        BsonDocument metadataDocument = new BsonDocument();
        ItemStack withMeta = stack.withMetadata(metadataDocument);

        // Add specific metadata value
        ItemStack tagged = stack.withMetadata("CustomKey", Codec.STRING, "CustomValue");
    }

    // =============================================
    // The EMPTY Constant - CORRECT
    // =============================================
    public void emptyConstant() {
        // Static empty instance (singleton)
        ItemStack empty = ItemStack.EMPTY;

        ItemStack stack = new ItemStack("iron_sword", 1);
        // Check for empty
        if (stack.isEmpty()) {
            // Stack is empty
        }

        // Static helper method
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

        // Check if stackable (same itemId, durability, maxDurability, AND metadata)
        // Note: Different quantities can stack, but durability values must match exactly
        boolean canStack = a.isStackableWith(b);

        // Check equivalent type (same itemId and metadata, ignores durability values)
        boolean sameType = a.isEquivalentType(b);

        // Check same item type only (just itemId comparison)
        boolean sameItem = ItemStack.isSameItemType(a, c);  // false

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
    // Block Items - CORRECT
    // =============================================
    public void blockItems() {
        ItemStack stack = new ItemStack("stone", 1);

        // Get associated block key (null if not a block item)
        String blockKey = stack.getBlockKey();
        if (blockKey != null) {
            // This item can be placed as a block
        }

        // Check via Item asset
        Item item = stack.getItem();
        if (item.hasBlockType()) {
            String blockId = item.getBlockId();
        }
    }

    // =============================================
    // Common Patterns - CORRECT
    // =============================================

    // Consuming Items
    public ItemStack consumeOne(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }

        int newQuantity = stack.getQuantity() - 1;

        // withQuantity returns null if quantity is 0
        return stack.withQuantity(newQuantity);
    }

    // Usage with container
    public void useItem(ItemContainer container, short slot) {
        ItemStack current = container.getItemStack(slot);
        ItemStack remaining = consumeOne(current);

        // remaining may be null if stack was depleted
        container.setItemStackForSlot(slot, remaining);
    }

    // Checking Item Type
    public boolean isHoldingSword(ItemStack hand) {
        if (hand == null || hand.isEmpty()) {
            return false;
        }

        // Check item type by ID
        return hand.getItemId().contains("sword");

        // Or check via Item asset
        // return hand.getItem().getCategory().equals("weapon");
    }

    // Splitting Stacks
    public ItemStack[] splitStack(ItemStack stack, int splitAmount) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }

        int currentQuantity = stack.getQuantity();
        if (splitAmount >= currentQuantity) {
            return new ItemStack[] { stack, null };
        }

        // Create two stacks
        ItemStack remaining = stack.withQuantity(currentQuantity - splitAmount);
        ItemStack split = stack.withQuantity(splitAmount);

        return new ItemStack[] { remaining, split };
    }

    // Merging Stacks
    public ItemStack[] mergeStacks(ItemStack target, ItemStack source) {
        if (!target.isStackableWith(source)) {
            return new ItemStack[] { target, source };  // Can't merge
        }

        int maxStack = target.getItem().getMaxStack();
        int totalQuantity = target.getQuantity() + source.getQuantity();

        if (totalQuantity <= maxStack) {
            // Full merge
            return new ItemStack[] {
                target.withQuantity(totalQuantity),
                null
            };
        }

        // Partial merge
        return new ItemStack[] {
            target.withQuantity(maxStack),
            source.withQuantity(totalQuantity - maxStack)
        };
    }

    // =============================================
    // Best Practices - CORRECT
    // =============================================
    public void bestPractices() {
        ItemStack stack = new ItemStack("iron_sword", 1);
        int newQuantity = 10;

        // Good: Handle null from withQuantity
        ItemStack result = stack.withQuantity(newQuantity);
        if (result == null) {
            // Stack depleted, handle appropriately
        }

        // Good: Safe empty check
        if (ItemStack.isEmpty(stack)) {
            // Handles both null and empty ItemStack.EMPTY
        }

        // Bad: Ignoring the returned value
        stack.withQuantity(10);  // Returns new stack, original unchanged!
    }
}
