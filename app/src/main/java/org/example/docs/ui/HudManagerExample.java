package org.example.docs.ui;

/**
 * Example code from: hytale-docs/content/ui/hud-manager.en.md
 * Tests the HUD Manager documentation
 */

import com.hypixel.hytale.protocol.packets.interface_.HudComponent;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.hud.CustomUIHud;
import com.hypixel.hytale.server.core.entity.entities.player.hud.HudManager;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import java.util.HashSet;
import java.util.Set;

public class HudManagerExample {

    // Example from documentation - Accessing HUD Manager
    public void accessingHudManager(Player player) {
        HudManager hudManager = player.getHudManager();
    }

    // Example from documentation - Showing Components
    public void showingComponents(Player player) {
        HudManager hudManager = player.getHudManager();

        // Show specific components (additive)
        hudManager.showHudComponents(player.getPlayerRef(),
            HudComponent.Health,
            HudComponent.Stamina,
            HudComponent.Hotbar
        );

        // Show from a Set
        Set<HudComponent> components = Set.of(
            HudComponent.Chat,
            HudComponent.Notifications
        );
        hudManager.showHudComponents(player.getPlayerRef(), components);
    }

    // Example from documentation - Hiding Components
    public void hidingComponents(Player player) {
        HudManager hudManager = player.getHudManager();

        // Hide specific components
        hudManager.hideHudComponents(player.getPlayerRef(),
            HudComponent.Compass,
            HudComponent.Speedometer
        );
    }

    // Example from documentation - Setting Components
    public void settingComponents(Player player) {
        HudManager hudManager = player.getHudManager();

        // Set exact visible components (replaces all)
        hudManager.setVisibleHudComponents(player.getPlayerRef(),
            HudComponent.Hotbar,
            HudComponent.Health
        );

        // Clear all HUD components (empty)
        hudManager.setVisibleHudComponents(player.getPlayerRef());
    }

    // Example from documentation - Querying Visible Components
    public void queryingComponents(Player player) {
        HudManager hudManager = player.getHudManager();

        Set<HudComponent> visible = hudManager.getVisibleHudComponents();

        if (visible.contains(HudComponent.Health)) {
            // Health bar is visible
        }
    }

    // Example from documentation - Resetting HUD
    public void resettingHud(Player player) {
        HudManager hudManager = player.getHudManager();

        // Reset to default components and clear custom HUD
        hudManager.resetHud(player.getPlayerRef());

        // Reset entire UI state
        hudManager.resetUserInterface(player.getPlayerRef());
    }

    // Example from documentation - Custom HUD Overlay
    public static class ScoreboardHud extends CustomUIHud {

        public ScoreboardHud(PlayerRef ref) {
            super(ref);
        }

        @Override
        protected void build(UICommandBuilder builder) {
            builder.append("ui/scoreboard");
            builder.set("#score", 1500);
            builder.set("#rank", "Gold");
        }
    }

    public void customHudOverlay(Player player) {
        HudManager hudManager = player.getHudManager();

        // Set custom HUD
        hudManager.setCustomHud(player.getPlayerRef(), new ScoreboardHud(player.getPlayerRef()));

        // Remove custom HUD
        hudManager.setCustomHud(player.getPlayerRef(), null);
    }

    // Example from documentation - Cinematic Mode
    public void enterCinematicMode(Player player) {
        HudManager hud = player.getHudManager();

        // Store current state if needed for restoration
        Set<HudComponent> previous = new HashSet<>(hud.getVisibleHudComponents());

        // Clear all HUD
        hud.setVisibleHudComponents(player.getPlayerRef());
    }

    public void exitCinematicMode(Player player, Set<HudComponent> restore) {
        player.getHudManager().setVisibleHudComponents(player.getPlayerRef(), restore);
    }

    // Example from documentation - Minimal HUD Mode
    public void setMinimalHud(Player player) {
        player.getHudManager().setVisibleHudComponents(player.getPlayerRef(),
            HudComponent.Hotbar,
            HudComponent.Health,
            HudComponent.Reticle
        );
    }

    // Example from documentation - Builder Mode HUD
    public void enableBuilderHud(Player player) {
        HudManager hud = player.getHudManager();
        hud.showHudComponents(player.getPlayerRef(),
            HudComponent.BuilderToolsLegend,
            HudComponent.BuilderToolsMaterialSlotSelector,
            HudComponent.BlockVariantSelector
        );
    }
}
