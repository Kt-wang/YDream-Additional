/*
 * Plays a configurable sound when a crank turn successfully starts.
 * Injects after TileCrank.markForUpdate() inside power(), which is only
 * reached on the server when a turn actually begins (canTurn() == true).
 */
package ydream_additional.mixin;

import ae2.tile.misc.TileCrank;
import ydream_additional.YDreamConfig;
import ydream_additional.YDreamAdditional;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileCrank.class, remap = false)
public abstract class TileCrankMixin extends TileEntity {

    @Unique
    private long ydream_additional$musicReadyAt = 0L;

    @Unique
    private static boolean ydream_additional$warnedMissingSound = false;

    @Inject(method = "power",
            at = @At(value = "INVOKE", target = "Lae2/tile/misc/TileCrank;markForUpdate()V", shift = At.Shift.AFTER),
            remap = false)
    private void ydream_additional$playCrankMusic(CallbackInfo ci) {
        String soundName = YDreamConfig.crankMusicSound;
        if (soundName == null || soundName.trim().isEmpty()) {
            return;
        }
        if (this.getWorld() == null) {
            return;
        }

        long now = this.getWorld().getTotalWorldTime();
        if (now < this.ydream_additional$musicReadyAt) {
            return;
        }

        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(soundName.trim()));
        if (sound == null) {
            if (!ydream_additional$warnedMissingSound) {
                YDreamAdditional.LOGGER.warn("Crank music sound '{}' is not registered; check the config.", soundName);
                ydream_additional$warnedMissingSound = true;
            }
            return;
        }

        this.getWorld().playSound(null,
                this.getPos().getX() + 0.5, this.getPos().getY() + 0.5, this.getPos().getZ() + 0.5,
                sound, SoundCategory.BLOCKS, 1.0F, 1.0F);
        this.ydream_additional$musicReadyAt = now + Math.max(0, YDreamConfig.crankMusicCooldown);
    }
}
