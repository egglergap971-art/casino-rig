package com.casinorig;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class CasinoRig implements ModInitializer {
    /**
     * Works in single-player always. On a dedicated server it is OFF unless the server owner starts
     * the server with -Dcasinorig.allow=true, so it can't be used to rig games on someone else's server.
     */
    private static final String ALLOW_PROPERTY = "casinorig.allow";

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(RigRequestPayload.TYPE, RigRequestPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(RigRequestPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            MinecraftServer server = context.server();

            if (!server.isSingleplayer() && !Boolean.getBoolean(ALLOW_PROPERTY)) {
                player.sendSystemMessage(Component.literal(
                        "Casino Rig is disabled on this server (single-player only)."), true);
                return;
            }

            HitResult hit = player.pick(6.0, 1.0F, false);
            if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
                player.sendSystemMessage(Component.literal("Look at a dispenser or dropper first."), true);
                return;
            }

            DispenserBlockEntity dispenser = findDispenser(player, blockHit);
            if (dispenser == null) {
                player.sendSystemMessage(Component.literal("Look at a dispenser or dropper first."), true);
                return;
            }

            player.openMenu(new SimpleMenuProvider(
                    (id, inventory, p) -> new PickMenu(id, inventory, dispenser),
                    Component.literal("Pick the next drop")));
        });
    }

    /**
     * Levers and buttons stuck on a dispenser get in the way of the crosshair, so if the block you're
     * looking at isn't a dispenser, check the block it's attached to, then the other neighbours.
     */
    private static DispenserBlockEntity findDispenser(ServerPlayer player, BlockHitResult hit) {
        BlockPos pos = hit.getBlockPos();
        DispenserBlockEntity direct = at(player, pos);
        if (direct != null) {
            return direct;
        }
        DispenserBlockEntity behind = at(player, pos.relative(hit.getDirection().getOpposite()));
        if (behind != null) {
            return behind;
        }
        for (Direction dir : Direction.values()) {
            DispenserBlockEntity next = at(player, pos.relative(dir));
            if (next != null) {
                return next;
            }
        }
        return null;
    }

    private static DispenserBlockEntity at(ServerPlayer player, BlockPos pos) {
        BlockEntity be = player.level().getBlockEntity(pos);
        return be instanceof DispenserBlockEntity d ? d : null;
    }
}
