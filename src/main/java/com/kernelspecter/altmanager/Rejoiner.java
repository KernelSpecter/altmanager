package com.kernelspecter.altmanager;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.fml.client.FMLClientHandler;

/**
 * Leaves the server and joins it again with a different spelling (upper/lower case) of the same name. Also logs each
 * login to a server, so a spelling isn't picked again within two days.
 */
final class Rejoiner {
    private final Minecraft mc;
    private final SessionSwitcher switcher;
    private final SpellingLog spellings;
    private final Random random = new Random();
    private NetHandlerPlayClient connection;
    /** The last server joined. Kept here because the game forgets it on a kick. */
    private ServerData server;
    private boolean checksAccounts;
    private boolean requested;
    private String joiningAs;
    private String notice;

    Rejoiner(Minecraft mc, SessionSwitcher switcher, SpellingLog spellings) {
        this.mc = mc;
        this.switcher = switcher;
        this.spellings = spellings;
    }

    /** Rejoins at the end of the tick: the game crashes if the world goes away while it is handling keys. */
    void request() {
        requested = true;
    }

    boolean canRejoin() {
        return server != null && !checksAccounts;
    }

    /** Why the last request did nothing, for the disconnect screen (which has no chat). Null if there's nothing to say. */
    String notice() {
        return notice;
    }

    void endTick() {
        ServerData current = mc.getCurrentServerData();
        if (current != null && current != server) {
            server = current;
            checksAccounts = false;
            notice = null;
        }
        NetHandlerPlayClient now = mc.getNetHandler();
        if (now != connection) {
            connection = now;
            if (now != null && !mc.isIntegratedServerRunning()) {
                joined(now);
            }
        }
        if (requested) {
            requested = false;
            rejoin();
        }
    }

    private void joined(NetHandlerPlayClient net) {
        String name = mc.getSession().getUsername();
        // Only servers that check accounts turn encryption on. The spelling makes no difference to those.
        checksAccounts = net.getNetworkManager().getIsencrypted();
        if (!checksAccounts) {
            spellings.markUsed(name, System.currentTimeMillis());
        }
        notice = null;
        if (name.equals(joiningAs)) {
            say("§aRejoined as " + name);
        }
        joiningAs = null;
    }

    private void rejoin() {
        boolean inWorld = mc.theWorld != null;
        if (server == null || inWorld && (mc.isIntegratedServerRunning() || mc.getCurrentServerData() == null)) {
            say("§cYou're not on a server, so there is nothing to rejoin.");
            return;
        }
        if (checksAccounts) {
            say("§cThis server checks Minecraft accounts, so a different spelling can't join it.");
            return;
        }
        String current = mc.getSession().getUsername();
        long now = System.currentTimeMillis();
        String next = spellings.next(current, now, random);
        if (next == null) {
            say("§c" + spellings.whyNone(current, now));
            return;
        }
        if (!switcher.switchTo(next)) {
            say("§cCouldn't switch account (see the log).");
            return;
        }
        joiningAs = next;
        notice = null;
        if (inWorld) {
            mc.theWorld.sendQuittingDisconnectingPacket();
        }
        FMLClientHandler.instance().connectToServer(new GuiMultiplayer(new GuiMainMenu()), server);
    }

    private void say(String message) {
        if (mc.thePlayer != null) {
            mc.thePlayer.addChatMessage(new ChatComponentText("§7[Alt Manager] " + message));
        } else {
            notice = message;
        }
    }
}
