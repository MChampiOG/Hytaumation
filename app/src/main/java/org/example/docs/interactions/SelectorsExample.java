package org.example.docs.interactions;

/**
 * Example code from: hytale-docs/content/interactions/selectors.en.md
 * Tests the Selectors documentation
 */

import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.selector.Selector;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class SelectorsExample {

    // Example from documentation - Select Nearby Blocks
    public void selectNearbyBlocksExample(CommandBuffer<EntityStore> commandBuffer,
                                           Ref<EntityStore> attackerRef,
                                           double range) {
        Selector.selectNearbyBlocks(
            commandBuffer,
            attackerRef,
            range,
            (x, y, z) -> {
                // Process each block position
            }
        );
    }

    // Example from documentation - Select Nearby Blocks from position
    public void selectNearbyBlocksFromPosition(Vector3d position, double range) {
        Selector.selectNearbyBlocks(
            position,
            range,
            (x, y, z) -> {
                // Process each block position
            }
        );
    }

    // CORRECTED Example from documentation - Select Nearby Entities
    // The consumer receives Ref<EntityStore> only (not BiConsumer with Vector4d!)
    public void selectNearbyEntitiesExample(CommandBuffer<EntityStore> commandBuffer,
                                             Ref<EntityStore> attackerRef,
                                             double range) {
        Selector.selectNearbyEntities(
            commandBuffer,
            attackerRef,
            range,
            (Consumer<Ref<EntityStore>>) entityRef -> {
                // Process each entity
            },
            (Predicate<Ref<EntityStore>>) entityRef -> {
                // Filter predicate - return true to include
                return true;
            }
        );
    }

    // Example from documentation - Select Nearby Entities from position with ComponentAccessor
    public void selectNearbyEntitiesFromPosition(ComponentAccessor<EntityStore> componentAccessor,
                                                   Vector3d position,
                                                   double range) {
        Selector.selectNearbyEntities(
            componentAccessor,
            position,
            range,
            entityRef -> {
                // Process each entity
            },
            entityRef -> true  // Filter or null
        );
    }

    // CORRECTED Example from documentation - Entity Validity Check
    // Documentation was wrong: entityRef.get().isValid() should be entityRef.isValid()
    public void entityValidityExample(Ref<EntityStore> entityRef) {
        // Correct way to check validity
        if (entityRef.isValid()) {
            // Safe to access entity components
            // ... perform operations
        }
    }
}
