package stellar;

import com.mojang.realmsclient.RealmsMainScreen;
import java.util.Random;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final float[][] STARS = new float[120][4];

    static {
        Random r = new Random(7);
        for (float[] s : STARS) {
            s[0] = r.nextFloat();
            s[1] = r.nextFloat();
            s[2] = r.nextFloat();          // depth
            s[3] = r.nextFloat() * 6.28f;  // twinkle phase
        }
    }

    private int left, top;

    public MenuScreen() {
        super(Component.literal("Main menu"));
    }

    @Override
    protected void init() {
        left = Math.max(16, width / 13);
        top = Math.max(12, height / 2 - 100);
        int y = top + 48;

        y = add(y, "Singleplayer", () -> minecraft.setScreen(new SelectWorldScreen(this)));
        y = add(y, "Multiplayer", () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
        y = add(y, "Minecraft Realms", () -> minecraft.setScreen(new RealmsMainScreen(this)));
        if (FabricLoader.getInstance().isModLoaded("modmenu")) y = add(y, "Mods", this::openMods);
        y = add(y, "Options...", () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        add(y, "Quit Game", minecraft::stop);

        int h = Math.min(180, height * 3 / 5);
        PlayerSkinWidget player = new PlayerSkinWidget(h * 2 / 3, h, minecraft.getEntityModels(),
                minecraft.getSkinManager().createLookup(minecraft.getGameProfile(), false));
        player.setPosition(width * 2 / 3 - h / 3, (height - h) / 2);
        addRenderableWidget(player);
    }

    private int add(int y, String label, Runnable action) {
        addRenderableWidget(new MenuButton(left - 6, y, label, action));
        return y + 23;
    }

    private void openMods() {
        try {
            Class<?> c = Class.forName("com.terraformersmc.modmenu.gui.ModsScreen");
            minecraft.setScreen((Screen) c.getConstructor(Screen.class).newInstance(this));
        } catch (ReflectiveOperationException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xFF000000);
        double t = System.currentTimeMillis() / 1000.0;
        for (float[] s : STARS) {
            int x = (int) ((s[0] * width + t * (1 + s[2] * 5)) % width);
            int y = (int) (s[1] * height);
            int size = s[2] > 0.82f ? 2 : 1;
            int alpha = (int) (60 + s[2] * 130 + Math.sin(t * 1.5 + s[3]) * 40);
            g.fill(x, y, x + size, y + size, alpha << 24 | 0xFFFFFF);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.pose().pushMatrix();
        g.pose().translate(left, top);
        g.pose().scale(1.6f, 1.6f);
        g.drawString(font, "Stellar Menu", 0, 0, 0xFFFFFFFF, false);
        g.pose().popMatrix();
        g.drawString(font, "Version 1.0.0  |  1.21.11", left, top + 18, 0xFF6F7C91, false);
        g.fill(left, top + 34, left + 130, top + 35, 0x339DB4FF);
        g.drawString(font, "Not affiliated with Mojang or Microsoft", left, height - 14, 0xFF4A5568, false);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
