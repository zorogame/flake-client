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

    public SafeAnchor() { super("Safe Anchor", "When you place an anchor: glowstone shield + charge"); }

    @Override public void onDisable() { expected = null; pending = null; }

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
                pending = expected; pendingTicks = 60; expected = null;
            } else if (--expectTicks <= 0) expected = nu
