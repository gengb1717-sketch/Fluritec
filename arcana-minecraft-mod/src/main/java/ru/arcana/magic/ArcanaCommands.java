
package ru.arcana.magic;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;

public final class ArcanaCommands {

    private ArcanaCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register(
            (dispatcher, registryAccess, environment) -> {

                dispatcher.register(
                    CommandManager.literal("arcana")
                        .then(
                            CommandManager.literal("select")
                                .then(
                                    CommandManager.argument(
                                        "spell",
                                        StringArgumentType.word()
                                    )
                                    .suggests((context, builder) -> {
                                        ArcanaSpell.ALL.forEach(
                                            spell -> builder.suggest(spell.id())
                                        );
                                        return builder.buildFuture();
                                    })
                                    .executes(context -> {
                                        String id = StringArgumentType.getString(
                                            context, "spell"
                                        );

                                        ArcanaSpell spell = ArcanaSpell.byId(id);

                                        if (!spell.id().equals(id)) {
                                            context.getSource().sendError(
                                                Text.literal(
                                                    "Unknown spell: " + id
                                                )
                                            );
                                            return 0;
                                        }

                                        MagicEngine.select(
                                            context.getSource().getPlayer(),
                                            spell
                                        );

                                        context.getSource().sendFeedback(
                                            () -> Text.literal(
                                                "Selected spell: " + spell.name()
                                            ),
                                            false
                                        );

                                        return 1;
                                    })
                                )
                        )
                );

            }
        );
    }
}
