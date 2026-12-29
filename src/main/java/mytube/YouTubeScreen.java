package mytube;

import com.cinemamod.mcef.MCEF;
import com.cinemamod.mcef.MCEFBrowser;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class YouTubeScreen extends Screen {
    private static final int MARGIN = 20;
    private MCEFBrowser browser;

    public YouTubeScreen() {
        super(Component.literal("YouTube"));
    }

    @Override
    protected void init() {
        if (!MCEF.isInitialized()) return;
        if (browser == null) browser = MCEF.createBrowser("https://www.youtube.com", false);
        browser.resize(px(width - MARGIN * 2), px(height - MARGIN * 2));
        browser.setFocus(true);
    }

    // Converts Minecraft GUI units to browser pixels
    private int px(double guiUnits) {
        return (int) (guiUnits * minecraft.getWindow().getGuiScale());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        Identifier texture = browser == null ? null : browser.getTextureIdentifier();
        if (texture == null) {
            graphics.drawCenteredString(font, "Loading browser...", width / 2, height / 2, 0xFFFFFFFF);
            return;
        }
        int w = width - MARGIN * 2;
        int h = height - MARGIN * 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, MARGIN, MARGIN, 0, 0, w, h, w, h);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (browser == null) return false;
        browser.sendMousePress(px(event.x() - MARGIN), px(event.y() - MARGIN), event.button());
        browser.setFocus(true);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (browser == null) return false;
        browser.sendMouseRelease(px(event.x() - MARGIN), px(event.y() - MARGIN), event.button());
        return true;
    }

    @Override
    public void mouseMoved(double x, double y) {
        if (browser != null) browser.sendMouseMove(px(x - MARGIN), px(y - MARGIN));
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (browser == null) return false;
        browser.sendMouseWheel(px(x - MARGIN), px(y - MARGIN), scrollY, 0);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (super.keyPressed(event)) return true; // Esc closes the screen
        if (browser != null) browser.sendKeyPress(event.key(), event.scancode(), event.modifiers());
        return true;
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (browser != null) browser.sendKeyRelease(event.key(), event.scancode(), event.modifiers());
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (browser != null) browser.sendKeyTyped((char) event.codepoint(), event.modifiers());
        return true;
    }

    @Override
    public void removed() {
        if (browser != null) {
            browser.close();
            browser = null;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
