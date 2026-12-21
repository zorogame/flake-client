package dev.flake.modules;

import dev.flake.*;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.*;

public class AutoCrystal extends FModule {
    final Setting placeRange = num("Place range", 4, 2, 5, 1);
    final Setting attackRange = num("Attack range", 4, 2, 5, 1);
    final Setting targetRange = num("Target range", 8, 2, 12, 1);
    final Setting delay = num("Delay (ticks)", 1, 0, 10, 1);
    final Setting minHealth = num("Min health", 8, 1, 20, 1);
    final Setting minSelfDist = num("Min distance to crystal", 3, 1, 5, 1);
    final Setting requireTarget = bool("Require nearby player", true);
    int cd;

    public AutoCrystal() { super("Auto Crystal", "Places and breaks crystals on obsidian near targets"); }

    @Override
    public void tick() {
        if (cd > 0) { cd--; return; }
        PlayerEntity t = Utils.nearestTarget(targetRange.value);
        if (requireTarget.on() && t == null) return;

        EndCrystalEntity best = null; double bd = Double.MAX_VALUE;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof EndCrystalEntity c)) continue;
            double d = mc.player.distanceTo(c);
            if (d > attackRange.value) continue;
            if (t != null && c.distanceTo(t) > 6) continue;
            if (d < bd) { bd = d; best = c; }
        }
        if (best != null) {
            mc.interactionManager.attackEntity(mc.player, best);
            mc.player.swingHand(Hand.MAIN_HAND);
            cd = delay.i();
            return;
        }

        if (mc.player.getHealth() + mc.player.getAbsorptionAmount() < minHealth.value) return;
        int slot = Utils.findHotbar(Items.END_CRYSTAL);
        if (slot < 0) return;

        BlockPos bp = null; double bs = Double.MAX_VALUE;
        BlockPos me = mc.player.getBlockPos(); int r = (int) Math.ceil(placeRange.value);
        for (BlockPos p : BlockPos.iterate(me.add(-r, -r, -r), me.add(r, r, r))) {
            Block b = mc.world.getBlockState(p).getBlock();
            if (b != Blocks.OBSIDIAN && b != Blocks.BEDROCK) continue;
            if (!mc.world.getBlockState(p.up()).isAir() || !mc.world.getBlockState(p.up(2)).isAir()) continue;
            if (!mc.world.getOtherEntities(null, new Box(p.up())).isEmpty()) continue;
            Vec3d c = Vec3d.ofCenter(p.up());
            if (mc.player.getEyePos().distanceTo(c) > placeRange.value) continue;
            if (mc.player.getEntityPos().distanceTo(c) < minSelfDist.value) continue;
            if (t != null && t.squaredDistanceTo(c) > 25) continue;
            double sc = t != null ? t.squaredDistanceTo(c) : mc.player.squaredDistanceTo(c);
            if (sc < bs) { bs = sc; bp = p.toImmutable(); }
        }
        if (bp == null) return;
        Utils.select(slot);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND,
            new BlockHitResult(Vec3d.ofCenter(bp).add(0, 0.5, 0), Direction.UP, bp, false));
        mc.player.swingHand(Hand.MAIN_HAND);
        cd = delay.i();
    }
}
