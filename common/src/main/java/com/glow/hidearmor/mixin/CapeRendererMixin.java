package com.glow.hidearmor.mixin;

import com.glow.hidearmor.LocalPlayerTracker;
import com.glow.hidearmor.ModConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CapeLayer.class)
public class CapeRendererMixin {

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V", at = @At("HEAD"), cancellable = true)
    private void onRenderCape(PoseStack matrices, SubmitNodeCollector queue, int light,
            AvatarRenderState state, float limbAngle, float limbDistance, CallbackInfo ci) {
        ModConfig cfg = LocalPlayerTracker.getConfigForCurrentPlayer();
        if (cfg != null && cfg.capeOpacity <= 0.0f) {
            ci.cancel();
        }
    }

    @WrapOperation(
        method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;entitySolid(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;")
    )
    private RenderType wrapCapeRenderType(Identifier texture, Operation<RenderType> original) {
        ModConfig cfg = LocalPlayerTracker.getConfigForCurrentPlayer();
        if (cfg != null && cfg.capeOpacity < 1.0f) {
            return RenderTypes.entityTranslucent(texture);
        }
        return original.call(texture);
    }

    @WrapOperation(
        method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V")
    )
    private <S> void wrapCapeSubmitModel(
            SubmitNodeCollector queue, Model<? super S> model, S state, PoseStack poseStack, RenderType renderType,
            int light, int overlay, int outlineColor, ModelFeatureRenderer.CrumblingOverlay crumbling,
            Operation<Void> original) {
        ModConfig cfg = LocalPlayerTracker.getConfigForCurrentPlayer();
        if (cfg != null && cfg.capeOpacity < 1.0f) {
            int alpha = Math.max(0, Math.min(255, Math.round(cfg.capeOpacity * 255.0f)));
            int tintedColor = ARGB.color(alpha, 255, 255, 255);
            // Bypass the 8-arg default (tintedColor=-1) and call the 10-arg directly with our alpha
            queue.submitModel(model, state, poseStack, renderType, light, overlay, tintedColor, null, outlineColor, crumbling);
            return;
        }
        original.call(queue, model, state, poseStack, renderType, light, overlay, outlineColor, crumbling);
    }
}
