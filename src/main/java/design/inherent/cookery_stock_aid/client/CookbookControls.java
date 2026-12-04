package design.inherent.cookery_stock_aid.client;

import com.pockyl.diegesis.api.client.ScreenOverlay;
import design.inherent.cookery_stock_aid.CookbookLogic;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** A public Diegesis beside-overlay of measured native buttons, with keyboard/narration access. */
final class CookbookControls implements ScreenOverlay {
    private final CookbookSource source;
    private final List<Button> buttons = new ArrayList<>();
    private int width = -1, bottom = 0, focus = -1;
    private String captions = "";
    private boolean closed;
    private net.minecraft.client.gui.screens.Screen settingsParent;
    CookbookControls(CookbookSource source) { this.source = source; }
    void open() { closed = false; }
    void resumeIfReturned() {
        var mc = Minecraft.getInstance();
        if (settingsParent != null && mc.screen == settingsParent && source.view.isFocused()) {
            settingsParent = null; open(); source.view.showOverlay(this);
        }
    }

    @Override public boolean beside() { return true; }
    @Override public boolean contains(double x, double y) { return !closed && x >= 4 && x < width - 4 && y >= 4 && y <= bottom; }
    @Override public void onClosed() { closed = true; }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float tick) {
        if (closed) return;
        update(); var mc = Minecraft.getInstance();
        graphics.fill(4, 4, width - 4, bottom, 0xEE202020);
        for (Button button : buttons) button.render(graphics, mouseX, mouseY, tick);
        String message = source.view.state().data().getString("message");
        if (!source.settingsReady()) message = "Settings unavailable or loading. Open Settings to inspect the saved preferences.";
        if (message.isEmpty()) message = "Tab: book controls. Search, page turns, inventory dragging, and Escape use the native book.";
        graphics.drawWordWrap(mc.font, Component.literal(message), 9, bottom - messageHeight(message) - 4, width - 18, 0xFFE8E8E8);
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (closed || !source.view.isFocused()) return true;
        update(); for (int i = 0; i < buttons.size(); i++) if (buttons.get(i).mouseClicked(x, y, button)) { setFocus(i); return true; } return true;
    }
    boolean key(int key, int modifiers) {
        if (closed || !source.view.isFocused()) return false;
        update();
        if (key == GLFW.GLFW_KEY_TAB) { setFocus(Math.floorMod(focus + ((modifiers & GLFW.GLFW_MOD_SHIFT) != 0 ? -1 : 1), buttons.size())); return true; }
        if (focus >= 0 && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_SPACE)) {
            Button button = buttons.get(focus); if (button.active) button.onPress(); return true;
        }
        return false;
    }
    private void setFocus(int index) {
        focus = index; for (int i = 0; i < buttons.size(); i++) buttons.get(i).setFocused(i == index);
        Minecraft.getInstance().getNarrator().sayNow(buttons.get(index).getMessage());
    }
    private void update() {
        int w = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        boolean all = !source.view.state().data().getString(CookbookLogic.SOURCE).equals("tray");
        List<String> labels = List.of(all ? "Tray + inventory" : "Tray only", source.limit == 0 ? "Ready now" : "Missing up to " + source.limit + (source.limit == 1 ? " type" : " types"),
                source.favoritesOnly ? "Show suggestions" : "Show favorites", source.isFavorite() ? "Remove favorite" : "Favorite", "Return all to inventory", "Details " + (source.detailPage + 1) + "/" + source.detailPages, "Read recipe", "Settings");
        String signature = String.join("|", labels);
        if (width != w || !captions.equals(signature)) {
            width = w; captions = signature; buttons.clear(); int x = 9, y = 9;
            List<Runnable> actions = List.of(
                    () -> source.action(all ? "source_tray" : "source_all", null),
                    () -> { source.limit = (source.limit + 1) % 4; source.refresh(); },
                    () -> { source.favoritesOnly = !source.favoritesOnly; source.refresh(); },
                    () -> source.action("favorite", source.displayed),
                    () -> source.action("return_all", null), source::nextDetails,
                    () -> Minecraft.getInstance().getNarrator().sayNow(source.spokenRecipe()),
                    () -> { var mc = Minecraft.getInstance(); settingsParent = mc.screen; mc.setScreen(CookbookPreferences.screen(settingsParent)); });
            for (int i = 0; i < labels.size(); i++) {
                String label = labels.get(i); int measured = Math.min(Math.max(60, Minecraft.getInstance().font.width(label) + 16), width - 18);
                if (x + measured > width - 9) { x = 9; y += 24; }
                final Runnable action = actions.get(i);
                Button b = Button.builder(Component.literal(label), ignored -> { if (!closed && source.view.isFocused()) action.run(); }).bounds(x, y, measured, 20).build();
                b.setTooltip(Tooltip.create(Component.literal(label))); buttons.add(b); x += measured + 5;
            }
            focus = Math.min(focus, buttons.size() - 1);
        }
        for (int i = 0; i < buttons.size(); i++) {
            Button button = buttons.get(i); button.setFocused(i == focus);
            button.active = i == 4 || i == 7 || source.settingsReady();
            if ((i == 3 || i == 6) && source.displayed.isEmpty()) button.active = false;
            if (i == 5 && source.detailPages <= 1) button.active = false;
        }
        String message = source.view.state().data().getString("message");
        if (!source.settingsReady()) message = "Settings unavailable or loading. Open Settings to inspect the saved preferences.";
        if (message.isEmpty()) message = "Tab: book controls. Search, page turns, inventory dragging, and Escape use the native book.";
        bottom = buttons.getLast().getY() + 20 + messageHeight(message) + 9;
    }
    private int messageHeight(String message) { return Minecraft.getInstance().font.split(Component.literal(message), Math.max(1, width - 18)).size() * Minecraft.getInstance().font.lineHeight; }
}
