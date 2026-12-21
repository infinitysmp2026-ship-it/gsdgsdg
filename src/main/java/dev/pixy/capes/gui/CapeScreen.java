package dev.pixy.capes.gui;

import dev.pixy.capes.config.CapeType;
import dev.pixy.capes.config.PixyConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class CapeScreen extends Screen {
    private final Screen parent;
    private Button toggle, shadow, phantom;

    public CapeScreen(Screen parent) {
        super(Component.translatable("pixycapes.screen.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2, y = this.height / 2 - 40;
        toggle = addRenderableWidget(Button.builder(toggleLabel(), b -> {
            PixyConfig.get().setEnabled(!PixyConfig.get().enabled);
            refresh();
        }).bounds(cx - 100, y, 200, 20).build());
        shadow = addRenderableWidget(Button.builder(Component.empty(), b -> select(CapeType.SHADOW))
                .bounds(cx - 100, y + 26, 200, 20).build());
        phantom = addRenderableWidget(Button.builder(Component.empty(), b -> select(CapeType.PHANTOM))
                .bounds(cx - 100, y + 52, 200, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(cx - 100, y + 84, 200, 20).build());
        refresh();
    }

    private void select(CapeType t) { PixyConfig.get().setCape(t); refresh(); }

    private Component toggleLabel() {
        return Component.literal("Cape: ").append(PixyConfig.get().enabled ? Component.literal("ON") : Component.literal("OFF"));
    }

    private void refresh() {
        PixyConfig c = PixyConfig.get();
        toggle.setMessage(toggleLabel());
        shadow.setMessage(label(CapeType.SHADOW, c));
        phantom.setMessage(label(CapeType.PHANTOM, c));
    }

    private Component label(CapeType t, PixyConfig c) {
        Component n = Component.translatable(t.langKey);
        return c.capeType() == t ? Component.literal("> ").append(n).append(" <") : n;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 80, 0xFFFFFFFF);
        // Preview: outer face of the selected cape (texture region 1,1 .. 11,17), 6x scale, nearest-neighbour.
        CapeType t = PixyConfig.get().capeType();
        int px = this.width / 2 + 120, py = this.height / 2 - 48;
        g.fill(px - 3, py - 3, px + 63, py + 99, 0xFF1A1A1A);
        g.blit(RenderPipelines.GUI_TEXTURED, t.texturePath, px, py, 1f, 1f, 60, 96, 10, 16, 64, 32);
    }

    @Override
    public void onClose() { this.minecraft.setScreen(parent); }
}
