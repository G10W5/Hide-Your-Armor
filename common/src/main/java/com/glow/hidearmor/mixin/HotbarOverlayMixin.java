package com.glow.hidearmor.mixin;

import com.glow.hidearmor.HideArmorMod;
import com.glow.hidearmor.ShieldBlockingOverlay;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class HotbarOverlayMixin {

    /**
     * After the hotbar is drawn, overlay the blocking animation on whichever
     * shield slot (main hand or offhand) is actively blocking. The overlay alpha
     * scales proportionally with how hidden the shield is (fully opaque at 0%
     * shield opacity, invisible at 25%+ shield opacity).
     */
    @Inject(method = "extractItemHotbar", at = @At("RETURN"))
    private void onAfterHotbar(GuiGraphicsExtractor ctx, DeltaTracker tracker, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) return;

        float shieldOpacity = HideArmorMod.getShieldOpacity();
        if (shieldOpacity >= 0.25f) return;

        if (!mc.player.isBlocking()) return;

        InteractionHand usedHand = mc.player.getUsedItemHand();
        ItemStack activeStack = mc.player.getItemInHand(usedHand);
        if (!activeStack.is(Items.SHIELD)) return;

        float progress = ShieldBlockingOverlay.getProgress();
        if (progress < 0) return;

        // --- Hotbar layout (vanilla constants) ---
        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();

        int slotX;
        if (usedHand == InteractionHand.OFF_HAND) {
            boolean leftHand = mc.options.mainHand().get() == HumanoidArm.LEFT;
            slotX = leftHand ? (screenW / 2 + 91 + 3) : (screenW / 2 - 91 - 29 + 3);
        } else {
            int selectedSlot = mc.player.getInventory().getSelectedSlot();
            slotX = screenW / 2 - 91 + 3 + selectedSlot * 20;
        }
        int slotY = screenH - 23 + 3;

        int itemW = 16;
        int itemH = 16;

        // Proportional alpha: at 0% shield opacity -> full overlay, at 25% -> no overlay
        float overlayStrength = 1.0f - (shieldOpacity / 0.25f);
        int overlayAlpha = (int) (overlayStrength * 0xAA);

        // Sweep from top: progress goes 0->1 as the dark bar fills downward
        int sweepH = (int) (itemH * progress);

        if (sweepH > 0) {
            int overlayColor = (overlayAlpha << 24) | 0x000000;
            ctx.fill(slotX, slotY, slotX + itemW, slotY + sweepH, overlayColor);
        }

        // Bright leading edge line, also scaled by overlay strength
        if (sweepH < itemH) {
            int edgeAlpha = (int) (overlayStrength * 0xCC);
            int edgeColor = (edgeAlpha << 24) | 0xFFFFFF;
            ctx.fill(slotX, slotY + sweepH, slotX + itemW, slotY + sweepH + 1, edgeColor);
        }
    }
}
