package dev.grasp;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class GravityBlade extends Item {
    private static final double RANGE = 16;

    public GravityBlade(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (!(user instanceof ServerPlayerEntity holder)) return ActionResult.SUCCESS;
        ItemStack stack = user.getStackInHand(hand);

        if (Holds.isHolding(holder)) {
            Holds.release(holder, holder.isSneaking());
            user.getItemCooldownManager().set(stack, 20);
            return ActionResult.SUCCESS;
        }

        Vec3d start = holder.getEyePos();
        Vec3d look = holder.getRotationVec(1.0f);
        // stop at walls so nobody is grabbed through them
        HitResult wall = holder.raycast(RANGE, 1.0f, false);
        double reach = Math.sqrt(wall.getPos().squaredDistanceTo(start));
        Vec3d end = start.add(look.multiply(reach));
        Box area = holder.getBoundingBox().stretch(look.multiply(reach)).expand(1.0);
        EntityHitResult hit = ProjectileUtil.raycast(holder, start, end, area,
                e -> e instanceof ServerPlayerEntity p && p.isAlive() && !p.isSpectator() && !Holds.isHeld(p),
                reach * reach);
        if (hit == null) return ActionResult.FAIL;

        Holds.grab(holder, (ServerPlayerEntity) hit.getEntity());
        return ActionResult.SUCCESS;
    }
}
