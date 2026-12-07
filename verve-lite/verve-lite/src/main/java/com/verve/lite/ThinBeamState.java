package com.verve.lite;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.core.BlockPos;

import fi.dy.masa.malilib.render.on_demand.state.AreaSidesRenderState;
import fi.dy.masa.malilib.util.data.Color4f;
import fi.dy.masa.malilib.util.position.Vec3d;

/**
 * A thin, semi-transparent beam drawn through malilib's on-demand renderer (the same one
 * Litematica uses, so it is drawn at the proper point in the world render and does not
 * touch the sky). The beam is a long box, so it never needs huge coordinates.
 */
public class ThinBeamState extends AreaSidesRenderState
{
    private static final float HALF_THICKNESS = 1.0f / 6.0f; // total thickness = 1/3 block
    private static final float HALF_LENGTH = 1500.0f;        // blocks each way from the camera

    private final double cx;
    private final double cy;
    private final double cz;
    private final boolean alongX;

    public ThinBeamState(Vec3d camPos, double cx, double cy, double cz, boolean alongX, Color4f color)
    {
        super(camPos, BlockPos.containing(cx, cy, cz), BlockPos.containing(cx, cy, cz), color, false);
        this.cx = cx;
        this.cy = cy;
        this.cz = cz;
        this.alongX = alongX;
    }

    @Override
    public double x()
    {
        return this.cx;
    }

    @Override
    public double y()
    {
        return this.cy;
    }

    @Override
    public double z()
    {
        return this.cz;
    }

    @Override
    public void update(VertexConsumer consumer)
    {
        double camX = this.camPos().x;
        double camY = this.camPos().y;
        double camZ = this.camPos().z;

        float relX = (float) (this.cx - camX);
        float relY = (float) (this.cy - camY);
        float relZ = (float) (this.cz - camZ);

        float x1, x2, z1, z2;

        if (this.alongX)
        {
            x1 = -HALF_LENGTH;
            x2 = HALF_LENGTH;
            z1 = relZ - HALF_THICKNESS;
            z2 = relZ + HALF_THICKNESS;
        }
        else
        {
            x1 = relX - HALF_THICKNESS;
            x2 = relX + HALF_THICKNESS;
            z1 = -HALF_LENGTH;
            z2 = HALF_LENGTH;
        }

        float y1 = relY - HALF_THICKNESS;
        float y2 = relY + HALF_THICKNESS;
        Color4f color = this.color1();

        this.renderHorizonalQuads(x1, y1, z1, x2, y2, z2, color, consumer);
        this.renderTopQuads(x1, y1, z1, x2, y2, z2, color, consumer);
        this.renderBottomQuads(x1, y1, z1, x2, y2, z2, color, consumer);
    }
}
