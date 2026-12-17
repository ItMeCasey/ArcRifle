package com.itmecasey.arcweapons;

import com.itmecasey.arcdriller.item.ArcDrillItem;
import com.itmecasey.arcweapons.item.ArcWeaponItem;
import com.itmecasey.arcweapons.script.WeaponApi;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Lets scripts read the running world. */
public final class ScriptReads implements WeaponApi.Reader {
    private final MinecraftServer server;

    public ScriptReads(MinecraftServer server) {
        this.server = server;
    }

    @Override
    public Map<String, Object> heldWeapon(String player) {
        ServerPlayer who = server.getPlayerList().getPlayerByName(player);
        return who == null ? null : read(who);
    }

    /** What the player holds, main hand first. */
    public static Map<String, Object> read(ServerPlayer who) {
        ItemStack stack = who.getMainHandItem().getItem() instanceof ArcWeaponItem ? who.getMainHandItem() : who.getOffhandItem();
        if (!(stack.getItem() instanceof ArcWeaponItem weapon)) {
            return null;
        }
        Map<String, Object> out = new LinkedHashMap<>(WeaponApi.stats(weapon.chips(stack)));
        if (weapon.weapon().usesCells()) {
            out.put("ammo", stack.getOrDefault(ModContent.AMMO, 0));
            out.put("reloading", stack.has(ModContent.RELOAD));
        } else {
            out.put("energy", ArcDrillItem.energy(stack));
        }
        out.put("augments", weapon.fittedAugments(stack));
        return out;
    }
}
