package com.casinorig;

/** Implemented onto DispenserBlockEntity by the mixin. */
public interface ForcedSlot {
    /** The next time this dispenser fires, drop from this slot (if it still holds an item). */
    void casinorig$force(int slot);
}
