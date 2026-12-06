package com.verve.lite;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/**
 * Buys items by running a server shop command (default: /shop <item> <amount>).
 */
public class PurchaseManager
{
    private static long lastPurchaseTime;

    public static void buy(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return;
        }

        long now = System.currentTimeMillis();

        if (now - lastPurchaseTime < Configs.Generic.PURCHASE_DELAY_MS.getIntegerValue())
        {
            return;
        }

        LocalPlayer player = Minecraft.getInstance().player;

        if (player == null || player.connection == null)
        {
            return;
        }

        String item = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        String amount = String.valueOf(stack.getMaxStackSize());
        String command = Configs.Generic.SHOP_COMMAND.getStringValue()
                .replace("{item}", item)
                .replace("{amount}", amount);

        if (command.startsWith("/"))
        {
            command = command.substring(1);
        }

        player.connection.sendCommand(command);
        lastPurchaseTime = now;
    }
}
