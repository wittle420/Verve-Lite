package com.verve.lite;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;

import fi.dy.masa.malilib.interfaces.IClientTickHandler;
import fi.dy.masa.malilib.interfaces.IRenderer;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.data.Color4f;

/**
 * Local-only ping. Works on blocks and in mid-air. Draws a red box on the pinged spot plus a
 * red beam through it that runs along the whole X axis or the whole Z axis, depending on
 * which way you were facing.
 */
public class PingManager implements IClientTickHandler, IRenderer
{
    private static final PingManager INSTANCE = new PingManager();

    private static final Color4f RED_LINE = new Color4f(1.0f, 0.1f, 0.1f, 1.0f);
    private static final Color4f RED_SIDES = new Color4f(1.0f, 0.1f, 0.1f, 0.30f);
    private static final int AXIS_EXTENT = 29_999_000;

    private record Ping(BlockPos cell, boolean alongX, long expiresAt) {}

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

        // No pinging while a screen is open
        if (GuiUtils.getCurrentScreen() != null || mc.level == null || mc.player == null)
        {
            return;
        }

        long now = System.currentTimeMillis();
        long cooldownMs = Configs.Generic.PING_COOLDOWN_SECONDS.getIntegerValue() * 1000L;

        if (now - this.lastPingTime < cooldownMs)
        {
            return;
        }

        Entity cameraEntity = mc.getCameraEntity() != null ? mc.getCameraEntity() : mc.player;
        double range = Configs.Generic.PING_RANGE.getIntegerValue();

        // On a block this is the exact hit point, in mid-air it is the end of the ray
        HitResult hit = cameraEntity.pick(range, 1.0f, false);
        Vec3 loc = hit.getLocation();
        BlockPos cell = BlockPos.containing(loc.x, loc.y, loc.z);

        Vec3 look = mc.player.getLookAngle();
        boolean alongX = Math.abs(look.x) > Math.abs(look.z);

        long expiresAt = now + Configs.Generic.PING_DURATION_SECONDS.getIntegerValue() * 1000L;

        this.pings.clear(); // one ping at a time
        this.pings.add(new Ping(cell.immutable(), alongX, expiresAt));
        this.lastPingTime = now;

        String text = String.format(Locale.ROOT, "(Verve Lite) You pinged location x%.2f y%.2f z%.2f",
                loc.x, loc.y, loc.z);
        InfoUtils.sendVanillaMessage(Component.literal(text));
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
                BlockPos cell = ping.cell();

                // Box around the pinged spot
                RenderUtils.scheduleBlockOutline(cell, 0.002f, 3.0f, RED_LINE);

                // Beam through it, along the entire X axis or the entire Z axis
                BlockPos from;
                BlockPos to;

                if (ping.alongX())
                {
                    from = new BlockPos(-AXIS_EXTENT, cell.getY(), cell.getZ());
                    to = new BlockPos(AXIS_EXTENT, cell.getY(), cell.getZ());
                }
                else
                {
                    from = new BlockPos(cell.getX(), cell.getY(), -AXIS_EXTENT);
                    to = new BlockPos(cell.getX(), cell.getY(), AXIS_EXTENT);
                }

                RenderUtils.scheduleAreaSides(from, to, RED_SIDES);
                RenderUtils.scheduleAreaOutline(from, to, 2.0f, RED_LINE, RED_LINE, RED_LINE);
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
