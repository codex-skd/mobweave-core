// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.20.1).
package com.skd.mobweavecore.message;

import java.util.UUID;

import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.common.capabilities.IVariantEntity;
import com.skd.mobweavecore.common.capabilities.VariantEntityHandler;
import com.skd.mobweavecore.core.MWRegistries;
import com.skd.mobweavecore.network.MMPacket;
import com.skd.mobweavecore.util.EntityUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/**
 * Sends the variant index of an entity to the client. Ported from {@code MessageMMVariant}.
 */
public class MessageMMVariant implements MMPacket {

    public static final ResourceLocation CHANNEL = new ResourceLocation(MobweaveCore.MODID, "variant");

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

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(this.entityId);
        buf.writeVarInt(this.variantId);
    }

    @Override
    public ResourceLocation getChannel() {
        return CHANNEL;
    }

    public String getEntityId() {
        return this.entityId;
    }

    public int getVariantId() {
        return this.variantId;
    }

    public static void handle(MessageMMVariant message, Minecraft client) {
        if (message.entityId.isEmpty() || client.player == null) {
            return;
        }

        Entity entity = EntityUtil.getLoadedEntityByUUID(UUID.fromString(message.entityId), client.player.level());

        if (entity == null) {
            return;
        }

        VariantEntityHandler data = entity.getAttachedOrCreate(MWRegistries.VARIANT);
        data.setVariant(message.variantId);

        if (entity instanceof IVariantEntity variant) {
            variant.setVariant(message.variantId);
        }
    }
}
