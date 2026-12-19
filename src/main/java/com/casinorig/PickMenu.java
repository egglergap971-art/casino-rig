package com.casinorig;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;

/**
 * Looks like the normal dispenser screen (same 3x3 menu type, so no client rendering code is needed),
 * but it shows a copy of the contents. Clicking one of the 9 slots chooses what drops next.
 * Nothing can ever be taken, placed or moved.
 */
public class PickMenu extends AbstractContainerMenu {
    private final DispenserBlockEntity target;
    private boolean done = false;

    public PickMenu(int containerId, Inventory playerInventory, DispenserBlockEntity target) {
        super(MenuType.GENERIC_3x3, containerId);
        this.target = target;

        SimpleContainer view = new SimpleContainer(9);
        for (int i = 0; i < 9; i++) {
            view.setItem(i, target.getItem(i).copy());
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int index = col + row * 3;
                this.addSlot(new PickSlot(view, index, 62 + col * 18, 17 + row * 18));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new LockedSlot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new LockedSlot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    private static class LockedSlot extends Slot {
        LockedSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }
    }

    private class PickSlot extends LockedSlot {
        private final int dispenserSlot;

        PickSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
            this.dispenserSlot = index;
        }

        /** The game asks this when you click the slot. We use the click as the "choose this one" event. */
        @Override
        public boolean mayPickup(Player player) {
            ItemStack stack = this.getItem();
            if (!done && !stack.isEmpty() && player instanceof ServerPlayer sp) {
                done = true;
                ((ForcedSlot) target).casinorig$force(dispenserSlot);
                sp.sendSystemMessage(
                        Component.literal("Next drop: ").append(stack.getHoverName()), true);
                sp.level().getServer().execute(sp::closeContainer);
            }
            return false;
        }
    }
}
