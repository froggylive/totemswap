package com.example.totemswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Items;

public class TotemSwapClient implements ClientModInitializer {

    private boolean wasPressed = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null || mc.screen != null) {
            wasPressed = false;
            return;
        }

        boolean pressed = mc.options.keyUse.isDown() && player.isShiftKeyDown();
        boolean justPressed = pressed && !wasPressed;
        wasPressed = pressed;
        if (!justPressed) return;

        // Already holding a totem in the left hand
        if (player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;

        Inventory inv = player.getInventory();
        for (int i = 0; i < 36; i++) { // hotbar (0-8) + main inventory (9-35)
            if (inv.getItem(i).is(Items.TOTEM_OF_UNDYING)) {
                // Convert inventory index to container slot id
                int slotId = i < 9 ? i + 36 : i;
                // SWAP with button 40 = swap with offhand
                mc.gameMode.handleContainerInput(
                        player.inventoryMenu.containerId, slotId, 40, ContainerInput.SWAP, player);
                return;
            }
        }
    }
}
