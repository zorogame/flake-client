package dev.flake.modules;

import dev.flake.*;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.*;

public class AutoCrystal extends FModule {
    final Setting placeRange = num("Place range", 4.5, 2, 6, 0.5);
    final Setting attackRange = num("Attack range", 4.5, 2, 6, 0.5);
    final Setting delay = num("Delay (ticks)", 0, 0, 10, 1);
    final Setting minHealth = num("Min health", 6, 1, 20, 1);
    final Setting minSelfDist = num("Min distance to crystal", 2, 1, 5, 1);
    int cd;

    public AutoCrystal() { super("Auto Crystal", "Hold right-click with crystals: places and breaks fast"); }

    void hit(EndCrystalEntity c) {
        mc.interactionManager.attackEntity(mc.player, c);
        mc.player.swingHand(Hand.MAIN_HAND);
        cd = delay.i();
    }

    @Override
    public void tick() {
        if (mc.currentScreen != null || !mc.options.useKey.isPressed()) return;
        boolean main = mc.player.getMainHandStack().isOf(Items.END_CRYSTAL);
        boolean off = mc.player.getOffHandStack().isOf(Items.END_CRYSTAL);
        if (!main && !off) return;
        if (cd > 0) { cd--; return; }

        HitResult hr = mc.crosshairTarget;

        if (hr instanceof EntityHitResult ehr && ehr.getEntity() instanceof EndCrystalEntity looked
                && mc.player.distanceTo(looked) <= attackRange.value) {
            hit(looked); return;
        }

        if (!(hr instanceof BlockHitResult)) return;
        BlockHitResult bhr = (BlockHitResult) hr;
        if (bhr.getType() != HitResult.Type.BLOCK) return;
        BlockPos p = bhr.getBlockPos();
        Vec3d focus = Vec3d.ofCenter(p.up());

        EndCrystalEntity best = null; double bd = Double.MAX_VALUE;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof EndCrystalEntity c)) continue;
            if (mc.player.distanceTo(c) > attackRange.value) continue;
            double d = c.getEntityPos().distanceTo(focus);
            if (d <= 2.5 && d < bd) { bd = d; best = c; }
        }
        if (best != null) { hit(best); return; }

        Block b = mc.world.getBlockState(p).getBlock();
        if (b != Blocks.OBSIDIAN && b != Blocks.BEDROCK) return;
        if (!mc.world.getBlockState(p.up()).isAir() || !mc.world.getBlockState(p.up(2)).isAir()) return;
        if (!mc.world.getOtherEntities(null, new Box(p.up())).isEmpty()) return;
        if (mc.player.getEyePos().distanceTo(focus) > placeRange.value) return;
        if (mc.player.getEntityPos().distanceTo(focus) < minSelfDist.value) return;
        if (mc.player.getHealth() + mc.player.getAbsorptionAmount() < minHealth.value) return;

        Hand hand = main ? Hand.MAIN_HAND : Hand.OFF_HAND;
        mc.interactionManager.interactBlock(mc.player, hand,
            new BlockHitResult(Vec3d.ofCenter(p).add(0, 0.5, 0), Direction.UP, p, false));
        mc.player.swingHand(hand);
        cd = delay.i();
    }
}
