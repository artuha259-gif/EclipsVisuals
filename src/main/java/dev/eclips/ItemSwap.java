package dev.eclips;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

/** One key press = one inventory swap. Never uses the item. */
public final class ItemSwap {
    public enum Action {
        TOTEM_PEARL("totem_pearl", Items.TOTEM_OF_UNDYING, Items.ENDER_PEARL),
        TOTEM_TOTEM("totem_totem", Items.TOTEM_OF_UNDYING, Items.TOTEM_OF_UNDYING),
        PEARL_PEARL("pearl_pearl", Items.ENDER_PEARL, Items.ENDER_PEARL),
        PEARL_TOTEM("pearl_totem", Items.ENDER_PEARL, Items.TOTEM_OF_UNDYING);
        final String id; final Item from, to;
        Action(String id, Item from, Item to) { this.id = id; this.from = from; this.to = to; }
    }
    private static long last;

    static void run(MinecraftClient client, Action a) {
        ClientPlayerEntity p = client.player;
        if (!Module.SWAP.enabled || p == null || client.interactionManager == null || p.isSpectator()
                || p.currentScreenHandler != p.playerScreenHandler) return;
        long now = System.currentTimeMillis();
        if (now - last < Module.SWAP.f("Cooldown") * 1000) return;
        boolean off = p.getOffHandStack().isOf(a.from);
        if (!off && !p.getMainHandStack().isOf(a.from)) { Hud.notify("No " + a.from.getName().getString() + " in hand"); return; }
        int selected = p.getInventory().selectedSlot;
        for (int i = 0; i < 36; i++) {
            if ((!off && i == selected) || !p.getInventory().getStack(i).isOf(a.to)) continue;
            int slot = i < 9 ? 36 + i : i; // inventory index -> screen handler slot
            client.interactionManager.clickSlot(p.playerScreenHandler.syncId, slot, off ? 40 : selected, SlotActionType.SWAP, p);
            last = now;
            Hud.notify("Swapped: " + a.to.getName().getString());
            return;
        }
        Hud.notify("Not found: " + a.to.getName().getString());
    }
}
