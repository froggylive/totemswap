package com.example.totemswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Items;

public class TotemSwapClient implements ClientModInitializer {

    private boolean wasPressed = false;

    @Override
    public void onInitializeClient() {
        System.out.println("[TotemSwap] loaded");
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void msg(LocalPlayer p, String s) {
        p.displayClientMessage(Component.literal("[TotemSwap] " + s), true);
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

        msg(player, "triggered");

        if (player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
            msg(player, "totem already in left hand");
            return;
        }

        Inventory inv = player.getInventory();
        for (int i = 0; i < 36; i++) {
            if (inv.getItem(i).is(Items.TOTEM_OF_UNDYING)) {
                int slotId = i < 9 ? i + 36 : i;
                msg(player, "swapping slot " + slotId);
                mc.gameMode.handleContainerInput(
                        player.inventoryMenu.containerId, slotId, 40, ContainerInput.SWAP, player);
                return;
            }
        }
        msg(player, "no totem found in inventory");
    }
}
