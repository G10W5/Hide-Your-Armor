package com.glow.hidearmor.mixin;

import com.glow.hidearmor.HideArmorMod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.QuadInstance;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemFeatureRenderer.class)
public class ItemFeatureRendererMixin {

    private static final Identifier BLOCKS_ATLAS = Identifier.withDefaultNamespace("textures/atlas/blocks.png");
    private static final ThreadLocal<Float> CURRENT_OPACITY = new ThreadLocal<>();

    @Inject(
        method = "hasTranslucency(Lnet/minecraft/client/renderer/SubmitNodeStorage$ItemSubmit;)Z",
        at = @At("RETURN"),
        cancellable = true
    )
    private static void hidearmor$forceHeadItemTranslucency(
            SubmitNodeStorage.ItemSubmit submit, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && HideArmorMod.HEAD_ITEM_OPACITIES.containsKey(submit)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
        method = "renderItem(Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;Lnet/minecraft/client/renderer/OutlineBufferSource;Lnet/minecraft/client/renderer/SubmitNodeStorage$ItemSubmit;)V",
        at = @At("HEAD")
    )
    private void hidearmor$onRenderItemHead(
            MultiBufferSource.BufferSource bufferSource, OutlineBufferSource outlineBufferSource,
            SubmitNodeStorage.ItemSubmit submit, CallbackInfo ci) {
        Float opacity = HideArmorMod.HEAD_ITEM_OPACITIES.remove(submit);
        if (opacity != null) {
            CURRENT_OPACITY.set(opacity);
        }
    }

    @Inject(
        method = "renderItem(Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;Lnet/minecraft/client/renderer/OutlineBufferSource;Lnet/minecraft/client/renderer/SubmitNodeStorage$ItemSubmit;)V",
        at = @At("RETURN")
    )
    private void hidearmor$onRenderItemReturn(
            MultiBufferSource.BufferSource bufferSource, OutlineBufferSource outlineBufferSource,
            SubmitNodeStorage.ItemSubmit submit, CallbackInfo ci) {
        CURRENT_OPACITY.remove();
    }

    @WrapOperation(
        method = "renderItem(Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;Lnet/minecraft/client/renderer/OutlineBufferSource;Lnet/minecraft/client/renderer/SubmitNodeStorage$ItemSubmit;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/geometry/BakedQuad$MaterialInfo;itemRenderType()Lnet/minecraft/client/renderer/rendertype/RenderType;")
    )
    private RenderType hidearmor$wrapItemRenderType(BakedQuad.MaterialInfo info, Operation<RenderType> original) {
        if (CURRENT_OPACITY.get() != null) {
            boolean isBlock = info.sprite().atlasLocation().equals(BLOCKS_ATLAS);
            return isBlock ? Sheets.translucentBlockItemSheet() : Sheets.translucentItemSheet();
        }
        return original.call(info);
    }

    @WrapOperation(
        method = "renderItem(Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;Lnet/minecraft/client/renderer/OutlineBufferSource;Lnet/minecraft/client/renderer/SubmitNodeStorage$ItemSubmit;)V",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/QuadInstance;setColor(I)V")
    )
    private void hidearmor$wrapQuadSetColor(QuadInstance instance, int color, Operation<Void> original) {
        Float opacity = CURRENT_OPACITY.get();
        if (opacity != null) {
            int alpha = Math.max(0, Math.min(255, Math.round(ARGB.alpha(color) * opacity)));
            int modifiedColor = ARGB.color(alpha, ARGB.red(color), ARGB.green(color), ARGB.blue(color));
            original.call(instance, modifiedColor);
            return;
        }
        original.call(instance, color);
    }
}
