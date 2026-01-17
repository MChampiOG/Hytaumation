package org.example.docs.inventory;

// Example from: hytale-docs/content/inventory/containers.en.md
// Tests the Containers documentation examples

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.inventory.container.CombinedItemContainer;
import com.hypixel.hytale.server.core.inventory.container.SortType;
import com.hypixel.hytale.server.core.inventory.MaterialQuantity;
import com.hypixel.hytale.server.core.inventory.ResourceQuantity;
import com.hypixel.hytale.server.core.inventory.transaction.ItemStackTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.ItemStackSlotTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.SlotTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.MoveTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.ClearTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.ListTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.MaterialTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.ResourceTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.TagTransaction;
import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.protocol.SmartMoveType;

import java.util.List;
import java.util.logging.Level;

/**
 * Tests Containers documentation
 */
public class ContainersExample extends JavaPlugin {

    public ContainersExample(JavaPluginInit init) {
        super(init);
    }

    @Override
    public void setup() {
        // All testing done in methods below
    }

    // =============================================
    // Inventory Structure - CORRECT
    // =============================================
    public void inventoryStructure(Player player) {
        Inventory inv = player.getInventory();

        // Get individual sections
        ItemContainer storage = inv.getStorage();     // Main storage (36 slots default)
        ItemContainer hotbar = inv.getHotbar();       // Hotbar (9 slots default)
        ItemContainer armor = inv.getArmor();         // Armor slots
        ItemContainer utility = inv.getUtility();     // Utility items (4 slots default)
        ItemContainer backpack = inv.getBackpack();   // Backpack (expandable)

        // Combined containers for operations across multiple sections
        CombinedItemContainer hotbarFirst = inv.getCombinedHotbarFirst();
        CombinedItemContainer storageFirst = inv.getCombinedStorageFirst();
    }

    // =============================================
    // ItemContainer Basics - Reading Items - CORRECT
    // =============================================
    public void readingItems(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getStorage();

        // Get capacity (NOT getSize!)
        short capacity = container.getCapacity();

        // Get item at slot (slot is SHORT type)
        ItemStack item = container.getItemStack((short) 0);

        // Check if empty
        boolean empty = container.isEmpty();

        // Safe item access
        ItemStack stack = container.getItemStack((short) 0);
        if (!ItemStack.isEmpty(stack)) {
            String itemId = stack.getItemId();
            int quantity = stack.getQuantity();
        }
    }

    // =============================================
    // Setting Items - CORRECT
    // =============================================
    public void settingItems(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getHotbar();

        // Set item at slot - returns a Transaction
        ItemStackSlotTransaction transaction = container.setItemStackForSlot(
            (short) 0,
            new ItemStack("iron_sword", 1)
        );

        // Check if operation succeeded
        if (transaction.succeeded()) {
            // Item was set successfully
        }

        // Clear a slot
        container.setItemStackForSlot((short) 0, null);
    }

    // =============================================
    // Adding Items - CORRECT
    // =============================================
    public void addingItems(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getStorage();
        ItemStack toAdd = new ItemStack("wood_plank", 64);

        // Add to first available slot (stacks with existing items first)
        ItemStackTransaction transaction = container.addItemStack(toAdd);

        // Check for remaining items that couldn't fit
        ItemStack remainder = transaction.getRemainder();
        if (!ItemStack.isEmpty(remainder)) {
            // Some items couldn't fit
            int leftover = remainder.getQuantity();
        }

        // Add to specific slot
        ItemStackSlotTransaction slotTransaction = container.addItemStackToSlot(
            (short) 5,
            toAdd
        );

        // Check if container can fit items before adding
        if (container.canAddItemStack(toAdd)) {
            container.addItemStack(toAdd);
        }
    }

    // =============================================
    // Removing Items - CORRECT
    // =============================================
    public void removingItems(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getStorage();

        // Remove from specific slot
        SlotTransaction transaction = container.removeItemStackFromSlot((short) 0);

        // Remove specific quantity from slot
        ItemStackSlotTransaction removeTransaction = container.removeItemStackFromSlot(
            (short) 0,
            10  // quantity to remove
        );

        // Remove specific item type from anywhere in container
        ItemStack toRemove = new ItemStack("iron_ore", 5);
        ItemStackTransaction itemTransaction = container.removeItemStack(toRemove);

        // Check if items can be removed before removing
        if (container.canRemoveItemStack(toRemove)) {
            container.removeItemStack(toRemove);
        }
    }

