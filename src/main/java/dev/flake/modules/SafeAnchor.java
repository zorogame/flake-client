package dev.flake.modules;

import dev.flake.*;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class SafeAnchor extends FModule {
    final Setting autoCharge = bool("Auto charge anchor", true);
    final Setting fallback = bool("Use obsidian if no glowstone", true);
    final Setting delay = num("Delay (ticks)", 1, 0, 10, 1);

    BlockPos expected;
    int expectTicks;
    BlockPos pending;
    int pendingTicks, cd;

    public SafeAnchor() {
        super("Safe Anchor", "Shield, charge and detonate anchor");
    }

    @Override
    public void onDisable() {
        expected = null;
        pending = null;
    }

    @Override
    public void tick() {
        if (cd > 0) cd--;

        if (mc.currentScreen == null && mc.options.useKey.isPressed()
                && mc.player.getMainHandStack().isOf(Items.RESPAWN_ANCHOR)
                && mc.crosshairTarget instanceof BlockHitResult bhr
                && bhr.getType() == HitResult.Type.BLOCK) {
            expected = bhr.getBlockPos().offset(bhr.getSide());
            expectTicks = 10;
        }

        if (expected != null) {
            if (mc.world.getBlockState(expected).isOf(Blocks.RESPAWN_ANCHOR)) {
                pending = expected;
                pendingTicks = 60;
                expected = null;
            } else if (--expectTicks <= 0) {
                expected = null;
            }
        }

        if (pending == null) return;

        if (--pendingTicks <= 0
                || !mc.world.getBlockState(pending).isOf(Blocks.RESPAWN_ANCHOR)) {
            pending = null;
            return;
        }

        if (cd > 0) return;

        Direction d = Direction.getFacing(
                mc.player.getX() - (pending.getX() + 0.5),
                mc.player.getEyeY() - (pending.getY() + 0.5),
                mc.player.getZ() - (pending.getZ() + 0.5)
        );

        BlockPos shield = pending.offset(d);

        if (mc.world.getBlockState(shield).isReplaceable()) {
            int slot = Utils.findHotbar(Items.GLOWSTONE);

            if (slot < 0 && fallback.on()) {
                slot = Utils.findHotbar(Items.OBSIDIAN);
            }

            if (slot >= 0 && Utils.placeBlock(shield, slot)) {
                cd = delay.i();
            }
            return;
        }

        if (autoCharge.on()) {
            int charges = mc.world.getBlockState(pending)
                    .get(RespawnAnchorBlock.CHARGES);

            if (charges == 0) {
                int g = Utils.findHotbar(Items.GLOWSTONE);

                if (g >= 0 && Utils.dist(pending) <= 4.5) {
                    Utils.select(g);
                    Utils.useBlock(pending);
                    cd = delay.i();
                }
                return;
            }

            // Detonation stage intentionally not implemented.
        }

        pending = null;
    }
}
