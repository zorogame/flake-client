package dev.flake.modules;

import dev.flake.*;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/** Safety gate for Anchor: shields you with a glowstone block and checks health/distance before detonation. */
public class SafeAnchor extends FModule {
    final Setting minHealth = num("Min health", 10, 1, 20, 1);
    final Setting minDist = num("Min distance to anchor", 2, 0, 6, 1);
    final Setting fallback = bool("Use obsidian if no glowstone", true);

    public SafeAnchor() { super("Safe Anchor", "Shields you with glowstone before Anchor detonates"); }

    @Override public void tick() {} // acts as a gate called by Anchor

    public boolean allow(BlockPos a) {
        if (!enabled) return true;
        if (mc.player.getHealth() + mc.player.getAbsorptionAmount() < minHealth.value) return false;
        if (Utils.dist(a) < minDist.value) return false;
        Direction d = Direction.getFacing(mc.player.getX() - (a.getX() + 0.5),
            mc.player.getEyeY() - (a.getY() + 0.5), mc.player.getZ() - (a.getZ() + 0.5));
        BlockPos shield = a.offset(d);
        if (!mc.world.getBlockState(shield).isReplaceable()) return true; // shield already in place
        int slot = Utils.findHotbar(Items.GLOWSTONE);
        if (slot < 0 && fallback.on()) slot = Utils.findHotbar(Items.OBSIDIAN);
        if (slot < 0) return false;
        Utils.placeBlock(shield, slot);
        return false; // wait one tick for the shield to appear
    }
}
