package org.example.docs.entities;

// Example from: hytale-docs/content/entities/entity-hierarchy.en.md
// This file tests the entity hierarchy documentation examples
//
// CRITICAL FINDING:
// The documentation describes a traditional OOP entity API that does NOT exist.
// Hytale uses ECS (Entity Component System) architecture where:
// - Entity is a Component<EntityStore>, not a standalone class with methods
// - Position is accessed via TransformComponent
// - Health, damage, effects are managed through separate systems/components
// - Methods like getPosition(), setPosition(), getHealth(), damage() DON'T EXIST

import com.hypixel.hytale.server.core.entity.Entity;
import com.hypixel.hytale.server.core.entity.LivingEntity;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.math.vector.Vector3d;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Tests entity-hierarchy.en.md documentation
 *
 * IMPORTANT: Most methods described in the documentation do NOT exist.
 * This file demonstrates what ACTUALLY works vs what the doc claims.
 */
public class EntityHierarchyExample extends JavaPlugin {

    public EntityHierarchyExample(JavaPluginInit init) {
        super(init);
    }

    @Override
    public void setup() {
        // Test Player methods that actually exist
        getEventRegistry().register(PlayerConnectEvent.class, event -> {
            Player player = event.getPlayer();
            PlayerRef playerRef = event.getPlayerRef();
            World world = event.getWorld();

            if (player != null) {
                // =============================================
                // METHODS THAT ACTUALLY EXIST on Player:
                // =============================================

                // Send message (requires Message object, not String!)
                player.sendMessage(Message.raw("Hello!"));

                // Check permissions - EXISTS
                boolean hasAdmin = player.hasPermission("admin.teleport");

                // Get display name - EXISTS
                String displayName = player.getDisplayName();

                // Get world - EXISTS on Entity
                World playerWorld = player.getWorld();

                // Get inventory - EXISTS on LivingEntity
                Inventory inventory = player.getInventory();

                // Get UUID - EXISTS (but deprecated)
                UUID uuid = player.getUuid();

                // wasRemoved() - EXISTS (not isRemoved())
                boolean removed = player.wasRemoved();

                // getTransformComponent() - EXISTS but deprecated
                TransformComponent transform = player.getTransformComponent();
                Vector3d position = transform.getPosition();

                // =============================================
                // METHODS THAT DON'T EXIST (documented but wrong):
                // =============================================
                // player.getPosition() - DOESN'T EXIST
                // player.setPosition() - DOESN'T EXIST (use moveTo with ECS)
                // player.isValid() - DOESN'T EXIST
                // player.getId() - use getNetworkId() (deprecated)
                // player.getEntityType() - DOESN'T EXIST
                // player.hasComponent() - DOESN'T EXIST (Entity IS a Component)
                // player.getComponent() - DOESN'T EXIST (use Store.getComponent)
                // player.getName() - use getDisplayName() or playerRef.getUsername()
                // player.sendMessage(String) - requires Message.raw()
                // player.sendTitle() - DOESN'T EXIST
                // player.sendActionBar() - DOESN'T EXIST
                // player.getHealth() - DOESN'T EXIST
                // player.setHealth() - DOESN'T EXIST
                // player.damage() - DOESN'T EXIST
                // player.addEffect() - DOESN'T EXIST
                // player.getVelocity() - DOESN'T EXIST (use Velocity component)
                // player.setVelocity() - DOESN'T EXIST
                // player.giveItem() - DOESN'T EXIST (use inventory.addItem)
                // player.kick() - DOESN'T EXIST
            }

            // =============================================
            // PlayerRef - what actually exists:
            // =============================================
            String username = playerRef.getUsername();
            UUID uuid = playerRef.getUuid();
            UUID worldUuid = playerRef.getWorldUuid();

            // Send message via PlayerRef - EXISTS
            playerRef.sendMessage(Message.raw("Hello via PlayerRef!"));

            // Get ECS reference - EXISTS
            Ref<EntityStore> ref = playerRef.getReference();
            if (ref != null && ref.isValid()) {
                // This is how you access components in ECS
                Store<EntityStore> store = ref.getStore();
                Player playerComponent = store.getComponent(ref, Player.getComponentType());
                TransformComponent transformComponent = store.getComponent(ref, TransformComponent.getComponentType());
            }
        });
    }

    // =============================================
    // LivingEntity - what actually exists:
    // =============================================
    public void livingEntityExample(LivingEntity living) {
        // getInventory() - EXISTS
        Inventory inventory = living.getInventory();

        // getWorld() - EXISTS (inherited from Entity)
        World world = living.getWorld();

        // wasRemoved() - EXISTS
        boolean removed = living.wasRemoved();

        // getCurrentFallDistance() - EXISTS
        double fallDistance = living.getCurrentFallDistance();

        // getStatModifiersManager() - EXISTS
        var statManager = living.getStatModifiersManager();

        // =============================================
        // Methods that DON'T EXIST on LivingEntity:
        // =============================================
        // getHealth(), setHealth(), getMaxHealth(), setMaxHealth()
        // isDead(), heal()
        // damage(double, DamageSource)
        // addEffect(), removeEffect(), hasEffect(), clearEffects()
        // getVelocity(), setVelocity(), knockback()
        // isOnGround(), isSprinting(), isSneaking()
        // setInvulnerable(), isInvulnerable()
        // getKiller(), getLastDamageSource()
    }

    // =============================================
    // Entity - what actually exists:
    // =============================================
    public void entityExample(Entity entity) {
        // getWorld() - EXISTS
        World world = entity.getWorld();

        // getUuid() - EXISTS but deprecated
        UUID uuid = entity.getUuid();

        // wasRemoved() - EXISTS (not isRemoved())
        boolean removed = entity.wasRemoved();

        // remove() - EXISTS
        // entity.remove();

        // getNetworkId() - EXISTS but deprecated (not getId())
        int networkId = entity.getNetworkId();

        // getTransformComponent() - EXISTS but deprecated
        TransformComponent transform = entity.getTransformComponent();

        // getReference() - EXISTS
        Ref<EntityStore> ref = entity.getReference();

        // =============================================
        // Methods that DON'T EXIST on Entity:
        // =============================================
        // getPosition(), setPosition()
        // getRotation(), setRotation()
        // getId() - use getNetworkId()
        // isValid() - check ref.isValid()
        // getEntityType()
        // getChunk()
        // getBoundingBox()
        // hasComponent(), getComponent(), addComponent(), removeComponent()
        // isRemoved() - use wasRemoved()
        // getTicksLived()
    }
}
