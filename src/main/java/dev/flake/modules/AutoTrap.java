package dev.flake.modules;

import dev.flake.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import java.util.ArrayList;
import java.util.List;

public class AutoTrap extends FModule {
    final Setting range = num("Target range", 5, 2, 6, 1);
    final Setting perTick = num("Blocks per tick", 2, 1, 4, 1);
    final Setting closeTop = bool("Close top (off = leave open)", false);

    public AutoTrap() { super("Auto Trap", "Traps nearby players in obsidian, leaves the top open"); }

    @Override
    public void tick() {
        PlayerEntity t = Utils.nearestTarget(range.value);
        if (t == null) return;
        int slot = Utils.findHotbar(Items.OBSIDIAN);
        if (slot < 0) return;
        BlockPos f = t.getBlockPos();
        List<BlockPos> ring = new ArrayList<>();
        for (int y = 0; y <= 1; y++)
            for (Direction d : Direction.Type.HORIZONTAL) ring.add(f.up(y).offset(d));
        if (closeTop.on()) ring.add(f.up(2));
        int n = 0;
        for (BlockPos p : ring) {
            if (n >= perTick.i()) break;
            if (mc.world.getBlockState(p).isReplaceable() && Utils.placeBlock(p, slot)) n++;
        }
    }
}
