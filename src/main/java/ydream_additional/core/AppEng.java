package ydream_additional.core;

import ydream_additional.Tags;
import net.minecraft.util.ResourceLocation;

/**
 * Base interface for common mod functionality.
 * This is implemented by both AppEngServer and AppEngClient.
 */
public interface AppEng {

    String MOD_ID = Tags.MOD_ID;
    String MOD_NAME = Tags.MOD_NAME;

    static ResourceLocation makeId(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    static ResourceLocation makeId(String name, String path) {
        return new ResourceLocation(name, path);
    }
}
