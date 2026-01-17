package org.example.docs.ui;

/**
 * Example code from: hytale-docs/content/ui/custom-pages.en.md
 * Tests the Custom Pages documentation
 */

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.protocol.packets.interface_.Page;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.CustomUIPage;
import com.hypixel.hytale.server.core.entity.entities.player.pages.PageManager;
import com.hypixel.hytale.server.core.entity.entities.player.windows.ContainerWindow;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.List;

public class CustomPagesExample {

    // Example from documentation - WelcomePage
    public static class WelcomePage extends CustomUIPage {

        public WelcomePage(PlayerRef playerRef) {
            super(playerRef, CustomPageLifetime.CanDismiss);
        }

        @Override
        public void build(Ref<EntityStore> ref, UICommandBuilder builder,
                          UIEventBuilder events, Store<EntityStore> store) {
            // Load a UI template from assets
            builder.append("ui/welcome_screen");

            // Set dynamic values
            builder.set("#player_name", playerRef.getUsername());
            builder.set("#server_name", "My Server");
        }
    }

    // Example from documentation - MenuPage with events
    public static class MenuPage extends CustomUIPage {

        public MenuPage(PlayerRef ref) {
            super(ref, CustomPageLifetime.CanDismiss);
        }

        @Override
        public void build(Ref<EntityStore> ref, UICommandBuilder builder,
                          UIEventBuilder events, Store<EntityStore> store) {
            builder.append("ui/main_menu");

            // Use addEventBinding with CustomUIEventBindingType and EventData
            events.addEventBinding(CustomUIEventBindingType.Activating, "#play_button",
                EventData.of("Action", "play"));
            events.addEventBinding(CustomUIEventBindingType.Activating, "#quit_button",
                EventData.of("Action", "quit"));
        }

        @Override
        public void handleDataEvent(Ref<EntityStore> ref, Store<EntityStore> store, String rawData) {
            // rawData contains JSON like: {"Action":"play"}
            // Parse and handle accordingly
            if (rawData.contains("\"Action\":\"play\"")) {
                startGame();
            } else if (rawData.contains("\"Action\":\"quit\"")) {
                close();
            }
        }

        private void startGame() {
            // Game logic...
            close();  // Close the page
        }
    }

    // Example from documentation - Opening Pages
    public void openingPagesExample(Player player) {
        PageManager pageManager = player.getPageManager();

        // Open custom page
        pageManager.openCustomPage(
            player.getReference(),
            player.getReference().getStore(),
            new MenuPage(player.getPlayerRef())
        );
    }

    // Example from documentation - Closing Pages
    public void closingPagesExample(Player player) {
        PageManager pageManager = player.getPageManager();
        Ref<EntityStore> ref = player.getReference();
        Store<EntityStore> store = ref.getStore();

        // From outside
        pageManager.setPage(ref, store, Page.None);
    }

    // Example from documentation - Built-in pages
    // NOTE: Documentation was wrong - Page.Settings doesn't exist
    // Available: None, Bench, Inventory, ToolsSettings, Map, MachinimaEditor, ContentCreation, Custom
    public void builtInPagesExample(Player player) {
        PageManager pageManager = player.getPageManager();
        Ref<EntityStore> ref = player.getReference();
        Store<EntityStore> store = ref.getStore();

        // Open built-in page (e.g., Inventory)
        pageManager.setPage(ref, store, Page.Inventory);
    }

    // Example from documentation - ShopPage
    public static class ShopItem {
        private final String name;
        private final int price;

        public ShopItem(String name, int price) {
            this.name = name;
            this.price = price;
        }

        public String getName() { return name; }
        public int getPrice() { return price; }
    }

    public static class ShopPage extends CustomUIPage {

        private int selectedItem = -1;
        private final List<ShopItem> items;

        public ShopPage(PlayerRef ref, List<ShopItem> items) {
            super(ref, CustomPageLifetime.CanDismiss);
            this.items = items;
        }

        @Override
        public void build(Ref<EntityStore> ref, UICommandBuilder builder,
                          UIEventBuilder events, Store<EntityStore> store) {
            builder.append("ui/shop");

            // Populate items
            for (int i = 0; i < items.size(); i++) {
                ShopItem item = items.get(i);
                builder.set("#item_" + i + "_name", item.getName());
                builder.set("#item_" + i + "_price", item.getPrice());
                events.addEventBinding(CustomUIEventBindingType.Activating, "#item_" + i,
                    EventData.of("Action", "select").append("Index", String.valueOf(i)));
            }

            events.addEventBinding(CustomUIEventBindingType.Activating, "#buy_button",
                EventData.of("Action", "buy"));
            events.addEventBinding(CustomUIEventBindingType.Activating, "#close_button",
                EventData.of("Action", "close"));
        }

        @Override
        public void handleDataEvent(Ref<EntityStore> ref, Store<EntityStore> store, String rawData) {
            // rawData contains JSON like: {"Action":"select","Index":"0"}
            if (rawData.contains("\"Action\":\"select\"")) {
                // Extract index from JSON
                int indexStart = rawData.indexOf("\"Index\":\"") + 9;
                int indexEnd = rawData.indexOf("\"", indexStart);
                selectedItem = Integer.parseInt(rawData.substring(indexStart, indexEnd));
                updateSelection();
            } else if (rawData.contains("\"Action\":\"buy\"") && selectedItem >= 0) {
                purchaseItem(selectedItem);
            } else if (rawData.contains("\"Action\":\"close\"")) {
                close();
            }
        }

        private void updateSelection() {
            UICommandBuilder update = new UICommandBuilder();
            update.set("#selected_index", selectedItem);
            update.set("#selected_name", items.get(selectedItem).getName());
            sendUpdate(update);
        }

        private void purchaseItem(int index) {
            // Purchase logic...
            rebuild();  // Refresh UI
        }
    }

    // Example from documentation - Page with Windows
    // NOTE: The documentation shows openCustomPageWithWindows but the signature is:
    // openCustomPageWithWindows(Ref<EntityStore>, Store<EntityStore>, CustomUIPage, Window...)
    public void pageWithWindowsExample(Player player, ItemContainer craftingContainer) {
        PageManager pageManager = player.getPageManager();
        Ref<EntityStore> ref = player.getReference();
        Store<EntityStore> store = ref.getStore();

        // Custom crafting UI with windows
        // NOTE: ContainerWindow takes just ItemContainer, not windowId/WindowType
        ContainerWindow inputWindow = new ContainerWindow(craftingContainer);

        pageManager.openCustomPageWithWindows(
            ref, store,
            new WelcomePage(player.getPlayerRef()),
            inputWindow
        );
    }
}
