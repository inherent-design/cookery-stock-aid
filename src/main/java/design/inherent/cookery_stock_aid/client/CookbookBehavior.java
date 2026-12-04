package design.inherent.cookery_stock_aid.client;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.Book;
import com.pockyl.diegesis.api.event.SceneEvent;
import net.minecraft.world.item.ItemStack;

/** Delegate the actual book to Diegesis, adding only Stock-Aid's controls and cached recipe publication. */
final class CookbookBehavior implements StationBehavior {
    private final CookbookSource source;
    private final StationBehavior book;
    private final CookbookControls controls;
    private int ticks;
    CookbookBehavior(StationView view) {
        source = new CookbookSource(view); book = new Book(source).behavior(); controls = new CookbookControls(source);
    }
    @Override public void onSceneReady(StationView view) { book.onSceneReady(view); }
    @Override public void onOpen(StationView view) {
        source.begin(); book.onOpen(view); controls.open(); view.showOverlay(controls);
    }
    @Override public void onClose(StationView view) { book.onClose(view); controls.onClosed(); }
    @Override public void tick(StationView view) { if (++ticks % 5 == 0) source.refresh(); }
    @Override public void onStateChanged(StationView view, com.pockyl.diegesis.api.state.StationState.Changes changes) { source.refresh(); book.onStateChanged(view, changes); }
    @Override public void frame(StationView view, float delta) { book.frame(view, delta); controls.resumeIfReturned(); }
    @Override public void onEvent(StationView view, SceneEvent event) { book.onEvent(view, event); }
    @Override public boolean onItemClick(StationView view, String node, ItemStack stack, int button, boolean shift) { return book.onItemClick(view, node, stack, button, shift); }
    @Override public boolean onScroll(StationView view, String node, double amount) { return book.onScroll(view, node, amount); }
    @Override public boolean onKey(StationView view, int key, int scan, int modifiers) { return (!Book.typing() && controls.key(key, modifiers)) || book.onKey(view, key, scan, modifiers); }
    @Override public boolean onChar(StationView view, char c, int modifiers) { return book.onChar(view, c, modifiers); }
}
