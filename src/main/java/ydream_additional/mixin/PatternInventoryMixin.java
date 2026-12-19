package ydream_additional.mixin;

import ae2.api.crafting.IAssemblerPattern;
import ae2.api.crafting.IPatternDetails;
import ae2.helpers.patternprovider.PatternInventory;
import ydream_additional.me.logic.MeteoritePatternProviderLogic;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = PatternInventory.class, remap = false)
public abstract class PatternInventoryMixin {

    // 自装配式供应器能在内部完成合成。只放宽类型判断，让插入、终端和读档共用 AE2S 的解码及去重。
    @ModifyReturnValue(method = "accepts", at = @At("RETURN"))
    private boolean ydream_additional$acceptAssemblyPattern(boolean accepted, IPatternDetails details) {
        return accepted || (details instanceof IAssemblerPattern
            && ((PatternInventory) (Object) this).getHost() instanceof MeteoritePatternProviderLogic);
    }
}
