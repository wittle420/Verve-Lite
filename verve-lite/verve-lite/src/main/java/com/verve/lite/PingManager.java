package com.verve.lite;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import fi.dy.masa.litematica.render.OverlayRenderer;
import fi.dy.masa.litematica.selection.Box;
import fi.dy.masa.malilib.interfaces.IClientTickHandler;
import fi.dy.masa.malilib.interfaces.IRenderer;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.InfoUtils;

/**
 * Local-only ping: highlights the block you were looking at for a while.
 * The highlight is drawn with Litematica's own box renderer.
 */
public class PingManager implements IClientTickHandler, IRenderer
{
    private static final PingManager INSTANCE = new PingManager();

    private record Ping(BlockPos pos, String name, long expiresAt) {}

    private final List<Ping> pings = new ArrayList<>();
    private long lastPingTime;
    private boolean renderErrorLogged;

    public static PingManager getInstance()
    {
        return INSTANCE;
    }

    public void tryPingTargetedBlock()
    {
        Minecraft mc = Minecraft.getInstance();

        // Same as Verve: no pinging while a screen is open
        if (GuiUtils.getCurrentScreen() != null || mc.level == null)
        {
            return;
        }

        long now = System.currentTimeMillis();
        long cooldownMs = Configs.Generic.PING_COOLDOWN_SECONDS.getIntegerValue() * 1000L;

        if (now - this.lastPingTime < cooldownMs)
        {
            return;
        }

        HitResult hit = mc.hitResult;

        if (hit == null || hit.getType() != HitResult.Type.BLOCK)
        {
            return;
        }

        BlockPos pos = ((BlockHitResult) hit).getBlockPos();
        String name = mc.level.getBlockState(pos).getBlock().getName().getString();
        long expiresAt = now + Configs.Generic.PING_DURATION_SECONDS.getIntegerValue() * 1000L;

        this.pings.clear(); // one ping at a time
        this.pings.add(new Ping(pos.immutable(), name, expiresAt));
        this.lastPingTime = now;

        InfoUtils.printActionbarMessage("Ping: %s [%d, %d, %d]", name, pos.getX(), pos.getY(), pos.getZ());
    }

    @Override
    public void onClientTick(Minecraft mc)
    {
        if (this.pings.isEmpty())
        {
            return;
        }

        long now = System.currentTimeMillis();
        Iterator<Ping> it = this.pings.iterator();

        while (it.hasNext())
        {
            if (it.next().expiresAt() <= now)
            {
                it.remove();
            }
        }
    }

    @Override
    public void onExtractWorldLast(DeltaTracker deltaTracker, Camera camera, float tickDelta, ProfilerFiller profiler)
    {
        if (this.pings.isEmpty())
        {
            return;
        }

        try
        {
            for (Ping ping : this.pings)
            {
                Box box = new Box(ping.pos(), ping.pos(), ping.name());
                OverlayRenderer.getInstance().renderSelectionBox(
                        box, OverlayRenderer.BoxType.AREA_SELECTED, 0.0f, 2.0f, 2.0f, null);
            }
        }
        catch (Throwable t)
        {
            if (! this.renderErrorLogged)
            {
                VerveLite.LOGGER.error("Failed to render ping", t);
                this.renderErrorLogged = true;
            }
        }
    }
}
