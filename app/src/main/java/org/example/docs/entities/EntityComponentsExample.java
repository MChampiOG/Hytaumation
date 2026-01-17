package org.example.docs.entities;

// Example from: hytale-docs/content/entities/entity-components.en.md
// Tests the entity component documentation examples
//
// CRITICAL FINDING:
// The documentation shows: entityRef.getComponent(type) and entityRef.hasComponent(type)
// But Ref<EntityStore> does NOT have these methods!
// Correct pattern: store.getComponent(ref, type) where store = ref.getStore()

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.component.DisplayNameComponent;
import com.hypixel.hytale.server.core.modules.entity.component.BoundingBox;
import com.hypixel.hytale.server.core.modules.entity.component.EntityScaleComponent;
import com.hypixel.hytale.server.core.modules.entity.component.DynamicLight;
import com.hypixel.hytale.server.core.modules.entity.component.HeadRotation;
import com.hypixel.hytale.server.core.modules.entity.component.Invulnerable;
import com.hypixel.hytale.server.core.modules.entity.component.Intangible;
import com.hypixel.hytale.server.core.modules.entity.component.Interactable;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Archetype;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3f;
import com.hypixel.hytale.math.shape.Box;
import com.hypixel.hytale.protocol.ColorLight;
import com.hypixel.hytale.server.core.Message;

import java.util.logging.Level;

/**
 * Tests entity-components.en.md documentation
 *
 * IMPORTANT: The documentation shows entityRef.getComponent(type) but this is WRONG!
 * The correct pattern is:
 *   Store<EntityStore> store = ref.getStore();
 *   Component comp = store.getComponent(ref, ComponentType);
 *
 * Ref<EntityStore> only has:
 * - getStore() - returns Store<EntityStore>
 * - getIndex() - returns int
 * - isValid() - returns boolean
 * - validate() - throws if invalid
 */
public class EntityComponentsExample extends JavaPlugin {

    public EntityComponentsExample(JavaPluginInit init) {
        super(init);
    }

    @Override
    public void setup() {
        getEventRegistry().register(PlayerConnectEvent.class, event -> {
            PlayerRef playerRef = event.getPlayerRef();

            // Get ECS reference
            Ref<EntityStore> ref = playerRef.getReference();
            if (ref == null || !ref.isValid()) {
                return;
            }

            // CORRECT PATTERN: get store, then get component from store
            Store<EntityStore> store = ref.getStore();

            // =============================================
            // TransformComponent - CORRECT PATTERN
            // =============================================
            ComponentType<EntityStore, TransformComponent> transformType =
                TransformComponent.getComponentType();
            TransformComponent transform = store.getComponent(ref, transformType);

            if (transform != null) {
                // Get current position
                Vector3d pos = transform.getPosition();
                getLogger().at(Level.INFO).log("Entity at: " + pos.x + ", " + pos.y + ", " + pos.z);

                // Get rotation
                Vector3f rotation = transform.getRotation();
            }

            // =============================================
            // BoundingBox - CORRECT PATTERN
            // =============================================
            ComponentType<EntityStore, BoundingBox> boundsType =
                BoundingBox.getComponentType();
            BoundingBox bounds = store.getComponent(ref, boundsType);

            if (bounds != null) {
                Box box = bounds.getBoundingBox();
                // Box has methods like width(), height(), depth()
            }

            // =============================================
            // DisplayNameComponent - CORRECT PATTERN
            // =============================================
            ComponentType<EntityStore, DisplayNameComponent> nameType =
                DisplayNameComponent.getComponentType();
            DisplayNameComponent nameComp = store.getComponent(ref, nameType);

            if (nameComp != null) {
                Message name = nameComp.getDisplayName();
            }

            // =============================================
            // EntityScaleComponent - CORRECT PATTERN
            // =============================================
            ComponentType<EntityStore, EntityScaleComponent> scaleType =
                EntityScaleComponent.getComponentType();
            EntityScaleComponent scale = store.getComponent(ref, scaleType);

            if (scale != null) {
                float currentScale = scale.getScale();
                // scale.setScale(2.0f);  // Would make entity 2x larger
            }

            // =============================================
            // DynamicLight - CORRECT PATTERN
            // =============================================
            ComponentType<EntityStore, DynamicLight> lightType =
                DynamicLight.getComponentType();
            DynamicLight light = store.getComponent(ref, lightType);

            if (light != null) {
                ColorLight colorLight = light.getColorLight();
                // colorLight has public fields: radius, red, green, blue
            }

            // =============================================
            // HeadRotation - CORRECT PATTERN
            // =============================================
            ComponentType<EntityStore, HeadRotation> headType =
                HeadRotation.getComponentType();
            HeadRotation head = store.getComponent(ref, headType);

            if (head != null) {
                Vector3f rot = head.getRotation();
                Vector3d direction = head.getDirection();
            }

            // =============================================
            // Singleton Marker Components
            // =============================================
            // To check if an entity has a marker component, use archetype
            Archetype<EntityStore> archetype = store.getArchetype(ref);

            // Check for Invulnerable
            ComponentType<EntityStore, Invulnerable> invulnType =
                Invulnerable.getComponentType();
            boolean isInvulnerable = archetype.contains(invulnType);

            // Check for Intangible
            ComponentType<EntityStore, Intangible> intangibleType =
                Intangible.getComponentType();
            boolean isIntangible = archetype.contains(intangibleType);

            // Check for Interactable
            ComponentType<EntityStore, Interactable> interactableType =
                Interactable.getComponentType();
            boolean isInteractable = archetype.contains(interactableType);

            // =============================================
            // WRONG PATTERNS (from the documentation):
            // =============================================
            // entityRef.getComponent(transformType);  // WRONG - Ref doesn't have getComponent
            // entityRef.hasComponent(type);           // WRONG - Ref doesn't have hasComponent
            // entityRef.getAccessor();                // WRONG - Ref doesn't have getAccessor
        });
    }
}
