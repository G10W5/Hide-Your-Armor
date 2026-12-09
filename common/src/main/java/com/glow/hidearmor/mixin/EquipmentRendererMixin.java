package com.glow.hidearmor.mixin;

import com.glow.hidearmor.LocalPlayerTracker;
import com.glow.hidearmor.ModConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.Equippable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EquipmentLayerRenderer.class)
public class EquipmentRendererMixin {

    /**
     * Set by modifyTrimLayer when the trim RenderType is built, read-and-cleared by
     * injectAlphaToSubmitModel. The trim submitModel call always immediately follows
     * its armorTrim() call on the render thread, so this reliably tags trim submits.
     */
    private static final ThreadLocal<Boolean> TRIM_SUBMIT = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private float getOpacity(ItemStack stack) {
        ModConfig cfg = LocalPlayerTracker.getConfigForCurrentPlayer();
        if (cfg == null)
            return 1.0f;

        if (stack == null || stack.isEmpty())
            return 1.0f;

        if (stack.is(Items.SHIELD)) {
            return cfg.shieldOpacity;
        }

        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null)
            return 1.0f;
        EquipmentSlot slot = equippable.slot();
        if (slot == null)
            return 1.0f;

        // Elytra uses its own slider (supports multiplayer via per-player cache)
        if (stack.is(Items.ELYTRA))
            return cfg.elytraOpacity;

        return switch (slot) {
            case HEAD -> cfg.helmetOpacity;
            case CHEST -> cfg.chestplateOpacity;
            case LEGS -> cfg.leggingsOpacity;
            case FEET -> cfg.bootsOpacity;
            case OFFHAND -> cfg.shieldOpacity;
            default -> 1.0f;
        };
    }

    private boolean getShowGlint(ItemStack stack) {
        ModConfig cfg = LocalPlayerTracker.getConfigForCurrentPlayer();
        if (cfg == null)
            return true;

        if (stack == null || stack.isEmpty())
            return true;

        if (stack.is(Items.SHIELD)) {
            return cfg.showGlintShield;
        }

        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null)
            return true;
        EquipmentSlot slot = equippable.slot();
        if (slot == null)
            return true;

        return switch (slot) {
            case HEAD -> cfg.showGlintHelmet;
            case CHEST -> cfg.showGlintChestplate;
            case LEGS -> cfg.showGlintLeggings;
            case FEET -> cfg.showGlintBoots;
            case OFFHAND -> cfg.showGlintShield;
            default -> true;
        };
    }

    @WrapOperation(
        method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)I",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;hasFoil()Z")
    )
    private boolean wrapHasFoil(ItemStack stack, Operation<Boolean> original) {
        return getShowGlint(stack) && original.call(stack);
    }

    @WrapOperation(
        method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)I",
        at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;armorCutoutNoCull(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;armorCutoutNoCullGlint(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;")
        }
    )
    private RenderType modifyArmorLayer(Identifier texture, Operation<RenderType> original,
            EquipmentClientInfo.LayerType layerType, ResourceKey<?> asset, Model<?> model, Object state, ItemStack stack) {
        float opacity = getOpacity(stack);
        if (opacity < 1.0f && opacity > 0.0f) {
            // 26.3 removed RenderTypes.armorTranslucent — entityTranslucent blends the same way
            return RenderTypes.entityTranslucent(texture);
        }
        return original.call(texture);
    }

    @WrapOperation(
        method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)I",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;armorTrim(Lnet/minecraft/resources/Identifier;Z)Lnet/minecraft/client/renderer/rendertype/RenderType;")
    )
    private RenderType modifyTrimLayer(Identifier texture, boolean decal, Operation<RenderType> original,
            EquipmentClientInfo.LayerType layerType, ResourceKey<?> asset, Model<?> model, Object state, ItemStack stack) {
        // Tag the following submitModel call as a trim submit for injectAlphaToSubmitModel
        TRIM_SUBMIT.set(Boolean.TRUE);
        ModConfig cfg = LocalPlayerTracker.getConfigForCurrentPlayer();
        if (cfg == null) {
            return original.call(texture, decal);
        }
        float armorOpacity = getOpacity(stack);
        float effectiveTrimOpacity = armorOpacity * cfg.trimOpacity;
        if (effectiveTrimOpacity > 0.0f && effectiveTrimOpacity < 1.0f) {
            return RenderTypes.entityTranslucent(texture);
        }
        return original.call(texture, decal);
    }

    @WrapOperation(
        method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)I",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/UvMapping;I)V")
    )
    private <S> void injectAlphaToSubmitModel(
            OrderedSubmitNodeCollector queue, Model<? super S> model, S state, PoseStack matrices, RenderType layer,
            int light, int overlay, int color, UvMapping uvMapping, int outlineColor,
            Operation<Void> original,
            EquipmentClientInfo.LayerType layerType, ResourceKey<?> asset, Model<?> fallbackModel, Object fallbackState,
            ItemStack stack) {
        float opacity = getOpacity(stack);

        // Trim submit tagged by modifyTrimLayer (fallback: legacy texture-path check)
        boolean isTrimLayer = Boolean.TRUE.equals(TRIM_SUBMIT.get())
                || layer.toString().toLowerCase().contains("trim");
        TRIM_SUBMIT.remove();
        if (isTrimLayer) {
            ModConfig cfg = LocalPlayerTracker.getConfigForCurrentPlayer();
            if (cfg == null) {
                original.call(queue, model, state, matrices, layer, light, overlay, color, uvMapping, outlineColor);
                return;
            }
            float effectiveTrimOpacity = opacity * cfg.trimOpacity;
            if (effectiveTrimOpacity <= 0.0f)
                return; // trims or underlying armor invisible
            if (effectiveTrimOpacity < 1.0f) {
                int trimAlpha = Math.max(0, Math.min(255, Math.round(ARGB.alpha(color) * effectiveTrimOpacity)));
                int modifiedColor = ARGB.color(trimAlpha, ARGB.red(color), ARGB.green(color), ARGB.blue(color));
                original.call(queue, model, state, matrices, layer, light, overlay, modifiedColor, uvMapping, outlineColor);
                return;
            }
            original.call(queue, model, state, matrices, layer, light, overlay, color, uvMapping, outlineColor);
            return;
        }

        if (opacity <= 0.0f)
            return; // invisible (also suppresses trimmedArmorGlint when armor is hidden)

        // Skip inner layer for translucent chestplate to avoid overlap artifacts
        if (opacity < 1.0f && layerType == EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS) {
            Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
            if (equippable != null && equippable.slot() == EquipmentSlot.CHEST)
                return;
        }

        int modifiedColor = color;
        if (opacity < 1.0f) {
            int alpha = Math.max(0, Math.min(255, Math.round(ARGB.alpha(color) * opacity)));
            modifiedColor = ARGB.color(alpha, ARGB.red(color), ARGB.green(color),
                    ARGB.blue(color));
        }
        original.call(queue, model, state, matrices, layer, light, overlay, modifiedColor, uvMapping, outlineColor);
    }

    @Inject(
        method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)I",
        at = @At("RETURN")
    )
    private void onRenderLayersReturn(CallbackInfoReturnable<Integer> cir) {
        TRIM_SUBMIT.remove();
    }
}
