// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.message;

import java.util.UUID;

import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.common.capabilities.ITameableEntity;
import com.skd.mobweavecore.common.capabilities.TameableEntityHandler;
import com.skd.mobweavecore.core.MWRegistries;
import com.skd.mobweavecore.util.EntityUtil;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Tells the client that an entity is tamed, who owns it and which follow state it uses.
 * Ported from {@code MessageMMTameable}.
 */
public class MessageMMTameable implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageMMTameable> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(MobweaveCore.MODID, "tameable"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageMMTameable> STREAM_CODEC = StreamCodec.of(
            (buf, message) -> message.write(buf),
            MessageMMTameable::new);

    private final String entityId;
    private final String ownerId;
    private final int followState;

    public MessageMMTameable(RegistryFriendlyByteBuf buf) {
        this.entityId = buf.readUtf();
        this.ownerId = buf.readUtf();
        this.followState = buf.readVarInt();
    }

    public MessageMMTameable(String entityInID, String summonerInID, int followState) {
        this.entityId = entityInID;
        this.ownerId = summonerInID;
        this.followState = followState;
    }

    private void write(RegistryFriendlyByteBuf buf) {
        buf.writeUtf(this.entityId);
        buf.writeUtf(this.ownerId);
        buf.writeVarInt(this.followState);
    }

    public String getEntityId() {
        return this.entityId;
    }

    public String getOwnerId() {
        return this.ownerId;
    }

    public int getFollowState() {
        return this.followState;
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(MessageMMTameable message, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            if (message.entityId.isEmpty() || message.ownerId.isEmpty()) {
                return;
            }

            Entity entity = EntityUtil.getLoadedEntityByUUID(UUID.fromString(message.entityId), context.player().level());

            if (entity == null) {
                return;
            }

            TameableEntityHandler data = entity.getAttached(MWRegistries.TAMEABLE);
            data.setTamed(true);
            data.setOwner(UUID.fromString(message.ownerId));
            data.setFollowState(message.followState);

            if (entity instanceof ITameableEntity tameable) {
                tameable.setTamed(true);
                tameable.setOwner(UUID.fromString(message.ownerId));
                tameable.setFollowState(message.followState);
            }

            // TODO(verify): the original also copied the owner into the vanilla tame keys
            // (Owner/OwnerUUID/Tame/Tamed) through writeToNBT/readFromNBT; the generic
            // attachment no longer needs that for entities that do not use the vanilla system.
        });
    }
}
