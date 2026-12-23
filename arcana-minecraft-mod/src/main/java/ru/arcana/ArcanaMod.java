package ru.arcana;

import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import ru.arcana.item.ArcanaItems;
import ru.arcana.magic.ArcanaCommands;

public final class ArcanaMod implements ModInitializer {
    public static final String MOD_ID = "arcana";

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ArcanaItems.register();
        ArcanaCommands.register();
    }
}
