package org.example.docs.inventory;

// Example from: hytale-docs/content/inventory/transactions.en.md
// Tests the Transactions documentation examples

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.inventory.transaction.Transaction;
import com.hypixel.hytale.server.core.inventory.transaction.SlotTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.ItemStackSlotTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.ItemStackTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.MoveTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.ListTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.ActionType;
import com.hypixel.hytale.server.core.inventory.transaction.MoveType;
import com.hypixel.hytale.server.core.Message;

import java.util.List;
import java.util.logging.Level;

/**
 * Tests Transactions documentation
 */
public class TransactionsExample extends JavaPlugin {

    public TransactionsExample(JavaPluginInit init) {
        super(init);
    }

    @Override
    public void setup() {
        // All testing done in methods below
    }

    // =============================================
    // SlotTransaction - CORRECT
    // =============================================
    public void slotTransactionExample(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getStorage();

        SlotTransaction transaction = container.removeItemStackFromSlot((short) 0);

        if (transaction.succeeded()) {
            // What was in the slot before
            ItemStack before = transaction.getSlotBefore();

            // What is in the slot now
            ItemStack after = transaction.getSlotAfter();

            // The item that was removed/output
            ItemStack output = transaction.getOutput();

            // Which slot was affected
            short slot = transaction.getSlot();

            // What type of action (ADD, REMOVE, REPLACE)
            ActionType action = transaction.getAction();
        }
    }

    // =============================================
    // ItemStackSlotTransaction - CORRECT
    // =============================================
    public void itemStackSlotTransactionExample(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getStorage();

        ItemStackSlotTransaction transaction = container.setItemStackForSlot(
            (short) 0,
            new ItemStack("iron_sword", 1)
        );

        if (transaction.succeeded()) {
            short slot = transaction.getSlot();
            ItemStack before = transaction.getSlotBefore();
            ItemStack after = transaction.getSlotAfter();

            // Check options used
            boolean wasFiltered = transaction.isFilter();
            boolean wasAllOrNothing = transaction.isAllOrNothing();
        }
    }

    // =============================================
    // ItemStackTransaction - CORRECT
    // =============================================
    public void itemStackTransactionExample(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getStorage();

        ItemStack toAdd = new ItemStack("stone", 128);
        ItemStackTransaction transaction = container.addItemStack(toAdd);

        if (transaction.succeeded()) {
            // Items that couldn't fit (null if all fit)
            ItemStack remainder = transaction.getRemainder();

            // Original item we tried to add
            ItemStack query = transaction.getQuery();

            // List of all slot transactions that occurred
            List<ItemStackSlotTransaction> slotTransactions = transaction.getSlotTransactions();

            for (ItemStackSlotTransaction slotTx : slotTransactions) {
                getLogger().at(Level.INFO).log("Modified slot " + slotTx.getSlot());
            }
        }
    }

    // =============================================
    // MoveTransaction - CORRECT
    // =============================================
    public void moveTransactionExample(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer storage = inv.getStorage();
        ItemContainer hotbar = inv.getHotbar();

        MoveTransaction<SlotTransaction> transaction = storage.moveItemStackFromSlotToSlot(
            (short) 0,
            32,
            hotbar,
            (short) 0
        );

        if (transaction.succeeded()) {
            // Transaction for removing from source
            SlotTransaction removeTransaction = transaction.getRemoveTransaction();

            // Transaction for adding to destination
            SlotTransaction addTransaction = transaction.getAddTransaction();

            // The destination container
            ItemContainer destination = transaction.getOtherContainer();

            // Direction of the move
            MoveType moveType = transaction.getMoveType();
        }
    }

    // =============================================
    // ListTransaction - CORRECT
    // =============================================
    public void listTransactionExample(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getStorage();

        List<ItemStack> items = List.of(
            new ItemStack("stone", 64),
            new ItemStack("wood", 64)
        );

        ListTransaction<ItemStackTransaction> transaction = container.addItemStacks(items);

        if (transaction.succeeded()) {
            List<ItemStackTransaction> results = transaction.getList();

            for (ItemStackTransaction result : results) {
                if (result.succeeded()) {
                    ItemStack remainder = result.getRemainder();
                    // ...
                }
            }
        }
    }

    // =============================================
    // ActionType - CORRECT
    // =============================================
    public void actionTypeExample(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getStorage();

        SlotTransaction transaction = container.removeItemStackFromSlot((short) 0);
        if (transaction.succeeded()) {
            ActionType action = transaction.getAction();

            // Check action characteristics
            if (action.isAdd()) { /* operation adds items */ }
            if (action.isRemove()) { /* operation removes items */ }
            if (action.isDestroy()) { /* operation destroys slot contents */ }
        }
    }

