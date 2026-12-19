package ydream_additional.mixin;

import ae2.api.stacks.AEKey;
import ae2.helpers.patternprovider.PatternProviderLogic;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = PatternProviderLogic.class, remap = false)
public interface PatternProviderLogicAccessor {
    // 批量修改会把重建延迟到整批结束。阻挡判定必须使用父类实际发布的输入集合。
    @Accessor("patternInputs")
    ObjectSet<AEKey> ydream_additional$getPatternInputs();
}
