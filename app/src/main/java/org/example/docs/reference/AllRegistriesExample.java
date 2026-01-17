package org.example.docs.reference;

/**
 * Example code from: hytale-docs/content/reference/all-registries.en.md
 * Tests the All Registries documentation
 */

import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerDisconnectEvent;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

public class AllRegistriesExample {

    // Placeholder - cannot extend JavaPlugin directly in test
    private EventRegistry events;
    private com.hypixel.hytale.server.core.command.system.CommandRegistry commands;
    private java.util.logging.Logger logger;

    // Example from documentation - Event Registration
    public void eventRegistryExample() {
        // Use getPlayerRef() - getPlayer() is deprecated
        events.register(PlayerConnectEvent.class, event -> {
            PlayerRef playerRef = event.getPlayerRef();
            playerRef.sendMessage(Message.raw("Welcome!"));
        });

        events.register(EventPriority.FIRST, PlayerDisconnectEvent.class, event -> {
            PlayerRef playerRef = event.getPlayerRef();
            logger.log(Level.INFO, playerRef.getUsername() + " left");
        });
    }

    // Example from documentation - Command Registration
    // AbstractCommand.execute() returns CompletableFuture<Void>
    public void commandRegistryExample() {
        commands.registerCommand(new AbstractCommand("hello", "my_plugin.commands.hello.description") {
            @Override
            protected CompletableFuture<Void> execute(CommandContext ctx) {
                ctx.sender().sendMessage(Message.raw("Hello, World!"));
                return null; // Return null for synchronous completion
            }
        });
    }

    // CORRECTED Example from documentation - Accessing Assets
    // Item.getAssetMap() returns DefaultAssetMap which takes String keys directly
    // (Unlike Interaction which uses IndexedLookupTableAssetMap with int indices)
    public void accessingAssetsExample() {
        // Get items by string ID directly
        DefaultAssetMap<String, Item> itemMap = Item.getAssetMap();
        Item sword = itemMap.getAsset("iron_sword");

        // Get block types - also uses string key directly
        DefaultAssetMap<String, BlockType> blockMap = BlockType.getAssetMap();
        BlockType stone = blockMap.getAsset("stone");
    }
}
