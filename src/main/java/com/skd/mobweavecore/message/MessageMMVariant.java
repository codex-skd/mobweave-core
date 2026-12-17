// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.message;

import java.util.UUID;
import java.util.function.Supplier;

import com.skd.mobweavecore.common.capabilities.CapabilityVariantEntity;
import com.skd.mobweavecore.common.capabilities.IVariantEntity;
import com.skd.mobweavecore.common.capabilities.VariantEntityHandler;
import com.skd.mobweavecore.util.EntityUtil;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

/**
 * Sends the variant index of an entity to the client. Ported from {@code MessageMMVariant}.
 */
public class MessageMMVariant {

    private final String entityId;
    private final int variantId;

    public MessageMMVariant(FriendlyByteBuf buf) {
        this.entityId = buf.readUtf();
        this.variantId = buf.readVarInt();
    }

    public MessageMMVariant(String entityInID, int variantId) {
        this.entityId = entityInID;
        this.variantId = variantId;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(this.entityId);
        buf.writeVarInt(this.variantId);
    }

    public static void encode(MessageMMVariant message, FriendlyByteBuf buf) {
        message.write(buf);
    }

    public static MessageMMVariant decode(FriendlyByteBuf buf) {
        return new MessageMMVariant(buf);
    }

    public String getEntityId() {
        return this.entityId;
    }

    public int getVariantId() {
        return this.variantId;
    }

    public static void handle(MessageMMVariant message, Supplier<NetworkEvent.Context> context) {
        // consumerMainThread already runs the handler on the client main thread.
        if (message.entityId.isEmpty()) {
            return;
        }

        Entity entity = EntityUtil.getLoadedEntityByUUID(UUID.fromString(message.entityId), net.minecraft.client.Minecraft.getInstance().player.level());

        if (entity == null) {
            return;
        }

        VariantEntityHandler data = CapabilityVariantEntity.getCapability(entity);
        data.setVariant(message.variantId);

        if (entity instanceof IVariantEntity variant) {
            variant.setVariant(message.variantId);
        }
    }
}
