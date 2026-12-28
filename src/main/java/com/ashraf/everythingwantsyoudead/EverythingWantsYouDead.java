package com.ashraf.everythingwantsyoudead;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EverythingWantsYouDead implements ModInitializer {
    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 20 != 0) return;
            for (ServerWorld world : server.getWorlds()) {
                for (ServerPlayerEntity player : world.getPlayers()) {
                    if (player.isCreative() || player.isSpectator()) continue;
                    attack(world, player);
                }
            }
        });
    }

    private void attack(ServerWorld world, ServerPlayerEntity player) {
        for (AnimalEntity animal : world.getEntitiesByClass(
                AnimalEntity.class, player.getBoundingBox().expand(12), Entity::isAlive)) {
            animal.getNavigation().startMovingTo(player, 1.4);
            if (animal.squaredDistanceTo(player) < 4) {
                player.damage(world, world.getDamageSources().mobAttack(animal), 2.0f);
            }
        }

        BlockPos pos = player.getBlockPos();
        int roll = world.getRandom().nextInt(60);

        if (roll == 0 && world.isSkyVisible(pos)) {
            EntityType.LIGHTNING_BOLT.spawn(world, pos, SpawnReason.EVENT);
        } else if (roll == 1 && world.getBlockState(pos.up(8)).isAir()) {
            FallingBlockEntity anvil = FallingBlockEntity.spawnFromBlock(
                    world, pos.up(8), Blocks.ANVIL.getDefaultState());
            anvil.setHurtEntities(2.0f, 40);
        } else if (roll == 2) {
            world.createExplosion(null, player.getX(), player.getY(), player.getZ(),
                    1.5f, World.ExplosionSourceType.NONE);
        }
    }
}
