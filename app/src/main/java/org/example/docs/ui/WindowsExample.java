package org.example.docs.ui;

/**
 * Example code from: hytale-docs/content/ui/windows.en.md
 * Tests the Windows documentation
 *
 * NOTE: The documentation has some errors:
 * - ContainerWindow constructor is ContainerWindow(ItemContainer), not ContainerWindow(id, WindowType, container)
 * - BlockWindow is abstract and cannot be instantiated directly
 * - ItemStackContainerWindow constructor is ItemStackContainerWindow(ItemStackItemContainer)
 */

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.Page;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.PageManager;
import com.hypixel.hytale.server.core.entity.entities.player.windows.ContainerWindow;
import com.hypixel.hytale.server.core.entity.entities.player.windows.ItemStackContainerWindow;
import com.hypixel.hytale.server.core.entity.entities.player.windows.WindowManager;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.inventory.container.ItemStackItemContainer;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public class WindowsExample {

    // Example from documentation - Window Manager
    public void windowManagerExample(Player player) {
        WindowManager windowManager = player.getWindowManager();
    }

    // Example from documentation - ContainerWindow
    // CORRECTED: Constructor is ContainerWindow(ItemContainer)
    public void containerWindowExample(ItemContainer container) {
        // Open a container window
        ContainerWindow window = new ContainerWindow(container);
    }

    // Example from documentation - ItemStackContainerWindow
    // CORRECTED: Constructor is ItemStackContainerWindow(ItemStackItemContainer)
    public void itemStackContainerWindowExample(ItemStackItemContainer itemStackContainer) {
        ItemStackContainerWindow window = new ItemStackContainerWindow(itemStackContainer);
    }

    // Example from documentation - Opening Windows
    // CORRECTED: ContainerWindow takes just ItemContainer
    public void openingWindowsExample(Player player, ItemContainer chestContainer) {
        PageManager pageManager = player.getPageManager();
        Ref<EntityStore> ref = player.getReference();
        Store<EntityStore> store = ref.getStore();

        // Open page with inventory windows
        ContainerWindow chestWindow = new ContainerWindow(chestContainer);

        boolean success = pageManager.setPageWithWindows(
            ref, store,
            Page.None,  // or Page.Custom
            true,       // canCloseThroughInteraction
            chestWindow
        );
    }

    // Example from documentation - Chest Container UI
    // CORRECTED: ContainerWindow takes just ItemContainer
    public void openChest(Player player, ItemContainer chestContainer) {
        PageManager pageManager = player.getPageManager();
        Ref<EntityStore> ref = player.getReference();
        Store<EntityStore> store = ref.getStore();

        ContainerWindow window = new ContainerWindow(chestContainer);

        pageManager.setPageWithWindows(
            ref, store,
            Page.None,
            true,  // Allow closing via interaction
            window
        );
    }

    // NOTE: BlockWindow is abstract - cannot be instantiated directly
    // The documentation example is incorrect
    // You would need to use a concrete subclass or the builtin interactions
}
