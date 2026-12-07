package com.glow.hidearmor.mixin;

import com.glow.hidearmor.HideArmorMod;
import com.glow.hidearmor.LocalPlayerTracker;
import com.glow.hidearmor.ModConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.SkullBlock;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CustomHeadLayer.class)
public class HeadFeatureRendererMixin {

    @Shadow
    @Final
    private PlayerSkinRenderCache playerSkinRenderCache;

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V", at = @At("HEAD"), cancellable = true)
    private void onRenderHead(PoseStack matrices, SubmitNodeCollector queue, int light,
            LivingEntityRenderState state, float limbAngle, float limbDistance, CallbackInfo ci) {
        ModConfig cfg = LocalPlayerTracker.getConfigForCurrentPlayer();
        if (cfg != null) {
            if (cfg.skullsAndBlocksOpacity <= 0.0f) {
                ci.cancel();
                return;
            }
            if (cfg.skullsAndBlocksOpacity < 1.0f) {
                HideArmorMod.activeHeadConfig = cfg;
            }
        }
    }

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V", at = @At("RETURN"))
    private void onRenderHeadEnd(PoseStack matrices, SubmitNodeCollector queue, int light,
            LivingEntityRenderState state, float limbAngle, float limbDistance, CallbackInfo ci) {
        HideArmorMod.activeHeadConfig = null;
    }

    @Inject(method = "resolveSkullRenderType(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lnet/minecraft/world/level/block/SkullBlock$Type;)Lnet/minecraft/client/renderer/rendertype/RenderType;", at = @At("RETURN"), cancellable = true)
    private void onResolveSkullRenderType(LivingEntityRenderState state, SkullBlock.Type type,
            CallbackInfoReturnable<RenderType> cir) {
        ModConfig cfg = HideArmorMod.activeHeadConfig;
        if (cfg == null || cfg.skullsAndBlocksOpacity >= 1.0f || cfg.skullsAndBlocksOpacity <= 0.0f) {
            return;
        }
        Identifier texture;
        if (type == SkullBlock.Types.PLAYER && state.wornHeadProfile != null) {
            texture = this.playerSkinRenderCache.getOrDefault(state.wornHeadProfile)
                    .playerSkin().body().texturePath();
        } else {
            texture = SkullBlockRendererAccessor.getSkinByType().get(type);
        }
        if (texture != null) {
            cir.setReturnValue(RenderTypes.entityTranslucent(texture));
        }
    }
}
