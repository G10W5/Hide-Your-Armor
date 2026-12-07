package com.glow.hidearmor;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Network packet that broadcasts a player's opacity config to other clients.
 * Sent C2S when joining a server or saving config (if multiplayer sync is enabled).
 * The server caches and relays it S2C to other connected clients that have the mod.
 */
public record PlayerConfigPayload(
        UUID playerUuid,
        float helmetOpacity,
        float chestplateOpacity,
        float leggingsOpacity,
        float bootsOpacity,
        float shieldOpacity,
        float elytraOpacity,
        float skullsAndBlocksOpacity,
        float capeOpacity,
        float trimOpacity,
        boolean showGlintHelmet,
        boolean showGlintChestplate,
        boolean showGlintLeggings,
        boolean showGlintBoots,
        boolean showGlintShield) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<PlayerConfigPayload> ID = new CustomPacketPayload.Type<>(
            Identifier.fromNamespaceAndPath("hidearmor", "sync"));

    public static final StreamCodec<FriendlyByteBuf, PlayerConfigPayload> CODEC = StreamCodec
            .ofMember(PlayerConfigPayload::encode, PlayerConfigPayload::decode);

    private static void encode(PlayerConfigPayload payload, FriendlyByteBuf buf) {
        buf.writeUUID(payload.playerUuid);
        buf.writeFloat(payload.helmetOpacity);
        buf.writeFloat(payload.chestplateOpacity);
        buf.writeFloat(payload.leggingsOpacity);
        buf.writeFloat(payload.bootsOpacity);
        buf.writeFloat(payload.shieldOpacity);
        buf.writeFloat(payload.elytraOpacity);
        buf.writeFloat(payload.skullsAndBlocksOpacity);
        buf.writeFloat(payload.capeOpacity);
        buf.writeFloat(payload.trimOpacity);
        buf.writeBoolean(payload.showGlintHelmet);
        buf.writeBoolean(payload.showGlintChestplate);
        buf.writeBoolean(payload.showGlintLeggings);
        buf.writeBoolean(payload.showGlintBoots);
        buf.writeBoolean(payload.showGlintShield);
    }

    private static PlayerConfigPayload decode(FriendlyByteBuf buf) {
        return new PlayerConfigPayload(
                buf.readUUID(),
                ModConfig.clampOpacity(buf.readFloat()),
                ModConfig.clampOpacity(buf.readFloat()),
                ModConfig.clampOpacity(buf.readFloat()),
                ModConfig.clampOpacity(buf.readFloat()),
                ModConfig.clampOpacity(buf.readFloat()),
                ModConfig.clampOpacity(buf.readFloat()),
                ModConfig.clampOpacity(buf.readFloat()),
                ModConfig.clampOpacity(buf.readFloat()),
                ModConfig.clampOpacity(buf.readFloat()),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean());
    }

    /** Convert a ModConfig to a payload for the given player UUID. */
    public static PlayerConfigPayload from(UUID uuid, ModConfig config) {
        return new PlayerConfigPayload(
                uuid,
                ModConfig.clampOpacity(config.helmetOpacity),
                ModConfig.clampOpacity(config.chestplateOpacity),
                ModConfig.clampOpacity(config.leggingsOpacity),
                ModConfig.clampOpacity(config.bootsOpacity),
                ModConfig.clampOpacity(config.shieldOpacity),
                ModConfig.clampOpacity(config.elytraOpacity),
                ModConfig.clampOpacity(config.skullsAndBlocksOpacity),
                ModConfig.clampOpacity(config.capeOpacity),
                ModConfig.clampOpacity(config.trimOpacity),
                config.showGlintHelmet,
                config.showGlintChestplate,
                config.showGlintLeggings,
                config.showGlintBoots,
                config.showGlintShield);
    }

    /** Return a fully-visible reset payload for the given player UUID. */
    public static PlayerConfigPayload fullyVisible(UUID uuid) {
        return new PlayerConfigPayload(
                uuid,
                1.0f, 1.0f, 1.0f, 1.0f, 1.0f,
                1.0f, 1.0f, 1.0f, 1.0f,
                true, true, true, true, true);
    }

    /** Return a copy of this payload with the authoritative player UUID stamped by the server. */
    public PlayerConfigPayload withPlayerUuid(UUID uuid) {
        return new PlayerConfigPayload(
                uuid,
                this.helmetOpacity,
                this.chestplateOpacity,
                this.leggingsOpacity,
                this.bootsOpacity,
                this.shieldOpacity,
                this.elytraOpacity,
                this.skullsAndBlocksOpacity,
                this.capeOpacity,
                this.trimOpacity,
                this.showGlintHelmet,
                this.showGlintChestplate,
                this.showGlintLeggings,
                this.showGlintBoots,
                this.showGlintShield);
    }

    /** Convert this payload into a ModConfig snapshot. */
    public ModConfig toConfig() {
        ModConfig cfg = new ModConfig();
        cfg.helmetOpacity = this.helmetOpacity;
        cfg.chestplateOpacity = this.chestplateOpacity;
        cfg.leggingsOpacity = this.leggingsOpacity;
        cfg.bootsOpacity = this.bootsOpacity;
        cfg.shieldOpacity = this.shieldOpacity;
        cfg.elytraOpacity = this.elytraOpacity;
        cfg.skullsAndBlocksOpacity = this.skullsAndBlocksOpacity;
        cfg.capeOpacity = this.capeOpacity;
        cfg.trimOpacity = this.trimOpacity;
        cfg.showGlintHelmet = this.showGlintHelmet;
        cfg.showGlintChestplate = this.showGlintChestplate;
        cfg.showGlintLeggings = this.showGlintLeggings;
        cfg.showGlintBoots = this.showGlintBoots;
        cfg.showGlintShield = this.showGlintShield;
        return cfg;
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
