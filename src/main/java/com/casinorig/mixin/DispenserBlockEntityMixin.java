package com.casinorig.mixin;

import com.casinorig.ForcedSlot;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DispenserBlockEntity.class)
public abstract class DispenserBlockEntityMixin implements ForcedSlot {
    @Unique
    private int casinorig$forcedSlot = -1;

    @Override
    public void casinorig$force(int slot) {
        this.casinorig$forcedSlot = slot;
    }

    @Inject(method = "getRandomSlot", at = @At("HEAD"), cancellable = true)
    private void casinorig$useForcedSlot(RandomSource random, CallbackInfoReturnable<Integer> cir) {
        int slot = this.casinorig$forcedSlot;
        if (slot < 0) {
            return;
        }
        this.casinorig$forcedSlot = -1; // one-shot
        DispenserBlockEntity self = (DispenserBlockEntity) (Object) this;
        if (slot < self.getContainerSize() && !self.getItem(slot).isEmpty()) {
            cir.setReturnValue(slot);
        }
    }
}
