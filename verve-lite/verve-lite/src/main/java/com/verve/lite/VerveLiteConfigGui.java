package com.verve.lite;

import java.util.ArrayList;
import java.util.List;

import fi.dy.masa.malilib.gui.GuiConfigsBase;

/**
 * In-game settings screen (same style as Litematica's). Open it from
 * Mod Menu / malilib's config list, or with the openConfig hotkey (default V + L).
 */
public class VerveLiteConfigGui extends GuiConfigsBase
{
    public VerveLiteConfigGui()
    {
        super(10, 50, VerveLite.MOD_ID, null, "Verve Lite");
    }

    @Override
    public List<ConfigOptionWrapper> getConfigs()
    {
        List<ConfigOptionWrapper> list = new ArrayList<>();

        list.add(new ConfigOptionWrapper("Options"));
        list.addAll(ConfigOptionWrapper.createFor(Configs.Generic.OPTIONS));

        list.add(new ConfigOptionWrapper("Hotkeys"));
        list.addAll(ConfigOptionWrapper.createFor(Configs.Hotkeys.HOTKEY_LIST));

        return list;
    }
}
