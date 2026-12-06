package com.verve.lite;

import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.hotkeys.IKeybindManager;
import fi.dy.masa.malilib.hotkeys.IKeybindProvider;
import fi.dy.masa.malilib.hotkeys.KeyAction;
import fi.dy.masa.malilib.util.InfoUtils;

public class InputHandler implements IKeybindProvider
{
    private static final InputHandler INSTANCE = new InputHandler();

    private InputHandler()
    {
        Configs.Hotkeys.OPEN_CONFIG.getKeybind().setCallback((action, key) -> {
            if (action == KeyAction.PRESS)
            {
                GuiBase.openGui(new VerveLiteConfigGui());
                return true;
            }
            return false;
        });

        Configs.Hotkeys.PING_BLOCK.getKeybind().setCallback((action, key) -> {
            if (action == KeyAction.PRESS)
            {
                PingManager.getInstance().tryPingTargetedBlock();
                return true;
            }
            return false;
        });

        Configs.Hotkeys.TOGGLE_CANT_MISS.getKeybind().setCallback((action, key) -> toggle(action, Configs.Generic.CANT_MISS));
        Configs.Hotkeys.TOGGLE_AUTO_PURCHASE.getKeybind().setCallback((action, key) -> toggle(action, Configs.Generic.AUTO_PURCHASE));
    }

    public static InputHandler getInstance()
    {
        return INSTANCE;
    }

    private static boolean toggle(KeyAction action, ConfigBoolean config)
    {
        if (action != KeyAction.PRESS)
        {
            return false;
        }

        config.setBooleanValue(! config.getBooleanValue());
        InfoUtils.printActionbarMessage("Verve Lite: " + config.getName() + " = " + (config.getBooleanValue() ? "ON" : "OFF"));
        return true;
    }

    @Override
    public void addKeysToMap(IKeybindManager manager)
    {
        for (var hotkey : Configs.Hotkeys.HOTKEY_LIST)
        {
            manager.addKeybindToMap(hotkey.getKeybind());
        }
    }

    @Override
    public void addHotkeys(IKeybindManager manager)
    {
        manager.addHotkeysForCategory("Verve Lite", "verve_lite.hotkeys", Configs.Hotkeys.HOTKEY_LIST);
    }
}
