package com.glow.hidearmor.mixin;

import com.glow.hidearmor.HideArmorMod;
import com.glow.hidearmor.ModConfig;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Model.class)
public class ShieldEntityModelMixin {
    @Inject(method = "renderType(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;",
            at = @At("RETURN"), cancellable = true)
    private void onGetLayer(Identifier texture, CallbackInfoReturnable<RenderType> cir) {
        ModConfig cfg = HideArmorMod.activeShieldConfig;
        if ((Object) this instanceof ShieldModel && cfg != null && !HideArmorMod.isFirstPersonShield) {
            if (cfg.shieldOpacity > 0.0f && cfg.shieldOpacity < 1.0f) {
                cir.setReturnValue(RenderTypes.entityTranslucent(texture));
            }
        }
    }
}
