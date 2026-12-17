package com.itmecasey.arcweapons;

import com.itmecasey.arcweapons.item.ArcGunItem;
import java.util.function.BiFunction;
import net.minecraft.world.item.Item;

/** What a loader's entry point may replace, before {@link ArcWeapons#init} runs. */
public final class LoaderHooks {
    /** Builds the pistol and the SMG. A loader that takes the first person reload motion from the item class sets its own subclass. */
    public static BiFunction<Item.Properties, Weapon, ArcGunItem> gunFactory = ArcGunItem::new;

    private LoaderHooks() {
    }
}
