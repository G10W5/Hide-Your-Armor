package com.glow.hidearmor.mixin;

import com.glow.hidearmor.HideArmorMod;
import com.glow.hidearmor.ModConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import net.minecraft.client.renderer.feature.phase.SimpleFeatureRenderPhase;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.feature.submit.TranslucentSubmit;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SubmitNodeCollection.class)
public class ShieldTransparencyMixin {

    @Shadow
    @Final
    public FeatureRenderPhase<? super TranslucentSubmit> translucentBlocksAndItems;

    @Shadow
    @Final
    public SimpleFeatureRenderPhase outline;

    @ModifyExpressionValue(
            method = "submitModel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/rendertype/RenderType;hasBlending()Z"
            )
    )
    private boolean forceTranslucentRoute(boolean original) {
        if (original) {
            return true;
        }
        ModConfig shieldCfg = HideArmorMod.activeShieldConfig;
        if (shieldCfg != null && shieldCfg.shieldOpacity > 0.0f && shieldCfg.shieldOpacity < 1.0f) {
            return true;
        }
        ModConfig headCfg = HideArmorMod.activeHeadConfig;
        if (headCfg != null && headCfg.skullsAndBlocksOpacity > 0.0f && headCfg.skullsAndBlocksOpacity < 1.0f) {
            return true;
        }
        return false;
    }

    @WrapOperation(
            method = "submitModel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/feature/phase/FeatureRenderPhase;submit(Lnet/minecraft/client/renderer/feature/submit/SubmitNode;)V"
            )
    )
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void wrapModelSubmit(FeatureRenderPhase phase, SubmitNode submit, Operation<Void> original) {
        if (!(submit instanceof ModelFeatureRenderer.Submit<?> modelSubmit)) {
            original.call(phase, submit);
            return;
        }

        ModConfig shieldCfg = HideArmorMod.activeShieldConfig;
        if (shieldCfg != null && modelSubmit.model() instanceof ShieldModel
                && shieldCfg.shieldOpacity > 0.0f && shieldCfg.shieldOpacity < 1.0f) {
            int alpha = Math.max(0, Math.min(255, Math.round(shieldCfg.shieldOpacity * 255.0f)));
            int modifiedColor = (modelSubmit.tintedColor() & 0x00FFFFFF) | (alpha << 24);

            // 26.3: shield submits use sprite-backed cutout types and never call
            // Model.renderType(Identifier), so ShieldEntityModelMixin can't swap them.
            // Swap non-patterned-glint shield submits to entityTranslucent on the shield atlas.
            RenderType translucentType = modelSubmit.renderType();
            if (!translucentType.equals(RenderTypes.patternedShieldGlint())) {
                translucentType = RenderTypes.entityTranslucent(Sheets.SHIELD_BASE.atlasLocation());
            }

            var modified = new ModelFeatureRenderer.Submit(
                    translucentType, modelSubmit.pose(), modelSubmit.model(), modelSubmit.state(),
                    modelSubmit.lightCoords(), modelSubmit.overlayCoords(), modifiedColor,
                    modelSubmit.uvMapping(), modelSubmit.sheetedDecalPose()
            );

            original.call(phase, (SubmitNode) modified);
            return;
        }

        ModConfig headCfg = HideArmorMod.activeHeadConfig;
        if (headCfg != null && modelSubmit.model() instanceof SkullModelBase
                && headCfg.skullsAndBlocksOpacity > 0.0f && headCfg.skullsAndBlocksOpacity < 1.0f) {
            int alpha = Math.max(0, Math.min(255, Math.round(headCfg.skullsAndBlocksOpacity * 255.0f)));
            int modifiedColor = (modelSubmit.tintedColor() & 0x00FFFFFF) | (alpha << 24);

            var modified = new ModelFeatureRenderer.Submit(
                    modelSubmit.renderType(), modelSubmit.pose(), modelSubmit.model(), modelSubmit.state(),
                    modelSubmit.lightCoords(), modelSubmit.overlayCoords(), modifiedColor,
                    modelSubmit.uvMapping(), modelSubmit.sheetedDecalPose()
            );

            original.call(phase, (SubmitNode) modified);
            return;
        }

        original.call(phase, submit);
    }

    @Inject(
            method = "submitItem(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;III[ILnet/minecraft/client/resources/model/geometry/ItemQuads;Lnet/minecraft/client/renderer/item/ItemStackRenderState$FoilType;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onSubmitHeadItem(
            PoseStack poseStack, ItemDisplayContext displayContext, int lightCoords, int overlayCoords,
            int outlineColor, int[] tintLayers, ItemQuads quads, ItemStackRenderState.FoilType foilType,
            CallbackInfo ci) {
        ModConfig headCfg = HideArmorMod.activeHeadConfig;
        if (headCfg == null || headCfg.skullsAndBlocksOpacity <= 0.0f || headCfg.skullsAndBlocksOpacity >= 1.0f) {
            return;
        }

        PoseStack.Pose poseCopy = poseStack.last().copy();
        if (!quads.all().isEmpty()) {
            ItemFeatureRenderer.Submit submit = new ItemFeatureRenderer.Submit(
                    poseCopy, displayContext, lightCoords, overlayCoords, 0, tintLayers, quads.all(), foilType);
            HideArmorMod.HEAD_ITEM_OPACITIES.put(submit, headCfg.skullsAndBlocksOpacity);
            this.translucentBlocksAndItems.submit(submit);
        }
        if (outlineColor != 0) {
            this.outline.submit(new ItemFeatureRenderer.Submit(
                    poseCopy, displayContext, 0xF000F0, OverlayTexture.NO_OVERLAY, outlineColor,
                    ItemStackRenderState.LayerRenderState.EMPTY_TINTS, quads.all(),
                    ItemStackRenderState.FoilType.NONE));
        }
        ci.cancel();
    }
}
