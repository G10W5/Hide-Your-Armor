package com.glow.hidearmor.mixin;

import com.glow.hidearmor.HideArmorMod;
import com.glow.hidearmor.ModConfig;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ShieldSpecialRenderer.class)
public class ShieldModelRendererMixin {

    @ModifyVariable(
        method = "submit(Lnet/minecraft/core/component/DataComponentMap;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IIZI)V",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private boolean suppressShieldGlint(boolean hasFoil) {
        ModConfig cfg = HideArmorMod.activeShieldConfig;
        if (cfg != null && !cfg.showGlintShield) {
            return false;
        }
        return hasFoil;
    }
}
