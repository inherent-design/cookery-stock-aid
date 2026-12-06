package design.inherent.cookery_stock_aid.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import java.lang.reflect.Field;
import java.util.Map;
import net.minecraft.client.Minecraft;

/** Runs the original loaded recipe drawer and checks presentation does not edit the book. */
final class NativeBookLayoutJourney {
    static boolean tick(StationView view, Map<String,Object> report) throws Exception {
        var registries = Minecraft.getInstance().level.registryAccess();
        var original = view.state().save(registries);
        Field overlay = FocusScreen.class.getDeclaredField("overlay"); overlay.setAccessible(true);
        Object book = overlay.get(null);
        Field source = book.getClass().getDeclaredField("source"); source.setAccessible(true);
        NativeDetailChecks.check(view, source.get(book), report);
        if (!original.equals(view.state().save(registries))) throw new IllegalStateException("Presentation changed server book state");
        report.put("layoutPassed", true);
        return true;
    }
    private NativeBookLayoutJourney() {}
}
