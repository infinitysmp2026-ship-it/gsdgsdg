package dev.pixy.capes.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.pixy.capes.config.CapeType;
import dev.pixy.capes.config.PixyConfig;
import dev.pixy.capes.gui.CapeScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.network.chat.Component;

public class PixyCapesClient implements ClientModInitializer {
    private static boolean openScreen;

    @Override
    public void onInitializeClient() {
        PixyConfig.load();

        // Open the GUI one tick later so closing the chat screen doesn't immediately close it.
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (openScreen) { openScreen = false; mc.setScreen(new CapeScreen(null)); }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("pixycapes")
                .executes(ctx -> { openScreen = true; return 1; })
                .then(ClientCommandManager.literal("on").executes(ctx -> {
                    PixyConfig.get().setEnabled(true);
                    ctx.getSource().sendFeedback(Component.literal("PIXY cape enabled")); return 1; }))
                .then(ClientCommandManager.literal("off").executes(ctx -> {
                    PixyConfig.get().setEnabled(false);
                    ctx.getSource().sendFeedback(Component.literal("PIXY cape disabled")); return 1; }))
                .then(ClientCommandManager.literal("set")
                    .then(ClientCommandManager.argument("cape", StringArgumentType.word())
                        .suggests((c, b) -> { for (CapeType t : CapeType.values()) b.suggest(t.id); return b.buildFuture(); })
                        .executes(ctx -> {
                            CapeType t = CapeType.byId(StringArgumentType.getString(ctx, "cape"));
                            PixyConfig.get().setCape(t);
                            ctx.getSource().sendFeedback(Component.translatable(t.langKey).append(" selected")); return 1; })))));
    }
}
