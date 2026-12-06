package com.verve.lite;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import fi.dy.masa.litematica.materials.MaterialCache;
import fi.dy.masa.litematica.util.InventoryUtils;
import fi.dy.masa.litematica.util.WorldUtils;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import fi.dy.masa.litematica.world.WorldSchematic;

/**
 * "Can't miss": inside the schematic area, only lets a right click through if it
 * would place the correct block (right item, a missing position, right orientation).
 * Works on the normal vanilla placement packet, so it is not Easy Place.
 */
public class CantMiss
{
    /** Block state properties that decide which way a block faces. */
    private static boolean isOrientationProperty(String name)
    {
        return switch (name)
        {
            case "facing", "half", "axis", "face", "attach_face", "rotation", "orientation", "type" -> true;
            default -> false;
        };
    }

    /** @return true if the interaction should be cancelled */
    public static boolean shouldBlock(LocalPlayer player, InteractionHand hand, BlockHitResult hit)
    {
        if (! Configs.Generic.CANT_MISS.getBooleanValue() || hit.getType() != HitResult.Type.BLOCK)
        {
            return false;
        }

        WorldSchematic schematic = SchematicWorldHandler.getSchematicWorld();
        ClientLevel world = Minecraft.getInstance().level;

        if (schematic == null || world == null)
        {
            return false;
        }

        ItemStack held = player.getItemInHand(hand);
        BlockPlaceContext ctx = new BlockPlaceContext(player, hand, held, hit);
        BlockPos pos = ctx.getClickedPos();

        // Not building inside the schematic: leave vanilla alone
        if (! WorldUtils.isPositionWithinRangeOfSchematicRegions(pos, 1))
        {
            return false;
        }

        // Let normal interactions (doors, chests, levers...) through unless sneaking
        if (! player.isSecondaryUseActive())
        {
            var clicked = world.getBlockState(hit.getBlockPos()).getBlock();

            if (clicked instanceof DoorBlock || clicked instanceof TrapDoorBlock ||
                clicked instanceof FenceGateBlock || clicked instanceof ChestBlock ||
                clicked instanceof ButtonBlock || clicked instanceof LeverBlock)
            {
                return false;
            }
        }

        // The spot must be free (or replaceable, e.g. a slab being doubled)
        if (! world.getBlockState(pos).canBeReplaced(ctx))
        {
            return true;
        }

        BlockState wanted = schematic.getBlockState(pos);

        // Nothing is supposed to be here
        if (wanted.isAir())
        {
            return true;
        }

        ItemStack required = MaterialCache.getInstance().getRequiredBuildItemForState(wanted);
        int owned = countInInventory(player, required);
        boolean holdingRequired = ! required.isEmpty() && held.getItem() == required.getItem();

        if (! holdingRequired)
        {
            if (owned > 0 && Configs.Generic.AUTO_SELECT.getBooleanValue())
            {
                selectItem(required);
            }
            else if (owned == 0 && Configs.Generic.AUTO_PURCHASE.getBooleanValue())
            {
                PurchaseManager.buy(required);
            }

            return true;
        }

        if (Configs.Generic.AUTO_PURCHASE.getBooleanValue() &&
            Configs.Generic.PRE_PURCHASE.getBooleanValue() &&
            owned > 0 && owned < 9)
        {
            PurchaseManager.buy(required);
        }

        if (! wanted.canSurvive(world, pos))
        {
            return true;
        }

        if (Configs.Generic.CANT_MISS_ORIENTATION_CHECK.getBooleanValue() &&
            held.getItem() instanceof BlockItem blockItem)
        {
            BlockState predicted = blockItem.getBlock().getStateForPlacement(ctx);

            if (predicted == null)
            {
                return true;
            }

            for (Property<?> property : wanted.getProperties())
            {
                if (isOrientationProperty(property.getName()) && predicted.hasProperty(property) &&
                    ! predicted.getValue(property).equals(wanted.getValue(property)))
                {
                    return true;
                }
            }
        }

        return false;
    }

    private static long lastSelectTime;

    /** Moves the item into the main hand, from the hotbar or the main inventory. */
    private static void selectItem(ItemStack required)
    {
        long now = System.currentTimeMillis();

        if (now - lastSelectTime < 150)
        {
            return;
        }

        lastSelectTime = now;
        InventoryUtils.setPickedItemToHand(required, Minecraft.getInstance());
    }

    private static int countInInventory(LocalPlayer player, ItemStack required)
    {
        if (required.isEmpty())
        {
            return 0;
        }

        Inventory inv = player.getInventory();
        int count = 0;

        for (int i = 0; i < inv.getContainerSize(); ++i)
        {
            ItemStack stack = inv.getItem(i);

            if (stack.getItem() == required.getItem())
            {
                count += stack.getCount();
            }
        }

        return count;
    }
}
