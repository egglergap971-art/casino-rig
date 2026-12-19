package com.casinorig;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class CasinoRigClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category category =
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("casinorig", "main"));

        KeyMapping openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.casinorig.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                if (client.player != null && client.screen == null
                        && ClientPlayNetworking.canSend(RigRequestPayload.TYPE)) {
                    ClientPlayNetworking.send(new RigRequestPayload());
                }
            }
        });
    }
}
