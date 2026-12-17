package com.itmecasey.arcweapons.script;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WeaponScriptApiTest {
    private static WeaponScriptEvents.Event event(String name, int count) {
        return new WeaponScriptEvents.Event(name, "Steve", "minecraft:overworld", 0, 0, 0, "minecraft:zombie", count, 6.0, "rifle");
    }

    @Test
    void listenersHearTheirEventAndReloadDropsOnlyTheirOwn() {
        List<String> heard = new ArrayList<>();
        WeaponApi server = new WeaponApi("SERVER");
        WeaponApi startup = new WeaponApi("STARTUP");
        server.on("shot", e -> heard.add("server " + e.count()));
        startup.on("shot", e -> heard.add("startup " + e.count()));
        startup.on("kill", e -> heard.add("kill " + e.subject()));
        server.on("shot", e -> {
            throw new IllegalStateException("a broken script");
        });
        WeaponScriptEvents.fire(event("shot", 3));
        assertEquals(List.of("server 3", "startup 3"), heard);
        heard.clear();
        WeaponScriptEvents.fire(event("kill", 0));
        assertEquals(List.of("kill minecraft:zombie"), heard);
        WeaponScriptEvents.clear("SERVER");
        heard.clear();
        WeaponScriptEvents.fire(event("shot", 4));
        assertEquals(List.of("startup 4"), heard);
        startup.clearListeners();
        assertFalse(WeaponScriptEvents.heard("shot"));
        assertFalse(WeaponScriptEvents.heard("kill"));
        assertThrows(IllegalArgumentException.class, () -> server.on("fired", e -> { }));
    }

    @Test
    void statsFollowTheChips() {
        WeaponApi api = new WeaponApi("SERVER");
        assertEquals(10, api.augments().size());
        assertEquals(3, api.augments().get("life_draw"));
        assertEquals(16, api.statsFor(Map.of()).get("range"));
        assertEquals(3, api.statsFor(Map.of("chain_arc", 3.0)).get("chainHops"));
        assertEquals(true, api.statsFor(Map.of("targeting", 1.0)).get("friendFilter"));
    }

    @Test
    void everyWeaponIsCovered() {
        WeaponApi api = new WeaponApi("SERVER");
        assertEquals(List.of("rifle", "pistol", "smg", "bow", "sword"), api.weapons());
        assertEquals("arcweapons:arc_bow", api.item("bow"));
        assertEquals(3, api.augments("pistol").get("ricochet"));
        assertFalse(api.augments("sword").containsKey("range"));
        assertEquals(36, api.statsFor("pistol", Map.of("capacity", 5.0)).get("magazine"));
        assertEquals(5, api.statsFor("smg", Map.of("overdrive", 5.0)).get("overdrive"));
        assertEquals(5, api.statsFor("bow", Map.of("multishot", 3.0)).get("arrows"));
        assertEquals(12, api.statsFor("sword", Map.of("parry", 3.0)).get("parryTicks"));
        assertThrows(IllegalArgumentException.class, () -> api.augments("cannon"));
    }

    @Test
    void readsGiveNothingWithoutAServer() {
        assertNull(new WeaponApi("SERVER").heldRifle("Steve"));
    }

    @Test
    void theKubeHelperIsWrittenOnceAndKept(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("kubejs/startup_scripts/arcweapons.js");
        assertTrue(KubeJsBridge.writeHelper(dir));
        assertEquals(KubeJsBridge.SCRIPT, Files.readString(file));
        Files.writeString(file, "mine");
        assertTrue(KubeJsBridge.writeHelper(dir));
        assertEquals("mine", Files.readString(file));
    }

    @Test
    void withoutTheScriptModsNothingInstalls(@TempDir Path dir) {
        assertFalse(ModJsBridge.install());
        assertFalse(KubeJsBridge.install(dir));
    }
}
