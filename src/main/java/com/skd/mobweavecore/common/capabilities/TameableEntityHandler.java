// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.common.capabilities;

import java.util.UUID;

import javax.annotation.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skd.mobweavecore.util.EntityUtil;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;

/**
 * Mutable tameable data attached to entities through the {@code mobweave_core:tameable}
 * data attachment. Replaces the Forge capability of the original mod.
 *
 * @author Daveyx0
 */
@AutoRegisterCapability
public class TameableEntityHandler implements ITameableEntity {

    public static final MapCodec<TameableEntityHandler> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.optionalFieldOf("OwnerUUID", "").forGetter(handler -> handler.ownerID == null ? "" : handler.ownerID.toString()),
            Codec.BOOL.optionalFieldOf("Tamed", false).forGetter(handler -> handler.isTamed),
            Codec.INT.optionalFieldOf("FollowState", 0).forGetter(handler -> handler.followState)
    ).apply(instance, TameableEntityHandler::fromCodec));

    protected UUID ownerID;
    protected boolean isTamed;
    protected int followState;

    public TameableEntityHandler() {
        this.ownerID = null;
        this.isTamed = false;
        this.followState = 0;
    }

    public TameableEntityHandler(UUID id) {
        this.ownerID = id;
        this.isTamed = true;
        this.followState = 0;
    }

    private static TameableEntityHandler fromCodec(String owner, boolean tamed, int followState) {
        TameableEntityHandler handler = new TameableEntityHandler();

        if (!owner.isEmpty()) {
            try {
                handler.ownerID = UUID.fromString(owner);
                handler.isTamed = tamed;
            } catch (IllegalArgumentException exception) {
                handler.isTamed = false;
            }
        }

        handler.followState = followState;
        return handler;
    }

    @Override
    @Nullable
    public LivingEntity getOwner(LivingEntity entityIn) {
        try {
            UUID uuid = this.getOwnerId();

            if (uuid == null) {
                return null;
            }

            Level level = entityIn.level();

            if (level.getServer() != null) {
                Player player = level.getServer().getPlayerList().getPlayer(uuid);

                if (player != null) {
                    return player;
                }
            } else {
                Player player = level.getPlayerByUUID(uuid);

                if (player != null) {
                    return player;
                }
            }

            return EntityUtil.getLoadedEntityByUUID(uuid, level);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    public boolean isOwner(LivingEntity thisEntity, LivingEntity entityIn) {
        return entityIn == this.getOwner(thisEntity);
    }

    @Override
    public void setOwner(UUID id) {
        this.ownerID = id;
    }

    @Override
    public boolean isTamed() {
        return this.isTamed;
    }

    @Override
    public void setTamed(boolean set) {
        this.isTamed = set;
    }

    @Override
    public UUID getOwnerId() {
        return this.ownerID;
    }

    @Override
    public int getFollowState() {
        return this.followState;
    }

    @Override
    public void setFollowState(int set) {
        this.followState = set;
    }
}
