package com.example.darkrelics.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EmberBladeItem extends SwordItem {
    public EmberBladeItem(ToolMaterial material, int attackDamage, float attackSpeed, Settings settings) {
        super(material, attackDamage, attackSpeed, settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (!world.isClient) {
            Vec3d look = user.getRotationVec(1.0F);
            SmallFireballEntity fireball = new SmallFireballEntity(
                    world,
                    user,
                    look.x, look.y, look.z
            );
            fireball.setPosition(
                    user.getX() + look.x * 1.2,
                    user.getEyeY() - 0.1 + look.y * 1.2,
                    user.getZ() + look.z * 1.2
            );
            fireball.setVelocity(user, user.getPitch(), user.getYaw(), 0.0F, 1.8F, 0.5F);
            world.spawnEntity(fireball);

            if (world instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(ParticleTypes.FLAME,
                        fireball.getX(), fireball.getY(), fireball.getZ(),
                        12, 0.2, 0.2, 0.2, 0.05);
            }

            world.playSound(null, user.getBlockPos(),
                    SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.PLAYERS, 1.0F, 0.85F);

            user.getItemCooldownManager().set(this, 30);
            stack.damage(1, user, p -> p.sendToolBreakStatus(hand));
        }

        return TypedActionResult.success(stack, world.isClient());
    }
}
