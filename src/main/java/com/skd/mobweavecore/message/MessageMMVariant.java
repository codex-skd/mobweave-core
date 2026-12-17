// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.message;

import java.util.UUID;

import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.common.capabilities.IVariantEntity;
import com.skd.mobweavecore.common.capabilities.VariantEntityHandler;
import com.skd.mobweavecore.core.MWRegistries;
import com.skd.mobweavecore.util.EntityUtil;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Sends the variant index of an entity to the client. Ported from {@code MessageMMVariant}.
 */
public class MessageMMVariant implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageMMVariant> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(MobweaveCore.MODID, "variant"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageMMVariant> STREAM_CODEC = StreamCodec.of(
            (buf, message) -> message.write(buf),
            MessageMMVariant::new);

    private final String entityId;
    private final int variantId;

    public MessageMMVariant(RegistryFriendlyByteBuf buf) {
        this.entityId = buf.readUtf();
        this.variantId = buf.readVarInt();
    }

    public MessageMMVariant(String entityInID, int variantId) {
        this.entityId = entityInID;
        this.variantId = variantId;
    }

    private void write(RegistryFriendlyByteBuf buf) {
        buf.writeUtf(this.entityId);
        buf.writeVarInt(this.variantId);
    }

    public String getEntityId() {
        return this.entityId;
    }

    public int getVariantId() {
        return this.variantId;
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(MessageMMVariant message, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            if (message.entityId.isEmpty()) {
                return;
            }

            Entity entity = EntityUtil.getLoadedEntityByUUID(UUID.fromString(message.entityId), context.player().level());

            if (entity == null) {
                return;
            }

            VariantEntityHandler data = entity.getAttached(MWRegistries.VARIANT);
            data.setVariant(message.variantId);

            if (entity instanceof IVariantEntity variant) {
                variant.setVariant(message.variantId);
            }
        });
    }
}
