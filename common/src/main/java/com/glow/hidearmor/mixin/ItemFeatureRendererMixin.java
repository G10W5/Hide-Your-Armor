package com.glow.hidearmor.mixin;

import com.glow.hidearmor.HideArmorMod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.QuadInstance;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemFeatureRenderer.class)
public class ItemFeatureRendererMixin {

    private static final Identifier BLOCKS_ATLAS = Identifier.withDefaultNamespace("textures/atlas/blocks.png");
    private static final ThreadLocal<Float> CURRENT_OPACITY = new ThreadLocal<>();

    @Inject(method = "prepareMainSubmit(Lnet/minecraft/client/renderer/feature/ItemFeatureRenderer$Submit;)V", at = @At("HEAD"))
    private void onPrepareMainSubmitHead(ItemFeatureRenderer.Submit submit, CallbackInfo ci) {
        Float opacity = HideArmorMod.HEAD_ITEM_OPACITIES.remove(submit);
        if (opacity != null) {
            CURRENT_OPACITY.set(opacity);
        }
    }

    @Inject(method = "prepareMainSubmit(Lnet/minecraft/client/renderer/feature/ItemFeatureRenderer$Submit;)V", at = @At("RETURN"))
    private void onPrepareMainSubmitReturn(ItemFeatureRenderer.Submit submit, CallbackInfo ci) {
        CURRENT_OPACITY.remove();
    }

    @WrapOperation(
        method = "prepareMainSubmit(Lnet/minecraft/client/renderer/feature/ItemFeatureRenderer$Submit;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/geometry/BakedQuad$MaterialInfo;itemRenderType()Lnet/minecraft/client/renderer/rendertype/RenderType;")
    )
    private RenderType wrapItemRenderType(BakedQuad.MaterialInfo info, Operation<RenderType> original) {
        if (CURRENT_OPACITY.get() != null) {
            boolean isBlock = info.sprite().atlasLocation().equals(BLOCKS_ATLAS);
            return isBlock ? Sheets.translucentBlockItemSheet() : Sheets.translucentItemSheet();
        }
        return original.call(info);
    }

    @WrapOperation(
        method = "prepareMainSubmit(Lnet/minecraft/client/renderer/feature/ItemFeatureRenderer$Submit;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/geometry/BakedQuad$MaterialInfo;itemGlintRenderType()Lnet/minecraft/client/renderer/rendertype/RenderType;")
    )
    private RenderType wrapItemGlintRenderType(BakedQuad.MaterialInfo info, Operation<RenderType> original) {
        if (CURRENT_OPACITY.get() != null) {
            boolean isBlock = info.sprite().atlasLocation().equals(BLOCKS_ATLAS);
            return isBlock ? Sheets.translucentBlockItemGlintSheet() : Sheets.translucentItemGlintSheet();
        }
        return original.call(info);
    }

    @WrapOperation(
        method = "prepareMainSubmit(Lnet/minecraft/client/renderer/feature/ItemFeatureRenderer$Submit;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/geometry/BakedQuad$MaterialInfo;itemGlintSpecialRenderType()Lnet/minecraft/client/renderer/rendertype/RenderType;")
    )
    private RenderType wrapItemGlintSpecialRenderType(BakedQuad.MaterialInfo info, Operation<RenderType> original) {
        if (CURRENT_OPACITY.get() != null) {
            boolean isBlock = info.sprite().atlasLocation().equals(BLOCKS_ATLAS);
            return isBlock ? Sheets.translucentBlockItemGlintSpecialSheet() : Sheets.translucentItemGlintSpecialSheet();
        }
        return original.call(info);
    }

    @WrapOperation(
        method = "prepareMainSubmit(Lnet/minecraft/client/renderer/feature/ItemFeatureRenderer$Submit;)V",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/QuadInstance;setColor(I)V")
    )
    private void wrapQuadSetColor(QuadInstance instance, int color, Operation<Void> original) {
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
