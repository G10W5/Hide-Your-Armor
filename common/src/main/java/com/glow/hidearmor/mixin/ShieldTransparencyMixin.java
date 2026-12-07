package com.glow.hidearmor.mixin;

import com.glow.hidearmor.HideArmorMod;
import com.glow.hidearmor.ModConfig;
import com.glow.hidearmor.ShieldRenderState;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Gradual shield and worn skull transparency for MC 26.1.2 and 26.2.
 *
 * Uses only the shared 10-arg SubmitNodeCollection.submitModel signature,
 * avoiding 26.1.2-only storage/record internals that changed in 26.2.
 */
@Mixin(SubmitNodeCollection.class)
public class ShieldTransparencyMixin {

    @ModifyVariable(method = "submitModel", at = @At("HEAD"), argsOnly = true)
    private RenderType hidearmor$shieldRenderType(RenderType original) {
        if (!ShieldRenderState.isSubmittingLocalShield()) {
            return original;
        }
        ModConfig shieldCfg = HideArmorMod.activeShieldConfig;
        if (shieldCfg == null || shieldCfg.shieldOpacity <= 0.0f || shieldCfg.shieldOpacity >= 1.0f) {
            return original;
        }
        if (original.toString().toLowerCase().contains("glint")) {
            return original;
        }
        return RenderTypes.entityTranslucent(Sheets.SHIELD_SHEET);
    }

    @ModifyVariable(method = "submitModel", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private int hidearmor$modelAlpha(int original, @Local(argsOnly = true) Model<?> model) {
        ModConfig shieldCfg = HideArmorMod.activeShieldConfig;
        if (ShieldRenderState.isSubmittingLocalShield() && shieldCfg != null
                && shieldCfg.shieldOpacity > 0.0f && shieldCfg.shieldOpacity < 1.0f) {
            int alpha = Math.max(0, Math.min(255, Math.round(ARGB.alpha(original) * shieldCfg.shieldOpacity)));
            return (original & 0x00FFFFFF) | (alpha << 24);
        }

        ModConfig headCfg = HideArmorMod.activeHeadConfig;
        if (headCfg != null && model instanceof SkullModelBase
                && headCfg.skullsAndBlocksOpacity > 0.0f && headCfg.skullsAndBlocksOpacity < 1.0f) {
            int alpha = Math.max(0, Math.min(255, Math.round(ARGB.alpha(original) * headCfg.skullsAndBlocksOpacity)));
            return (original & 0x00FFFFFF) | (alpha << 24);
        }

        return original;
    }
}
