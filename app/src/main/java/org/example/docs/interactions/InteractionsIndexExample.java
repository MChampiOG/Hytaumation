package org.example.docs.interactions;

/**
 * Example code from: hytale-docs/content/interactions/_index.en.md
 * Tests the Interaction System documentation
 */

import com.hypixel.hytale.assetstore.map.IndexedLookupTableAssetMap;
import com.hypixel.hytale.protocol.InteractionState;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;

public class InteractionsIndexExample {

    // CORRECTED Example from documentation - Get Interaction
    // Documentation was WRONG: getAsset() takes int, not String!
    public void getInteractionExample() {
        // Get the asset map
        IndexedLookupTableAssetMap<String, Interaction> assetMap = Interaction.getAssetMap();

        // Get index from string ID
        int index = assetMap.getIndex("my_interaction");

        // Get interaction by index
        Interaction interaction = assetMap.getAsset(index);

        // Or combined (but check for null!)
        if (index != Integer.MIN_VALUE) {
            Interaction myInteraction = assetMap.getAsset(index);
        }
    }

    // Example from documentation - InteractionState enum
    // CORRECTED order: Finished(0), Skip(1), ItemChanged(2), Failed(3), NotFinished(4)
    public void interactionStateExample() {
        InteractionState state = InteractionState.NotFinished;

        // Check state
        switch (state) {
            case Finished:    // value 0
                break;
            case Skip:        // value 1
                break;
            case ItemChanged: // value 2
                break;
            case Failed:      // value 3
                break;
            case NotFinished: // value 4
                break;
        }
    }
}
