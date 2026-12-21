package dev.flake.modules;

import dev.flake.*;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import java.util.ArrayList;
import java.util.List;

/** Anchor aura. Note: anchors do not explode in the Nether, so the module idles there. */
public class Anchor extends FModule {
    final Setting range = num("Target range", 6, 2, 10, 1);
    final Setting delay = num("Delay (ticks)", 1, 0, 10, 1);
    int cd;

    public Anchor() { super("Anchor", "Places, charges and detonates anchors near a target"); }

    BlockPos findAnchor(BlockPos feet) {
        BlockPos best = null; double bd = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.iterate(feet.add(-3, -1, -3), feet.add(3, 4, 3))) {
            if (!mc.world.getBlockState(p).isOf(Blocks.RESPAWN_ANCHOR)) continue;
            double d = p.getSquaredDistance(feet);
            if (d < bd) { bd = d; best = p.toImmutable(); }
        }
        return best;
    }

    List<BlockPos> candidates(BlockPos f) {
        List<BlockPos> l = new ArrayList<>();
        l.add(f.up(2));
        for (Direction d : Direction.Type.HORIZONTAL) l.add(f.up().offset(d));
        for (Direction d : Direction.Type.HORIZONTAL) l.add(f.offset(d));
        return l;
    }

    @Override
    public void tick() {
        if (cd > 0) { cd--; return; }
        if (mc.world.getRegistryKey() == World.NETHER) return;
        PlayerEntity t = Utils.nearestTarget(range.value);
        if (t == null) return;
        BlockPos feet = t.getBlockPos();
        BlockPos a = findAnchor(feet);

        if (a == null) {
            int slot = Utils.findHotbar(Items.RESPAWN_ANCHOR);
            if (slot < 0) return;
            for (BlockPos p : candidates(feet)) if (Utils.placeBlock(p, slot)) { cd = delay.i(); return; }
            return;
        }
        if (Utils.dist(a) > 4.5) return;

        int charges = mc.world.getBlockState(a).get(RespawnAnchorBlock.CHARGES);
        if (charges == 0) {
            int g = Utils.findHotbar(Items.GLOWSTONE);
            if (g < 0) return;
            Utils.select(g); Utils.useBlock(a); cd = delay.i(); return;
        }
        if (!FlakeClient.SAFE_ANCHOR.allow(a)) return;
        int s = Utils.firstHotbarNot(Items.GLOWSTONE);
        if (s < 0) return;
        Utils.select(s); Utils.useBlock(a); cd = delay.i();
    }
}
