/*
 * CraftTweaker 1.12.2 executes scripts during preInit, while this mod loads its
 * JSON machine recipes during init. To make removals actually effective, CrT
 * actions are queued here and applied right after the JSON recipes are loaded.
 *
 * This class must NOT reference any CraftTweaker classes — it is touched by the
 * main mod class even when CraftTweaker is not installed.
 */
package ydream_additional.integration.crafttweaker;

import ydream_additional.YDreamAdditional;
import ydream_additional.recipe.YDreamRecipeRegistry;

import java.util.ArrayList;
import java.util.List;

public final class CrTBridge {

    private static final List<Runnable> pending = new ArrayList<>();

    private CrTBridge() {}

    /** Run immediately if recipes are already loaded, otherwise queue until JSON loading finishes. */
    public static void enqueue(Runnable action) {
        if (YDreamRecipeRegistry.isLoaded()) {
            action.run();
        } else {
            pending.add(action);
        }
    }

    /** Apply all queued CraftTweaker actions. Called after YDreamRecipeRegistry.init(). */
    public static void applyPending() {
        if (pending.isEmpty()) return;
        YDreamAdditional.LOGGER.info("Applying {} CraftTweaker recipe action(s)", pending.size());
        for (Runnable r : pending) {
            try {
                r.run();
            } catch (Exception e) {
                YDreamAdditional.LOGGER.warn("CraftTweaker recipe action failed: {}", e.getMessage());
            }
        }
        pending.clear();
    }
}
