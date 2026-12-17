// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.message;

import java.util.UUID;
import java.util.function.Supplier;

import com.skd.mobweavecore.common.capabilities.CapabilityTameableEntity;
import com.skd.mobweavecore.common.capabilities.ITameableEntity;
import com.skd.mobweavecore.common.capabilities.TameableEntityHandler;
import com.skd.mobweavecore.util.EntityUtil;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

/**
 * Tells the client that an entity is tamed, who owns it and which follow state it uses.
 * Ported from {@code MessageMMTameable}.
 */
public class MessageMMTameable {

    private final String entityId;
    private final String ownerId;
    private final int followState;

    public MessageMMTameable(FriendlyByteBuf buf) {
        this.entityId = buf.readUtf();
        this.ownerId = buf.readUtf();
        this.followState = buf.readVarInt();
    }

    public MessageMMTameable(String entityInID, String summonerInID, int followState) {
        this.entityId = entityInID;
        this.ownerId = summonerInID;
        this.followState = followState;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(this.entityId);
        buf.writeUtf(this.ownerId);
        buf.writeVarInt(this.followState);
    }

    public static void encode(MessageMMTameable message, FriendlyByteBuf buf) {
        message.write(buf);
    }

    public static MessageMMTameable decode(FriendlyByteBuf buf) {
        return new MessageMMTameable(buf);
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

    public static void handle(MessageMMTameable message, Supplier<NetworkEvent.Context> context) {
        // consumerMainThread already runs the handler on the client main thread.
        if (message.entityId.isEmpty() || message.ownerId.isEmpty()) {
            return;
        }

        Entity entity = EntityUtil.getLoadedEntityByUUID(UUID.fromString(message.entityId), net.minecraft.client.Minecraft.getInstance().player.level());

        if (entity == null) {
            return;
        }

        TameableEntityHandler data = CapabilityTameableEntity.getCapability(entity);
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
        // capability no longer needs that for entities that do not use the vanilla system.
    }
}
