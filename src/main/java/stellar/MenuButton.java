package stellar;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuButton extends AbstractWidget {
    private final Runnable action;
    private float hover;
    private long last = System.currentTimeMillis();

    public MenuButton(int x, int y, String label, Runnable action) {
        super(x, y, 140, 20, Component.literal(label));
        this.action = action;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        float step = (now - last) / 140f;
        last = now;
        hover = Math.max(0, Math.min(1, hover + (isHoveredOrFocused() ? step : -step)));

        int x = getX(), y = getY();
        g.fill(x, y, x + width, y + height, (int) (hover * 24) << 24 | 0xFFFFFF);
        if (hover > 0) g.fill(x, y + 4, x + 2, y + height - 4, (int) (hover * 255) << 24 | 0x9DB4FF);
        int grey = 150 + (int) (hover * 105);
        g.drawString(Minecraft.getInstance().font, getMessage(), x + 6 + (int) (hover * 4), y + 6,
                0xFF000000 | grey << 16 | grey << 8 | grey, false);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        action.run();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!isFocused() || !event.isSelection()) return false;
        playDownSound(Minecraft.getInstance().getSoundManager());
        action.run();
        return true;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {
        defaultButtonNarrationText(out);
    }
}
