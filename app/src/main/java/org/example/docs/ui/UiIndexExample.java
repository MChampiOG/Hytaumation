package org.example.docs.ui;

/**
 * Example code from: hytale-docs/content/ui/_index.en.md
 * Tests the UI system overview documentation
 */

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.HudComponent;
import com.hypixel.hytale.protocol.packets.interface_.Page;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.hud.HudManager;
import com.hypixel.hytale.server.core.entity.entities.player.pages.CustomUIPage;
import com.hypixel.hytale.server.core.entity.entities.player.pages.PageManager;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public class UiIndexExample {

    // Example from documentation - Custom Page
    public static class MyPage extends CustomUIPage {

        public MyPage(PlayerRef ref) {
            super(ref, CustomPageLifetime.CanDismiss);
        }

        @Override
        public void build(Ref<EntityStore> ref, UICommandBuilder builder,
                          UIEventBuilder events, Store<EntityStore> store) {
            // Build UI using builder.set(), builder.append(), etc.
            builder.append("ui/my_template");
            builder.set("#title", "Welcome!");
        }
    }

    // Example from documentation - Page Manager
    public void pageManagerExample(Player player) {
        Ref<EntityStore> ref = player.getReference();
        Store<EntityStore> store = ref.getStore();
        PageManager pageManager = player.getPageManager();

        // Open a custom page
        pageManager.openCustomPage(ref, store, new MyPage(player.getPlayerRef()));

        // Close to normal view
        pageManager.setPage(ref, store, Page.None);
    }

    // Example from documentation - HUD Manager
    public void hudManagerExample(Player player) {
        HudManager hudManager = player.getHudManager();

        // Hide all HUD components
        hudManager.setVisibleHudComponents(player.getPlayerRef());

        // Show specific components
        hudManager.showHudComponents(player.getPlayerRef(),
            HudComponent.Hotbar,
            HudComponent.Health
        );
    }
}
