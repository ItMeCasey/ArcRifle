package com.itmecasey.arcweapons;

import com.itmecasey.arcdriller.item.ArcDrillItem;
import com.itmecasey.arcweapons.item.ArcRifleItem;
import com.itmecasey.arcweapons.script.RifleApi;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Lets scripts read the running world. */
public final class ScriptReads implements RifleApi.Reader {
    private final MinecraftServer server;

    public ScriptReads(MinecraftServer server) {
        this.server = server;
    }

    @Override
    public Map<String, Object> heldRifle(String player) {
        ServerPlayer who = server.getPlayerList().getPlayerByName(player);
        if (who == null) {
            return null;
        }
        ItemStack stack = who.getMainHandItem().getItem() instanceof ArcRifleItem ? who.getMainHandItem() : who.getOffhandItem();
        if (!(stack.getItem() instanceof ArcRifleItem)) {
            return null;
        }
        Map<String, Object> out = new LinkedHashMap<>(RifleApi.stats(ArcRifleItem.upgrades(stack)));
        out.put("energy", ArcDrillItem.energy(stack));
        out.put("augments", com.itmecasey.arcdriller.ModContent.AUGMENTS.getOrDefault(stack, Map.of()));
        return out;
    }
}
