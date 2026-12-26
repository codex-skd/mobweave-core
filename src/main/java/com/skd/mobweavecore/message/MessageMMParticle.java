// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.21.1).
package com.skd.mobweavecore.message;

import com.skd.mobweavecore.MobweaveCore;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.network.CustomPayloadEvent;

/**
 * Spawns a configurable amount of particles on the client. Ported from {@code MessageMMParticle}.
 * The original integer particle id is replaced by the registry id of the particle type.
 */
public class MessageMMParticle implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageMMParticle> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(MobweaveCore.MODID, "particle"));

    public static final StreamCodec<FriendlyByteBuf, MessageMMParticle> STREAM_CODEC = StreamCodec.of(
            (buf, message) -> message.write(buf),
            MessageMMParticle::new);

    private final ResourceLocation particle;
    private final int amount;
    private final int block;
    private final float x;
    private final float y;
    private final float z;
    private final double xVel;
    private final double yVel;
    private final double zVel;

    public MessageMMParticle(FriendlyByteBuf buf) {
        this.particle = buf.readResourceLocation();
        this.amount = buf.readVarInt();
        this.block = buf.readVarInt();
        this.x = buf.readFloat();
        this.y = buf.readFloat();
        this.z = buf.readFloat();
        this.xVel = buf.readDouble();
        this.yVel = buf.readDouble();
        this.zVel = buf.readDouble();
    }

    public MessageMMParticle(ResourceLocation particle, int amount, float x, float y, float z, double xVelocity,
            double yVelocity, double zVelocity, int blockID) {
        this.particle = particle;
        this.amount = amount;
        this.block = blockID;
        this.x = x;
        this.y = y;
        this.z = z;
        this.xVel = xVelocity;
        this.yVel = yVelocity;
        this.zVel = zVelocity;
    }

    public MessageMMParticle(ParticleType<?> particle, int amount, float x, float y, float z, double xVelocity,
            double yVelocity, double zVelocity) {
        this(BuiltInRegistries.PARTICLE_TYPE.getKey(particle), amount, x, y, z, xVelocity, yVelocity, zVelocity, 0);
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeResourceLocation(this.particle);
        buf.writeVarInt(this.amount);
        buf.writeVarInt(this.block);
        buf.writeFloat(this.x);
        buf.writeFloat(this.y);
        buf.writeFloat(this.z);
        buf.writeDouble(this.xVel);
        buf.writeDouble(this.yVel);
        buf.writeDouble(this.zVel);
    }

    public ResourceLocation getParticle() {
        return this.particle;
    }

    public int getAmount() {
        return this.amount;
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(MessageMMParticle message, CustomPayloadEvent.Context context) {
        // Forge consumerMainThread already runs the handler on the client main thread.
        if (message.amount <= 0) {
            return;
        }

        if (!(BuiltInRegistries.PARTICLE_TYPE.get(message.particle) instanceof SimpleParticleType simple)) {
            // TODO(verify): the original could also spawn block particles through a block id.
            return;
        }

        Level level = Minecraft.getInstance().player.level();
        RandomSource random = level.getRandom();

        for (int i = 0; i < message.amount; i++) {
            level.addParticle(simple,
                    message.x + (random.nextFloat() - random.nextFloat()),
                    message.y,
                    message.z + (random.nextFloat() - random.nextFloat()),
                    message.xVel, message.yVel, message.zVel);
        }
    }
}
