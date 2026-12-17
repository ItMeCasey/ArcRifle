package com.itmecasey.arcweapons;

import com.itmecasey.arcweapons.item.ArcRifleItem;
import java.util.function.Function;
import net.minecraft.world.item.Item;

/** What a loader sets before the items are made. */
public final class LoaderHooks {
    /** Loaders whose item class needs an override (the re-equip animation) put their own here. */
    public static Function<Item.Properties, ArcRifleItem> rifleFactory = ArcRifleItem::new;

    private LoaderHooks() {
    }
}