    // =============================================
    // Active Slots - CORRECT
    // =============================================
    public void activeSlots(Player player) {
        Inventory inv = player.getInventory();

        // Get active hotbar slot (0-8)
        byte activeHotbar = inv.getActiveHotbarSlot();

        // Set active hotbar slot
        inv.setActiveHotbarSlot((byte) 3);

        // Get item currently in hand
        ItemStack handItem = inv.getItemInHand();

        // Get/set active utility slot
        byte activeUtility = inv.getActiveUtilitySlot();
        inv.setActiveUtilitySlot((byte) 1);

        // Get utility item
        ItemStack utilityItem = inv.getUtilityItem();
    }

    // =============================================
    // Moving Items - CORRECT
    // =============================================
    public void movingItems(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer storage = inv.getStorage();
        ItemContainer hotbar = inv.getHotbar();

        // Move item from one slot to another in same container
        MoveTransaction<SlotTransaction> transaction = storage.moveItemStackFromSlotToSlot(
            (short) 0,      // from slot
            64,             // quantity
            storage,        // to container
            (short) 5       // to slot
        );

        // Move between different containers
        storage.moveItemStackFromSlotToSlot(
            (short) 0,
            32,
            hotbar,
            (short) 0
        );

        // Use Inventory's moveItem for section-based moves
        inv.moveItem(
            Inventory.STORAGE_SECTION_ID,   // from section
            5,                               // from slot
            10,                              // quantity
            Inventory.HOTBAR_SECTION_ID,    // to section
            0                                // to slot
        );
    }

    // =============================================
    // Smart Moving - CORRECT
    // =============================================
    public void smartMoving(Player player) {
        Inventory inv = player.getInventory();

        // Smart move considers item type for optimal placement
        inv.smartMoveItem(
            Inventory.STORAGE_SECTION_ID,
            0,                              // slot
            64,                             // quantity
            SmartMoveType.EquipOrMergeStack // tries to equip armor or merge stacks
        );
    }

    // =============================================
    // Iterating Containers - CORRECT
    // =============================================
    public void iteratingContainers(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getStorage();

        // Iterate all non-empty slots
        container.forEach((slot, itemStack) -> {
            getLogger().at(Level.INFO).log("Slot " + slot + ": " +
                itemStack.getItemId() + " x" + itemStack.getQuantity());
        });

        // Count items matching a condition
        int swordCount = container.countItemStacks(
            stack -> stack.getItemId().contains("sword")
        );

        // Check if container has stackable items
        ItemStack testStack = new ItemStack("stone", 1);
        boolean hasStackable = container.containsItemStacksStackableWith(testStack);
    }

    // =============================================
    // Checking Contents - CORRECT
    // =============================================
    public boolean hasItems(ItemContainer container, String itemId, int amount) {
        int count = container.countItemStacks(
            stack -> stack.getItemId().equals(itemId)
        );
        return count >= amount;
    }

    public short findSlotWithItem(ItemContainer container, String itemId) {
        for (short i = 0; i < container.getCapacity(); i++) {
            ItemStack stack = container.getItemStack(i);
            if (!ItemStack.isEmpty(stack) && stack.getItemId().equals(itemId)) {
                return i;
            }
        }
        return -1;  // Not found
    }

    public int countEmptySlots(ItemContainer container) {
        int empty = 0;
        for (short i = 0; i < container.getCapacity(); i++) {
            if (ItemStack.isEmpty(container.getItemStack(i))) {
                empty++;
            }
        }
        return empty;
    }

    // =============================================
    // Clearing Containers - CORRECT
    // =============================================
    public void clearingContainers(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getStorage();

        // Clear entire container
        ClearTransaction transaction = container.clear();

        // Drop all items (returns list of dropped items)
        List<ItemStack> droppedItems = container.dropAllItemStacks();

        // Remove all items (returns list)
        List<ItemStack> removedItems = container.removeAllItemStacks();

        // Clear entire player inventory
        inv.clear();

        // Drop all from player inventory
        List<ItemStack> allDropped = inv.dropAllItemStacks();
    }

    // =============================================
    // Sorting - CORRECT
    // Available SortType values: NAME, TYPE, RARITY (no QUANTITY!)
    // =============================================
    public void sorting(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getStorage();

        // Sort items
        container.sortItems(SortType.NAME);

        // Sort via Inventory (also saves sort preference)
        inv.sortStorage(SortType.NAME);
        inv.setSortType(SortType.RARITY);  // Or TYPE
    }

    // =============================================
    // Container Events - CORRECT
    // =============================================
    public void containerEvents(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getStorage();

        // Register for container change events
        container.registerChangeEvent(event -> {
            ItemContainer changedContainer = event.container();
            // Transaction transaction = event.transaction();  // Possible name collision

            getLogger().at(Level.INFO).log("Container changed!");
        });

        // With priority
        container.registerChangeEvent(EventPriority.EARLY, event -> {
            // Handle early
        });
    }

