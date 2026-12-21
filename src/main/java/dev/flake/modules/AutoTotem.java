package dev.flake.modules;

import dev.flake.*;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotem extends FModule {
    final Setting delay = num("Delay (ticks)", 0, 0, 10, 1);
    final Setting hotbar = num("Spare totem hotbar slot (0=off)", 0, 0, 9, 1);
    int cd;

    public AutoTotem() { super("Auto Totem", "Keeps a totem in your offhand"); }

    static int screenSlot(int invIndex) { return invIndex < 9 ? 36 + invIndex : invIndex; }

    int findTotem(boolean mainOnly) {
        PlayerInventory inv = mc.player.getInventory();
        for (int i = 9; i < 36; i++) if (inv.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) return i;
        if (!mainOnly) for (int i = 0; i < 9; i++) if (inv.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) return i;
        return -1;
    }

    void swap(int invIndex, int button) {
        // Packet-level slot click on the player's own handler: no inventory screen is opened.
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, screenSlot(invIndex),
            button, SlotActionType.SWAP, mc.player);
    }

    @Override
    public void tick() {
        if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;
        if (cd > 0) { cd--; return; }
        if (!mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            int i = findTotem(false);
            if (i >= 0) { swap(i, 40); cd = delay.i(); return; }
        }
        int hs = hotbar.i();
        if (hs > 0 && !mc.player.getInventory().getStack(hs - 1).isOf(Items.TOTEM_OF_UNDYING)) {
            int i = findTotem(true);
            if (i >= 0) { swap(i, hs - 1); cd = delay.i(); }
        }
    }
}
