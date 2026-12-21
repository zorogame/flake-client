package dev.flake;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.*;

public class Utils {
    static final MinecraftClient mc = MinecraftClient.getInstance();

    public static PlayerEntity nearestTarget(double range) {
        PlayerEntity best = null; double bd = range * range;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player || !p.isAlive() || p.isSpectator()) continue;
            double d = mc.player.squaredDistanceTo(p);
            if (d < bd) { bd = d; best = p; }
        }
        return best;
    }

    public static int findHotbar(Item item) {
        for (int i = 0; i < 9; i++) if (mc.player.getInventory().getStack(i).isOf(item)) return i;
        return -1;
    }

    public static int firstHotbarNot(Item item) {
        for (int i = 0; i < 9; i++) if (!mc.player.getInventory().getStack(i).isOf(item)) return i;
        return -1;
    }

    public static void select(int slot) { mc.player.getInventory().setSelectedSlot(slot); }

    public static double dist(BlockPos p) { return mc.player.getEyePos().distanceTo(Vec3d.ofCenter(p)); }

    public static boolean placeBlock(BlockPos pos, int slot) {
        if (slot < 0 || !mc.world.getBlockState(pos).isReplaceable()) return false;
        if (dist(pos) > 4.5) return false;
        for (Direction d : Direction.values()) {
            BlockPos n = pos.offset(d);
            if (mc.world.getBlockState(n).isReplaceable()) continue;
            Vec3d hit = Vec3d.ofCenter(n).offset(d.getOpposite(), 0.5);
            select(slot);
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND,
                new BlockHitResult(hit, d.getOpposite(), n, false));
            mc.player.swingHand(Hand.MAIN_HAND);
            return true;
        }
        return false;
    }

    public static void useBlock(BlockPos pos) {
        Vec3d c = Vec3d.ofCenter(pos);
        Vec3d eye = mc.player.getEyePos();
        Direction f = Direction.getFacing(eye.x - c.x, eye.y - c.y, eye.z - c.z);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND,
            new BlockHitResult(c.offset(f, 0.5), f, pos, false));
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    public static void lookAt(Vec3d t) {
        Vec3d e = mc.player.getEyePos();
        double dx = t.x - e.x, dy = t.y - e.y, dz = t.z - e.z;
        double h = Math.sqrt(dx * dx + dz * dz);
        mc.player.setYaw((float) Math.toDegrees(Math.atan2(dz, dx)) - 90f);
        mc.player.setPitch((float) -Math.toDegrees(Math.atan2(dy, h)));
    }
}
