package dev.kryze94;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class Kryze94Screen extends Screen {
    public Kryze94Screen() {
        super(Text.literal("KRYZE94"));
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        int y = this.height / 2 - 36;

        this.addDrawableChild(ButtonWidget.builder(hudLabel(), button -> {
            Kryze94Config.hudEnabled = !Kryze94Config.hudEnabled;
            button.setMessage(hudLabel());
        }).dimensions(x, y, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(targetLabel(), button -> {
            Kryze94Config.targetHudEnabled = !Kryze94Config.targetHudEnabled;
            button.setMessage(targetLabel());
        }).dimensions(x, y + 26, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Close"), button -> this.close())
                .dimensions(x, y + 58, 200, 20).build());
    }

    private static Text hudLabel() {
        return Text.literal("HUD: " + (Kryze94Config.hudEnabled ? "ON" : "OFF"));
    }

    private static Text targetLabel() {
        return Text.literal("Mob Target HUD: " + (Kryze94Config.targetHudEnabled ? "ON" : "OFF"));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Override the vanilla blurred background; this screen uses a solid background.
        context.fill(0, 0, this.width, this.height, 0xE6101018);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2,
                this.height / 2 - 65, 0xFF8B5CF6);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
