package com.example.darkrelics.item;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class FrostScepterItem extends SwordItem {
    private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor();

    public FrostScepterItem(ToolMaterial material, int attackDamage, float attackSpeed, Settings settings) {
        super(material, attackDamage, attackSpeed, settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            Direction facing = user.getHorizontalFacing();
            Direction right = facing.rotateYClockwise();
            BlockPos center = user.getBlockPos().offset(facing, 3);
            List<BlockPos> wallBlocks = new ArrayList<>();

            for (int w = -2; w <= 2; w++) {
                int maxHeight = (Math.abs(w) == 2) ? 2 : 3;
                for (int h = 0; h < maxHeight; h++) {
                    BlockPos target = center.offset(right, w).up(h);
                    if (world.getBlockState(target).isReplaceable()) {
                        BlockState iceState = (h == 0) ? Blocks.BLUE_ICE.getDefaultState() : Blocks.PACKED_ICE.getDefaultState();
                        world.setBlockState(target, iceState);
                        wallBlocks.add(target);

                        serverWorld.spawnParticles(ParticleTypes.SNOWFLAKE,
                                target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5,
                                5, 0.25, 0.25, 0.25, 0.02);
                    }
                }
            }

            if (!wallBlocks.isEmpty()) {
                world.playSound(null, center, SoundEvents.BLOCK_GLASS_PLACE, SoundCategory.BLOCKS, 1.2F, 0.6F);
                user.getItemCooldownManager().set(this, 80);
                stack.damage(2, user, p -> p.sendToolBreakStatus(hand));

                MinecraftServer server = serverWorld.getServer();
                SCHEDULER.schedule(() -> server.execute(() -> {
                    for (BlockPos pos : wallBlocks) {
                        BlockState current = serverWorld.getBlockState(pos);
                        if (current.isOf(Blocks.PACKED_ICE) || current.isOf(Blocks.BLUE_ICE)) {
                            serverWorld.setBlockState(pos, Blocks.AIR.getDefaultState());
                            serverWorld.spawnParticles(ParticleTypes.CLOUD,
                                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                                    3, 0.2, 0.2, 0.2, 0.01);
                        }
                    }
                }), 6, TimeUnit.SECONDS);
            }
        }

        return TypedActionResult.success(stack, world.isClient());
    }
}
