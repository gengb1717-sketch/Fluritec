package ru.arcana.client.screen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import ru.arcana.client.ArcanaClient;
import ru.arcana.magic.ArcanaSpell;

public final class GrimoireScreen extends Screen {
    private static final int PANEL_W = 456;
    private static final int PANEL_H = 318;
    private int panelX;
    private int panelY;

    public GrimoireScreen() {
        super(Text.literal("Гримуар Арканы"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Deliberately avoid Minecraft's blurred background pass: all grimoire typography
        // and rune geometry stays pixel-sharp, even with shader packs enabled.
        context.fill(0, 0, width, height, 0xA6070B16);
        panelX = (width - PANEL_W) / 2;
        panelY = (height - PANEL_H) / 2;

        // Layered obsidian frame with thin luminous edges.
        context.fill(panelX - 2, panelY - 2, panelX + PANEL_W + 2, panelY + PANEL_H + 2, 0xD9000000);
        context.fill(panelX, panelY, panelX + PANEL_W, panelY + PANEL_H, 0xF00B1020);
        context.fill(panelX + 1, panelY + 1, panelX + PANEL_W - 1, panelY + 34, 0xF0141E35);
        context.fill(panelX + 14, panelY + 36, panelX + PANEL_W - 14, panelY + 37, 0xFF263B59);
        context.fill(panelX, panelY, panelX + PANEL_W, panelY + 2, 0xFF7CEBFF);
        context.fill(panelX, panelY + PANEL_H - 2, panelX + PANEL_W, panelY + PANEL_H, 0xFF3B547B);
        context.fill(panelX, panelY, panelX + 2, panelY + PANEL_H, 0xFF3B547B);
        context.fill(panelX + PANEL_W - 2, panelY, panelX + PANEL_W, panelY + PANEL_H, 0xFF3B547B);

        context.drawTextWithShadow(textRenderer, "A R C A N A", panelX + 18, panelY + 12, 0xFFF2F7FF);
        context.drawTextWithShadow(textRenderer, "АТЛАС ПЯТИ ШКОЛ", panelX + 140, panelY + 13, 0xFF93A9C9);
        context.drawTextWithShadow(textRenderer, "B", panelX + PANEL_W - 28, panelY + 12, 0xFF7CEBFF);

        drawSchoolList(context, mouseX, mouseY);
        drawSelectedPanel(context);
        drawFooter(context);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawSchoolList(DrawContext context, int mouseX, int mouseY) {
        int x = panelX + 15;
        int y = panelY + 48;
        context.drawTextWithShadow(textRenderer, "ШКОЛЫ", x + 3, y - 12, 0xFF7F93B4);
        for (int i = 0; i < ArcanaSpell.ALL.size(); i++) {
            ArcanaSpell spell = ArcanaSpell.ALL.get(i);
            int rowY = y + i * 36;
            boolean selected = spell.id().equals(ArcanaClient.getSelected().id());
            boolean hovered = mouseX >= x && mouseX <= x + 174 && mouseY >= rowY && mouseY <= rowY + 30;
            int base = selected ? 0xE0263A57 : (hovered ? 0xB51A2A43 : 0x8E111B2D);
            context.fill(x, rowY, x + 174, rowY + 30, base);
            context.fill(x, rowY, x + 3, rowY + 30, 0xFF000000 | spell.color());
            drawRune(context, x + 19, rowY + 15, spell.color(), selected ? 1.0 : 0.76);
            context.drawTextWithShadow(textRenderer, spell.name(), x + 36, rowY + 5, selected ? 0xFFFFFFFF : 0xFFC0CBE0);
            context.drawTextWithShadow(textRenderer, spell.school(), x + 36, rowY + 17, 0xFF8293AE);
            if (selected) context.fill(x + 164, rowY + 12, x + 169, rowY + 18, 0xFF7CEBFF);
        }
        context.drawTextWithShadow(textRenderer, "ВЫБЕРИ ШКОЛУ", x + 2, y + 189, 0xFF637897);
        context.drawTextWithShadow(textRenderer, "ПЯТЬ ПУТЕЙ  •  ОДИН ФОЛИАНТ", x + 2, y + 211, 0xFF536987);
    }

    private void drawSelectedPanel(DrawContext context) {
        ArcanaSpell spell = ArcanaClient.getSelected();
        int rightX = panelX + 207;
        int top = panelY + 48;
        int accent = 0xFF000000 | spell.color();
        context.fill(rightX, top, panelX + PANEL_W - 15, panelY + PANEL_H - 42, 0xF00B1425);
        context.fill(rightX, top, rightX + 2, panelY + PANEL_H - 42, accent);
        context.fill(rightX + 12, top + 12, panelX + PANEL_W - 27, top + 13, 0xFF263B59);
        context.fill(rightX + 12, panelY + PANEL_H - 55, panelX + PANEL_W - 27, panelY + PANEL_H - 54, 0xFF263B59);

        drawSigil(context, rightX + 113, top + 76, spell.color());
        context.drawCenteredTextWithShadow(textRenderer, spell.school(), rightX + 113, top + 138, accent);
        context.drawCenteredTextWithShadow(textRenderer, spell.name(), rightX + 113, top + 154, 0xFFF2F6FF);
        context.drawCenteredTextWithShadow(textRenderer, spell.description(), rightX + 113, top + 173, 0xFFB7C5DB);
        drawWrappedDetail(context, spell.detail(), rightX + 16, top + 194, 198, 0xFF91A4C1);
        context.drawCenteredTextWithShadow(textRenderer, "ПЕРЕЗАРЯДКА  " + spell.cooldownSeconds() + " сек.", rightX + 113, panelY + PANEL_H - 48, 0xFF7CEBFF);
    }

    private void drawFooter(DrawContext context) {
        context.fill(panelX + 15, panelY + PANEL_H - 29, panelX + PANEL_W - 15, panelY + PANEL_H - 28, 0xFF263B59);
        context.drawTextWithShadow(textRenderer, "1–5  ШКОЛЫ", panelX + 18, panelY + PANEL_H - 19, 0xFF91A4C1);
        context.drawCenteredTextWithShadow(textRenderer, "ПКМ С ФОЛИАНТОМ — СОТВОРИТЬ", panelX + PANEL_W / 2 + 20, panelY + PANEL_H - 19, 0xFFD8E5F6);
        context.drawTextWithShadow(textRenderer, "ESC  ЗАКРЫТЬ", panelX + PANEL_W - 100, panelY + PANEL_H - 19, 0xFF91A4C1);
    }

    private void drawSigil(DrawContext context, int cx, int cy, int color) {
        double time = System.nanoTime() / 1_000_000_000.0;
        int accent = 0xFF000000 | color;
        // Two procedural rings made from tiny quads; their phase changes every frame.
        for (int i = 0; i < 72; i++) {
            double angle = Math.PI * 2.0 * i / 72.0 + time * 0.18;
            double radius = 47 + Math.sin(angle * 5.0 + time) * 2.0;
            int px = cx + (int) (Math.cos(angle) * radius);
            int py = cy + (int) (Math.sin(angle) * radius * 0.62);
            int size = i % 6 == 0 ? 3 : 1;
            context.fill(px - size, py - size, px + size + 1, py + size + 1, accent);
        }
        for (int i = 0; i < 9; i++) {
            double angle = Math.PI * 2.0 * i / 9.0 - time * 0.26;
            int px = cx + (int) (Math.cos(angle) * 29);
            int py = cy + (int) (Math.sin(angle) * 18);
            drawLine(context, cx, cy, px, py, 0x8A000000 | color);
            drawDiamond(context, px, py, 3, accent);
        }
        drawDiamond(context, cx, cy, 7, 0xFFEAFBFF);
        context.fill(cx - 1, cy - 1, cx + 2, cy + 2, accent);
    }

    private void drawRune(DrawContext context, int cx, int cy, int color, double scale) {
        int s = Math.max(2, (int) (5 * scale));
        int accent = 0xFF000000 | color;
        context.fill(cx - 1, cy - s, cx + 2, cy + s + 1, accent);
        context.fill(cx - s, cy - 1, cx + s + 1, cy + 2, accent);
        context.fill(cx - s + 2, cy - s + 2, cx - s + 4, cy - s + 4, 0xFFDDFBFF);
        context.fill(cx + s - 2, cy + s - 2, cx + s, cy + s, 0xFFDDFBFF);
    }

    private void drawDiamond(DrawContext context, int x, int y, int radius, int color) {
        for (int i = 0; i <= radius; i++) {
            context.fill(x - i, y - radius + i, x + i + 1, y - radius + i + 1, color);
            context.fill(x - i, y + radius - i, x + i + 1, y + radius - i + 1, color);
        }
    }

    private void drawLine(DrawContext context, int x1, int y1, int x2, int y2, int color) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        for (int i = 0; i <= steps; i++) {
            float t = steps == 0 ? 0 : i / (float) steps;
            int x = Math.round(x1 + (x2 - x1) * t);
            int y = Math.round(y1 + (y2 - y1) * t);
            context.fill(x, y, x + 1, y + 1, color);
        }
    }

    private void drawWrappedDetail(DrawContext context, String text, int x, int y, int width, int color) {
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        int lineY = y;
        for (String word : words) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (textRenderer.getWidth(candidate) > width && !line.isEmpty()) {
                context.drawTextWithShadow(textRenderer, line.toString(), x, lineY, color);
                lineY += 11;
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (!line.isEmpty()) context.drawTextWithShadow(textRenderer, line.toString(), x, lineY, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = panelX + 15;
        int y = panelY + 48;
        if (button == 0 && mouseX >= x && mouseX <= x + 174) {
            for (int i = 0; i < ArcanaSpell.ALL.size(); i++) {
                int rowY = y + i * 36;
                if (mouseY >= rowY && mouseY <= rowY + 30) {
                    ArcanaClient.setSelected(ArcanaSpell.ALL.get(i));
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode >= GLFW.GLFW_KEY_1 && keyCode <= GLFW.GLFW_KEY_5) {
            ArcanaClient.setSelected(ArcanaSpell.ALL.get(keyCode - GLFW.GLFW_KEY_1));
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_B) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(null);
    }
}