    // =============================================
    // Bulk Operations - CORRECT
    // =============================================
    public void bulkOperations(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getStorage();

        // Add multiple items
        List<ItemStack> items = List.of(
            new ItemStack("iron_ore", 10),
            new ItemStack("gold_ore", 5)
        );

        if (container.canAddItemStacks(items)) {
            ListTransaction<ItemStackTransaction> transaction = container.addItemStacks(items);
        }

        // Remove multiple items
        if (container.canRemoveItemStacks(items)) {
            container.removeItemStacks(items);
        }

        // Add items in order (preserves slot positions)
        container.addItemStacksOrdered(items);
        container.addItemStacksOrdered((short) 5, items);  // Starting at slot 5
    }

    // =============================================
    // Material and Resource Removal - CORRECT
    // MaterialQuantity constructor: (itemId, resourceTypeId, tag, quantity, metadata)
    // At least one of itemId, resourceTypeId, or tag must be non-null
    // =============================================
    public void materialResourceRemoval(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getStorage();

        // Remove by material using itemId
        MaterialQuantity materialByItem = new MaterialQuantity("iron_ingot", null, null, 5, null);
        if (container.canRemoveMaterial(materialByItem)) {
            MaterialTransaction transaction = container.removeMaterial(materialByItem);
        }

        // Remove by material using resourceTypeId
        MaterialQuantity materialByResource = new MaterialQuantity(null, "iron", null, 5, null);
        if (container.canRemoveMaterial(materialByResource)) {
            MaterialTransaction transaction = container.removeMaterial(materialByResource);
        }

        // Remove by resource type (simpler constructor)
        ResourceQuantity resource = new ResourceQuantity("wood", 10);
        if (container.canRemoveResource(resource)) {
            ResourceTransaction transaction = container.removeResource(resource);
        }

        // Remove by tag index
        int tagIndex = 0;
        int quantity = 5;
        if (container.canRemoveTag(tagIndex, quantity)) {
            TagTransaction transaction = container.removeTag(tagIndex, quantity);
        }

        // Bulk removal
        List<MaterialQuantity> materials = List.of(
            new MaterialQuantity("iron_ingot", null, null, 2, null),
            new MaterialQuantity(null, null, "Wood", 5, null)  // Using tag
        );
        if (container.canRemoveMaterials(materials)) {
            container.removeMaterials(materials);
        }
    }

    // =============================================
    // Advanced Move Operations - CORRECT
    // =============================================
    public void advancedMoveOperations(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer storage = inv.getStorage();
        ItemContainer hotbar = inv.getHotbar();
        ItemContainer backpack = inv.getBackpack();

        // Move all items to another container
        ListTransaction<MoveTransaction<ItemStackTransaction>> result =
            storage.moveAllItemStacksTo(hotbar, backpack);

        // Move all items matching a condition
        storage.moveAllItemStacksTo(
            item -> item.getItemId().contains("ore"),
            hotbar
        );

        // Quick stack: only moves items that can stack with existing items
        storage.quickStackTo(hotbar);

        // Combine small stacks into one slot
        storage.combineItemStacksIntoSlot(storage, (short) 0);

        // Swap items between containers
        storage.swapItems(
            (short) 0,         // source position
            hotbar,            // target container
            (short) 0,         // destination position
            (short) 5          // number of slots to swap
        );
    }

    // =============================================
    // Replace Operations - CORRECT
    // =============================================
    public void replaceOperations(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getStorage();

        ItemStack expectedItem = new ItemStack("iron_sword", 1);
        ItemStack newItem = new ItemStack("diamond_sword", 1);

        // Replace item in slot if it matches expected
        ItemStackSlotTransaction transaction = container.replaceItemStackInSlot(
            (short) 0,
            expectedItem,  // must match current item to proceed
            newItem
        );

        // Replace all items using a function
        container.replaceAll((slot, existing) -> {
            if (existing.getItemId().equals("old_item")) {
                return new ItemStack("new_item", existing.getQuantity());
            }
            return existing;
        });
    }

    // =============================================
    // Safe pattern for working with containers - CORRECT
    // =============================================
    public void safeAddItem(ItemContainer container, ItemStack item) {
        if (ItemStack.isEmpty(item)) {
            return;
        }

        if (!container.canAddItemStack(item)) {
            // Handle full container
            return;
        }

        ItemStackTransaction transaction = container.addItemStack(item);
        if (!transaction.succeeded()) {
            // Handle failure
        }
    }
}
