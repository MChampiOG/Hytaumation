package org.example.docs.entities;

// Example from: hytale-docs/content/entities/player-api.en.md
// Tests the Player API documentation examples
//
// FINDINGS:
// Many methods documented do NOT exist on Player class.
// Player is a LivingEntity with limited direct methods.

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3f;
import com.hypixel.hytale.math.vector.Transform;

import java.util.UUID;
import java.util.logging.Level;

/**
 * Tests player-api.en.md documentation
 *
 * IMPORTANT: Many methods in the documentation DON'T EXIST on Player:
 * - getPosition(), setPosition() - use TransformComponent
 * - getVelocity(), setVelocity(), addVelocity(), knockback() - don't exist
 * - isSprinting(), setSprinting(), isSneaking(), setSneaking() - don't exist
 * - isFlying(), setFlying(), isSwimming() - don't exist
 * - isOnGround() - doesn't exist
 * - isOp(), setOp(), addPermission(), removePermission(), getPermissions() - don't exist
 * - giveItem(), dropItem(), getHeldItem() - don't exist
 * - openInventory(), closeInventory(), getCursorItem() - don't exist
 * - kick() - use playerRef.getPacketHandler().disconnect()
 */
public class PlayerApiExample extends JavaPlugin {

    public PlayerApiExample(JavaPluginInit init) {
        super(init);
    }

    @Override
    public void setup() {
        getEventRegistry().register(PlayerConnectEvent.class, event -> {
            PlayerRef playerRef = event.getPlayerRef();
            Player player = event.getPlayer();

            // =============================================
            // Methods that ACTUALLY EXIST on Player:
            // =============================================

            if (player != null) {
                // getUuid() - EXISTS (deprecated)
                UUID uuid = player.getUuid();

                // getDisplayName() - EXISTS
                String displayName = player.getDisplayName();

                // sendMessage(Message) - EXISTS
                player.sendMessage(Message.raw("Hello!"));

                // hasPermission(String) - EXISTS
                boolean hasAdmin = player.hasPermission("admin.perm");

                // getGameMode() - EXISTS
                GameMode mode = player.getGameMode();

                // getInventory() - EXISTS (inherited from LivingEntity)
                Inventory inventory = player.getInventory();

                // getViewRadius() / getClientViewRadius() - EXISTS
                int viewRadius = player.getViewRadius();
                int clientViewRadius = player.getClientViewRadius();

                // getWorld() - EXISTS (inherited from Entity)
                var world = player.getWorld();
            }

            // =============================================
            // PlayerRef - Methods that EXIST:
            // =============================================

            // getUuid() - EXISTS
            UUID uuid = playerRef.getUuid();

            // getUsername() - EXISTS
            String username = playerRef.getUsername();

            // getWorldUuid() - EXISTS
            UUID worldUuid = playerRef.getWorldUuid();

            // sendMessage(Message) - EXISTS
            playerRef.sendMessage(Message.raw("Hello via PlayerRef!"));

            // getReference() - EXISTS
            Ref<EntityStore> ref = playerRef.getReference();

            // getPacketHandler() - EXISTS
            var packetHandler = playerRef.getPacketHandler();

            // getTransform() - EXISTS
            Transform transform = playerRef.getTransform();
            if (transform != null) {
                Vector3d position = transform.getPosition();
                Vector3f rotation = transform.getRotation();
            }

            // getHeadRotation() - EXISTS
            Vector3f headRotation = playerRef.getHeadRotation();

            // isValid() - EXISTS
            boolean isValid = playerRef.isValid();

            // referToServer() - EXISTS
            // playerRef.referToServer("play.example.com", 25565);

            // getChunkTracker() - EXISTS
            var chunkTracker = playerRef.getChunkTracker();

            // =============================================
            // WRONG PATTERNS (from documentation):
            // =============================================
            // player.getPosition() - DOESN'T EXIST
            // player.setPosition(Vector3d) - DOESN'T EXIST
            // player.getVelocity() - DOESN'T EXIST
            // player.setVelocity(Vector3d) - DOESN'T EXIST
            // player.addVelocity(Vector3d) - DOESN'T EXIST
            // player.knockback(Vector3d) - DOESN'T EXIST
            // player.isSprinting() - DOESN'T EXIST
            // player.setSprinting(boolean) - DOESN'T EXIST
            // player.isSneaking() - DOESN'T EXIST
            // player.setSneaking(boolean) - DOESN'T EXIST
            // player.isFlying() - DOESN'T EXIST
            // player.setFlying(boolean) - DOESN'T EXIST
            // player.isSwimming() - DOESN'T EXIST
            // player.isOnGround() - DOESN'T EXIST
            // player.getEyePosition() - DOESN'T EXIST
            // player.getEyeDirection() - DOESN'T EXIST
            // player.isOp() - DOESN'T EXIST
            // player.setOp(boolean) - DOESN'T EXIST
            // player.addPermission(String) - DOESN'T EXIST
            // player.removePermission(String) - DOESN'T EXIST
            // player.getPermissions() - DOESN'T EXIST
            // player.giveItem(ItemStack) - DOESN'T EXIST
            // player.dropItem(ItemStack) - DOESN'T EXIST
            // player.getHeldItem() - DOESN'T EXIST
            // player.setHeldItem(ItemStack) - DOESN'T EXIST
            // player.openInventory(Inventory) - DOESN'T EXIST
            // player.closeInventory() - DOESN'T EXIST
            // player.getCursorItem() - DOESN'T EXIST
            // player.kick(String) - DOESN'T EXIST - use packetHandler.disconnect()

            // Correct way to disconnect a player:
            // playerRef.getPacketHandler().disconnect("Reason");
        });
    }
}
