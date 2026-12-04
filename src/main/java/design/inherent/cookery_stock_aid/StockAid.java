package design.inherent.cookery_stock_aid;

import com.mojang.logging.LogUtils;
import java.util.HashMap;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLLoader;

/** Entry point for the Stock-Aid baseline. Gameplay registration follows the book design. */
@Mod(StockAid.MOD_ID)
public final class StockAid {
    public static final String MOD_ID = "cookery_stock_aid";

    public StockAid(net.neoforged.bus.api.IEventBus modBus, net.neoforged.fml.ModContainer container) {
        var installed = new HashMap<String, String>();
        ModList.get().getMods().forEach(mod -> installed.put(mod.getModId(), mod.getVersion().toString()));
        installed.put("fml", FMLLoader.versionInfo().fmlVersion());
        var decisions = RuntimeAdmission.inspect(RuntimeAdmission.contracts(), installed);
        if (decisions.stream().anyMatch(d -> !d.admitted())) {
            throw new IllegalStateException(RuntimeAdmission.refusal(decisions, FMLLoader.getDist().name()));
        }
        decisions.forEach(d -> LogUtils.getLogger().info("Stock-Aid dependency {} {}: {}. {}",
                d.contract().provider(), d.installed(), d.state(), d.reason()));
        Cookbook.register(modBus);
        if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
            design.inherent.cookery_stock_aid.client.CookbookClient.register(modBus, container);
        }
        LogUtils.getLogger().info("Cookery: Stock-Aid loaded; cookbook registration admitted.");
    }
}
