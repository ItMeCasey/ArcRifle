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

class RifleScriptApiTest {
    private static RifleScriptEvents.Event event(String name, int count) {
        return new RifleScriptEvents.Event(name, "Steve", "minecraft:overworld", 0, 0, 0, "minecraft:zombie", count, 6.0);
    }

    @Test
    void listenersHearTheirEventAndReloadDropsOnlyTheirOwn() {
        List<String> heard = new ArrayList<>();
        RifleApi server = new RifleApi("SERVER");
        RifleApi startup = new RifleApi("STARTUP");
        server.on("shot", e -> heard.add("server " + e.count()));
        startup.on("shot", e -> heard.add("startup " + e.count()));
        startup.on("kill", e -> heard.add("kill " + e.subject()));
        server.on("shot", e -> {
            throw new IllegalStateException("a broken script");
        });
        RifleScriptEvents.fire(event("shot", 3));
        assertEquals(List.of("server 3", "startup 3"), heard);
        heard.clear();
        RifleScriptEvents.fire(event("kill", 0));
        assertEquals(List.of("kill minecraft:zombie"), heard);
        RifleScriptEvents.clear("SERVER");
        heard.clear();
        RifleScriptEvents.fire(event("shot", 4));
        assertEquals(List.of("startup 4"), heard);
        startup.clearListeners();
        assertFalse(RifleScriptEvents.heard("shot"));
        assertFalse(RifleScriptEvents.heard("kill"));
        assertThrows(IllegalArgumentException.class, () -> server.on("fired", e -> { }));
    }

    @Test
    void statsFollowTheChips() {
        RifleApi api = new RifleApi("SERVER");
        assertEquals(10, api.augments().size());
        assertEquals(3, api.augments().get("life_draw"));
        assertEquals(16, api.statsFor(Map.of()).get("range"));
        assertEquals(3, api.statsFor(Map.of("chain_arc", 3.0)).get("chainHops"));
        assertEquals(true, api.statsFor(Map.of("targeting", 1.0)).get("friendFilter"));
    }

    @Test
    void readsGiveNothingWithoutAServer() {
        assertNull(new RifleApi("SERVER").heldRifle("Steve"));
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
