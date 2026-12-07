package com.glow.hidearmor.mixin;

import com.glow.hidearmor.LocalPlayerTracker;
import com.glow.hidearmor.ModConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.wildfire.api.IGenderArmor;
import com.wildfire.client.physics.BreastPhysics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Compat mixin for Wildfire's Female Gender Mod.
 * When a player's chestplate opacity is 0% (fully invisible), overrides armor
 * tightness to 0 in BreastPhysics.update() for that player only.
 */
@Pseudo
@Mixin(BreastPhysics.class)
public class BreastPhysicsCompatMixin {

    @WrapOperation(
        method = "update(Lnet/minecraft/world/entity/LivingEntity;Lcom/wildfire/api/IGenderArmor;)V",
        at = @At(value = "INVOKE", target = "Lcom/wildfire/api/IGenderArmor;tightness()F", ordinal = 0),
        remap = false
    )
    private float overrideTightness(IGenderArmor armor, Operation<Float> original,
            LivingEntity entity, IGenderArmor argArmor) {
        if (entity instanceof AbstractClientPlayer player) {
            Minecraft mc = Minecraft.getInstance();
            ModConfig cfg = LocalPlayerTracker.getConfigForPlayer(
                    player.getUUID(), mc.player != null && player.getId() == mc.player.getId());
            if (cfg != null && cfg.chestplateOpacity <= 0.0f) {
                return 0f;
            }
        }
        return original.call(armor);
    }
}