    // =============================================
    // MoveType - CORRECT
    // =============================================
    public void moveTypeExample(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer storage = inv.getStorage();
        ItemContainer hotbar = inv.getHotbar();

        MoveTransaction<SlotTransaction> transaction = storage.moveItemStackFromSlotToSlot(
            (short) 0,
            32,
            hotbar,
            (short) 0
        );

        if (transaction.succeeded()) {
            MoveType moveType = transaction.getMoveType();
            // MOVE_TO_SELF: Items being moved TO this container
            // MOVE_FROM_SELF: Items being moved FROM this container
        }
    }

    // =============================================
    // Common Patterns - Check Before Modify - CORRECT
    // =============================================
    public boolean safeTransfer(ItemContainer from, ItemContainer to, String itemId, int amount) {
        ItemStack toRemove = new ItemStack(itemId, amount);

        // Check both operations can succeed
        if (!from.canRemoveItemStack(toRemove)) {
            return false;  // Not enough items
        }

        if (!to.canAddItemStack(toRemove)) {
            return false;  // No space
        }

        // Execute removal
        ItemStackTransaction removeResult = from.removeItemStack(toRemove);
        if (!removeResult.succeeded()) {
            return false;
        }

        // Execute addition
        ItemStack removed = removeResult.getQuery();
        ItemStackTransaction addResult = to.addItemStack(removed);

        // Handle any remainder
        ItemStack remainder = addResult.getRemainder();
        if (!ItemStack.isEmpty(remainder)) {
            // Put remainder back
            from.addItemStack(remainder);
        }

        return true;
    }

    // =============================================
    // Handling Remainders - CORRECT
    // =============================================
    public void giveItemSafe(Player player, String itemId, int quantity) {
        ItemContainer storage = player.getInventory().getStorage();
        ItemStack item = new ItemStack(itemId, quantity);

        ItemStackTransaction result = storage.addItemStack(item);

        if (!result.succeeded()) {
            player.sendMessage(Message.raw("Inventory full!"));
            return;
        }

        ItemStack remainder = result.getRemainder();
        if (!ItemStack.isEmpty(remainder)) {
            player.sendMessage(Message.raw(
                "Only received " + (quantity - remainder.getQuantity()) + " items, " +
                "inventory full!"
            ));
        }
    }

    // =============================================
    // Atomic Operations - CORRECT
    // =============================================
    public boolean buyItem(Player player, String itemId, int price, int quantity) {
        Inventory inv = player.getInventory();
        ItemContainer storage = inv.getStorage();

        ItemStack currency = new ItemStack("gold_coin", price);
        ItemStack item = new ItemStack(itemId, quantity);

        // Check both operations can succeed fully
        if (!storage.canRemoveItemStack(currency)) {
            player.sendMessage(Message.raw("Not enough gold!"));
            return false;
        }

        if (!storage.canAddItemStack(item)) {
            player.sendMessage(Message.raw("Inventory full!"));
            return false;
        }

        // Remove currency with allOrNothing=true
        ItemStackTransaction removeResult = storage.removeItemStack(currency, true, true);
        if (!removeResult.succeeded()) {
            return false;
        }

        // Add item
        ItemStackTransaction addResult = storage.addItemStack(item, true, false, true);
        if (!addResult.succeeded()) {
            // Rollback: return the currency
            storage.addItemStack(currency);
            return false;
        }

        return true;
    }

    // =============================================
    // Tracking Changes - CORRECT
    // =============================================
    public void onContainerChange(ItemContainer.ItemContainerChangeEvent event) {
        Transaction transaction = event.transaction();

        // Check if hotbar slot 0 was affected
        if (transaction.wasSlotModified((short) 0)) {
            getLogger().at(Level.INFO).log("First slot was modified!");
        }

        // Check all hotbar slots
        for (short i = 0; i < 9; i++) {
            if (transaction.wasSlotModified(i)) {
                getLogger().at(Level.INFO).log("Hotbar slot " + i + " modified");
            }
        }
    }

    // =============================================
    // Transaction Options - CORRECT
    // =============================================
    public void transactionOptions(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getStorage();
        ItemStack item = new ItemStack("stone", 64);

        // Default behavior
        container.addItemStack(item);

        // With options
        container.addItemStack(item, true, false, true);  // allOrNothing, fullStacks, filter
        container.removeItemStack(item, true, true);       // allOrNothing, filter
    }

    // =============================================
    // Best Practices - CORRECT
    // =============================================
    public void bestPractices(Player player) {
        Inventory inv = player.getInventory();
        ItemContainer container = inv.getStorage();
        ItemStack item = new ItemStack("stone", 64);

        // Good: Check success and handle remainder
        ItemStackTransaction tx = container.addItemStack(item);
        if (tx.succeeded()) {
            ItemStack remainder = tx.getRemainder();
            if (!ItemStack.isEmpty(remainder)) {
                // Handle leftover items
            }
        }

        // Bad: Assume success
        container.addItemStack(item);  // Might fail silently!
    }
}
