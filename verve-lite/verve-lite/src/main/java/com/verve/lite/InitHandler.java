package com.verve.lite;

import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.event.InputEventHandler;
import fi.dy.masa.malilib.event.RenderEventHandler;
import fi.dy.masa.malilib.event.TickHandler;
import fi.dy.masa.malilib.interfaces.IInitializationHandler;
import fi.dy.masa.malilib.registry.Registry;
import fi.dy.masa.malilib.util.data.ModInfo;

public class InitHandler implements IInitializationHandler
{
    @Override
    public void registerModHandlers()
    {
        Registry.CONFIG_SCREEN.registerConfigScreenFactory(
                new ModInfo(VerveLite.MOD_ID, "Verve Lite", VerveLiteConfigGui::new));

        ConfigManager.getInstance().registerConfigHandler(VerveLite.MOD_ID, new Configs());

        InputEventHandler.getKeybindManager().registerKeybindProvider(InputHandler.getInstance());

        TickHandler.getInstance().registerClientTickHandler(PingManager.getInstance());
        RenderEventHandler.getInstance().registerWorldLastRenderer(PingManager.getInstance());
    }
}
