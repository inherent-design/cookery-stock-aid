package design.inherent.cookery_stock_aid.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import java.util.Map;

/** Preserve the existing developer scenario name for the updated direct-action/filter journey. */
final class NativeMenusJourney {
    static boolean tick(StationView view, Map<String,Object> report) throws Exception {
        return NativeToolbarJourney.tick(view, report);
    }
    private NativeMenusJourney() {}
}
