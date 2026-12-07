package com.glow.hidearmor.mixin;

import com.glow.hidearmor.HideArmorMod;
import com.glow.hidearmor.ModConfig;
import com.glow.hidearmor.ShieldRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.core.component.DataComponentMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Scopes the shield transparency patches in ShieldTransparencyMixin to the
 * submission of a configured player's shield, and suppresses shield glint when disabled.
 */
@Mixin(ShieldSpecialRenderer.class)
public class ShieldModelRendererMixin {

    private static final String SUBMIT = "submit(Lnet/minecraft/core/component/DataComponentMap;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IIZI)V";

    @Inject(method = SUBMIT, at = @At("HEAD"))
    private void hidearmor$beginShieldSubmit(DataComponentMap components, PoseStack poseStack,
            SubmitNodeCollector collector, int light, int overlay, boolean hasFoil, int outlineColor, CallbackInfo ci) {
        if (HideArmorMod.activeShieldConfig != null) {
            ShieldRenderState.beginShieldSubmit();
        }
    }

    @ModifyVariable(method = SUBMIT, at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private boolean hidearmor$suppressShieldGlint(boolean hasFoil) {
        ModConfig cfg = HideArmorMod.activeShieldConfig;
        if (cfg != null && !cfg.showGlintShield) {
            return false;
        }
        return hasFoil;
    }

    @Inject(method = SUBMIT, at = @At("RETURN"))
    private void hidearmor$endShieldSubmit(DataComponentMap components, PoseStack poseStack,
            SubmitNodeCollector collector, int light, int overlay, boolean hasFoil, int outlineColor, CallbackInfo ci) {
        ShieldRenderState.endShieldSubmit();
    }
}
