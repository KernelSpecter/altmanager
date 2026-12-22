package com.kernelspecter.altmanager;

import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

/**
 * Elixe-style alt manager: switch to offline accounts from the main menu or multiplayer screen, or with /alts and a
 * keybind where those menus are replaced (Lunar). A second keybind rejoins the server with the name spelled differently.
 */
@Mod(modid = "altmanager", name = "Alt Manager", version = "1.1",
     acceptedMinecraftVersions = "[1.8.9]", clientSideOnly = true)
public class AltManager {
    private static final int BUTTON_ID = 0x416C74;

    private final Minecraft mc = Minecraft.getMinecraft();
    private AltStore store;
    private SessionSwitcher switcher;
    private SpellingLog spellings;
    private Rejoiner rejoiner;
    private SavedKeys savedKeys;
    private KeyBinding openKey;
    private KeyBinding respellKey;
    private boolean openNextTick;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        store = new AltStore(new File(e.getModConfigurationDirectory(), "altmanager.json"));
        store.load();
        spellings = new SpellingLog(new File(e.getModConfigurationDirectory(), "altmanager-spellings.json"));
        savedKeys = new SavedKeys(new File(e.getModConfigurationDirectory(), "altmanager-keys.json"));
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        switcher = new SessionSwitcher(mc);
        rejoiner = new Rejoiner(mc, switcher, spellings);
        openKey = new KeyBinding("Open Alt Manager", Keyboard.KEY_NONE, "Alt Manager");
        ClientRegistry.registerKeyBinding(openKey);
        respellKey = new KeyBinding("Rejoin with new spelling", Keyboard.KEY_NONE, "Alt Manager");
        ClientRegistry.registerKeyBinding(respellKey);
        ClientCommandHandler.instance.registerCommand(new AltsCommand());
        MinecraftForge.EVENT_BUS.register(this);
    }

    private static boolean hasButton(GuiScreen gui) {
        return gui instanceof GuiMainMenu || gui instanceof GuiMultiplayer;
    }

    private void open(GuiScreen parent) {
        store.load();
        mc.displayGuiScreen(new GuiAltManager(parent, store, switcher));
    }

    @SubscribeEvent
    public void onInitGui(GuiScreenEvent.InitGuiEvent.Post e) {
        if (hasButton(e.gui)) {
            e.buttonList.add(new GuiButton(BUTTON_ID, 4, 4, 90, 20, "Alt Manager"));
        }
    }

    @SubscribeEvent
    public void onAction(GuiScreenEvent.ActionPerformedEvent.Pre e) {
        if (hasButton(e.gui) && e.button.id == BUTTON_ID) {
            e.setCanceled(true);
            open(e.gui);
        }
    }

    @SubscribeEvent
    public void onDraw(GuiScreenEvent.DrawScreenEvent.Post e) {
        if (hasButton(e.gui)) {
            mc.fontRendererObj.drawStringWithShadow("Logged in as §a" + mc.getSession().getUsername(), 100, 10, 0xFFFFFF);
        } else if (e.gui instanceof GuiDisconnected) {
            drawRejoinHint(e.gui);
        }
    }

    private void drawRejoinHint(GuiScreen gui) {
        String text = rejoiner.notice();
        if (text == null) {
            if (respellKey.getKeyCode() == Keyboard.KEY_NONE || !rejoiner.canRejoin()) {
                return;
            }
            text = "§7Press " + GameSettings.getKeyDisplayString(respellKey.getKeyCode())
                    + " to rejoin with a different spelling of " + mc.getSession().getUsername();
        }
        int y = 8;
        for (String line : mc.fontRendererObj.listFormattedStringToWidth(text, gui.width - 20)) {
            gui.drawCenteredString(mc.fontRendererObj, line, gui.width / 2, y, 0xFFFFFF);
            y += 10;
        }
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent e) {
        if (openKey.isPressed() && mc.currentScreen == null) {
            open(null);
        }
    }

    /** Key binds don't work on screens, and right after a kick is when you'd want this one. */
    @SubscribeEvent
    public void onScreenKey(GuiScreenEvent.KeyboardInputEvent.Pre e) {
        if (e.gui instanceof GuiDisconnected && respellKey.getKeyCode() != Keyboard.KEY_NONE
                && Keyboard.getEventKeyState() && Keyboard.getEventKey() == respellKey.getKeyCode()) {
            rejoiner.request();
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) {
            return;
        }
        keepKey(openKey);
        keepKey(respellKey);
        if (respellKey.isPressed() && mc.currentScreen == null) {
            rejoiner.request();
        }
        rejoiner.endTick();
        // /alts runs while the chat is open, which closes right after; open the screen once it has.
        if (openNextTick) {
            openNextTick = false;
            open(mc.currentScreen);
        }
    }

    /** Neither key is set until the player does it in Controls; from then on it stays what they chose. */
    private void keepKey(KeyBinding key) {
        int code = savedKeys.settle(key.getKeyDescription(), key.getKeyCode());
        if (code != key.getKeyCode()) {
            mc.gameSettings.setOptionKeyBinding(key, code);
            KeyBinding.resetKeyBindingArrayAndHash();
        }
    }

    private final class AltsCommand extends CommandBase {
        @Override
        public String getCommandName() {
            return "alts";
        }

        @Override
        public String getCommandUsage(ICommandSender sender) {
            return "/alts";
        }

        @Override
        public void processCommand(ICommandSender sender, String[] args) {
            openNextTick = true;
        }

        @Override
        public int getRequiredPermissionLevel() {
            return 0;
        }

        @Override
        public boolean canCommandSenderUseCommand(ICommandSender sender) {
            return true;
        }
    }
}
