package org.example.docs.entities;

// Example from: hytale-docs/content/entities/_index.en.md
// Tests the "Quick Example" code block

import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;

/**
 * Tests _index.en.md documentation
 *
 * NOTE: The doc shows player.getPosition() but this method doesn't exist.
 * Position is accessed via getTransformComponent().getPosition() (deprecated)
 * or through ECS component access.
 */
public class EntitiesIndexExample extends JavaPlugin {

    public EntitiesIndexExample(JavaPluginInit init) {
        super(init);
    }

    @Override
    public void setup() {
        // From "Quick Example" section - CORRECTED version
        getEventRegistry().register(PlayerConnectEvent.class, event -> {
            // getPlayer() is @Deprecated but exists
            Player player = event.getPlayer();

            if (player != null) {
                // getPosition() doesn't exist on Player - use TransformComponent
                // getTransformComponent() is deprecated but works
                TransformComponent transform = player.getTransformComponent();
                Vector3d pos = transform.getPosition();

                // Get world - this works
                World world = player.getWorld();

                // sendMessage requires Message object, not String
                player.sendMessage(Message.raw("Welcome at " + pos.toString()));
            }
        });
    }
}
