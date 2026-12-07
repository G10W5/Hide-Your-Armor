package com.glow.hidearmor.mixin;

import com.glow.hidearmor.HideArmorMod;
import com.glow.hidearmor.ModConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/**
 * Records worn head ItemSubmits on MC 26.1.2 so ItemFeatureRendererMixin can render them translucent.
 * Conditionally enabled by HideArmorMixinPlugin only when SubmitNodeStorage$ItemSubmit exists.
 */
@Mixin(SubmitNodeCollection.class)
public class SubmitHeadItem261Mixin {

    @WrapOperation(
        method = "submitItem(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;III[ILjava/util/List;Lnet/minecraft/client/renderer/item/ItemStackRenderState$FoilType;)V",
        at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z")
    )
    private boolean hidearmor$wrapHeadItemAdd(
            List<SubmitNodeStorage.ItemSubmit> list, Object element, Operation<Boolean> original) {
        ModConfig headCfg = HideArmorMod.activeHeadConfig;
        if (headCfg != null && headCfg.skullsAndBlocksOpacity > 0.0f && headCfg.skullsAndBlocksOpacity < 1.0f
                && element instanceof SubmitNodeStorage.ItemSubmit itemSubmit) {
            HideArmorMod.HEAD_ITEM_OPACITIES.put(itemSubmit, headCfg.skullsAndBlocksOpacity);
        }
        return original.call(list, element);
    }
}
