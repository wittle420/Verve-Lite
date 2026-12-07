package com.verve.lite;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;

import fi.dy.masa.malilib.interfaces.IClientTickHandler;
import fi.dy.masa.malilib.interfaces.IRenderer;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.render.on_demand.SelectionBoxRenderer;
import fi.dy.masa.malilib.util.data.Color4f;
import fi.dy.masa.malilib.util.position.Vec3d;

/**
 * Local-only ping. Works on blocks and in mid-air. The ping is where you stand; a thin red beam runs
 * along the X or Z axis (the way you face) through that spot.
 */
public class PingManager implements IClientTickHandler, IRenderer
{
    private static final PingManager INSTANCE = new PingManager();

    private static final Color4f BEAM_COLOR = new Color4f(1.0f, 0.1f, 0.1f, 0.65f);

    private record Ping(double x, double y, double z, boolean alongX, long expiresAt) {}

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

        // Verve style: the ping is where you stand, along the way you face
        Vec3 pos = mc.player.position();
        Vec3 look = mc.player.getLookAngle();
        boolean alongX = Math.abs(look.x) > Math.abs(look.z);

        long expiresAt = now + Configs.Generic.PING_DURATION_SECONDS.getIntegerValue() * 1000L;

        this.pings.clear(); // one ping at a time
        this.pings.add(new Ping(pos.x, mc.player.getEyeY(), pos.z, alongX, expiresAt));
        this.lastPingTime = now;

        String text = String.format(Locale.ROOT, "(Verve Lite) You pinged location x%.2f y%.2f z%.2f",
                pos.x, pos.y, pos.z);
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
            Vec3d cam = Vec3d.of(RenderUtils.camPos());

            for (Ping ping : this.pings)
            {
                SelectionBoxRenderer.INSTANCE.scheduleAreaSides(
                        new ThinBeamState(cam, ping.x(), ping.y(), ping.z(), ping.alongX(), BEAM_COLOR));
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
