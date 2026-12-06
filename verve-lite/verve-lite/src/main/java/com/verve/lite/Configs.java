package com.verve.lite;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import fi.dy.masa.malilib.config.ConfigUtils;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.IConfigHandler;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.config.options.ConfigHotkey;
import fi.dy.masa.malilib.config.options.ConfigInteger;
import fi.dy.masa.malilib.config.options.ConfigString;
import fi.dy.masa.malilib.util.FileUtils;
import fi.dy.masa.malilib.util.data.json.JsonUtils;

/**
 * Settings are stored in config/verve_lite.json (there is no in-game config screen yet).
 */
public class Configs implements IConfigHandler
{
    private static final String CONFIG_FILE_NAME = VerveLite.MOD_ID + ".json";

    public static class Generic
    {
        public static final ConfigBoolean CANT_MISS = new ConfigBoolean("cantMiss", true,
                "Only lets you place a block where the schematic has a missing block,\n"
              + "while holding the correct item. You still need to aim at a real block\n"
              + "(no mid-air placing). Does nothing outside the schematic area.");

        public static final ConfigBoolean CANT_MISS_ORIENTATION_CHECK = new ConfigBoolean("cantMissOrientationCheck", true,
                "Also blocks the placement if the block would end up facing the wrong way\n"
              + "(facing, half, axis, slab type) compared to the schematic.");

        public static final ConfigBoolean AUTO_SELECT = new ConfigBoolean("autoSelect", true,
                "When you click with the wrong item, moves the correct block into your hand\n"
              + "(from the hotbar or the main inventory) and cancels that click.\n"
              + "Click again to place it. Needs cantMiss to be on.");

        public static final ConfigBoolean AUTO_PURCHASE = new ConfigBoolean("autoPurchase", false,
                "When you try to place a block you have none of, runs the shop command\n"
              + "to buy a stack of it (Complex MC: /shop <item> <amount>).");

        public static final ConfigBoolean PRE_PURCHASE = new ConfigBoolean("prePurchase", false,
                "Also buys more when you are holding the right item but have fewer than 9 left.\n"
              + "Needs autoPurchase to be on.");

        public static final ConfigString SHOP_COMMAND = new ConfigString("shopCommand", "shop {item} {amount}",
                "Command to run, without the leading slash.\n"
              + "{item} = item id without namespace (e.g. stone_bricks), {amount} = stack size.");

        public static final ConfigInteger PURCHASE_DELAY_MS = new ConfigInteger("purchaseDelayMs", 100, 0, 5000,
                "Minimum time between two shop commands, in milliseconds.");

        public static final ConfigInteger PING_DURATION_SECONDS = new ConfigInteger("pingDurationSeconds", 15, 1, 600,
                "How long a ping stays visible.");

        public static final ConfigInteger PING_RANGE = new ConfigInteger("pingRange", 256, 8, 1024,
                "How far a ping reaches when you are not aiming at a block (in blocks).");

        public static final ConfigInteger PING_COOLDOWN_SECONDS = new ConfigInteger("pingCooldownSeconds", 5, 0, 60,
                "Minimum time between two pings.");

        public static final List<IConfigBase> OPTIONS = List.of(
                CANT_MISS,
                CANT_MISS_ORIENTATION_CHECK,
                AUTO_SELECT,
                AUTO_PURCHASE,
                PRE_PURCHASE,
                SHOP_COMMAND,
                PURCHASE_DELAY_MS,
                PING_DURATION_SECONDS,
                PING_RANGE,
                PING_COOLDOWN_SECONDS
        );
    }

    public static class Hotkeys
    {
        public static final ConfigHotkey OPEN_CONFIG = new ConfigHotkey("openConfig", "U",
                "Opens the Verve Lite settings screen.");

        public static final ConfigHotkey PING_BLOCK = new ConfigHotkey("pingBlock", "LEFT",
                "Ping the block you are looking at (highlights it for a while).");

        public static final ConfigHotkey TOGGLE_CANT_MISS = new ConfigHotkey("toggleCantMiss", "LEFT_BRACKET",
                "Toggle the cantMiss option.");

        public static final ConfigHotkey TOGGLE_AUTO_PURCHASE = new ConfigHotkey("toggleAutoPurchase", "",
                "Toggle the autoPurchase option.");

        public static final List<ConfigHotkey> HOTKEY_LIST = List.of(
                OPEN_CONFIG,
                PING_BLOCK,
                TOGGLE_CANT_MISS,
                TOGGLE_AUTO_PURCHASE
        );
    }

    public static void loadFromFile()
    {
        Path configFile = FileUtils.getConfigDirectory().resolve(CONFIG_FILE_NAME);

        if (Files.exists(configFile) && Files.isReadable(configFile))
        {
            JsonElement element = JsonUtils.parseJsonFile(configFile);

            if (element != null && element.isJsonObject())
            {
                JsonObject root = element.getAsJsonObject();
                ConfigUtils.readConfigBase(root, "Generic", Generic.OPTIONS);
                ConfigUtils.readConfigBase(root, "Hotkeys", Hotkeys.HOTKEY_LIST);
            }
        }
        else
        {
            // First launch: write the defaults so the file exists
            saveToFile();
        }
    }

    public static void saveToFile()
    {
        Path dir = FileUtils.getConfigDirectory();

        if (Files.isDirectory(dir) || dir.toFile().mkdirs())
        {
            JsonObject root = new JsonObject();
            ConfigUtils.writeConfigBase(root, "Generic", Generic.OPTIONS);
            ConfigUtils.writeConfigBase(root, "Hotkeys", Hotkeys.HOTKEY_LIST);
            JsonUtils.writeJsonToFile(root, dir.resolve(CONFIG_FILE_NAME));
        }
    }

    @Override
    public void load()
    {
        loadFromFile();
    }

    @Override
    public void save()
    {
        saveToFile();
    }
}
