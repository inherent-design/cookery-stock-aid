package design.inherent.cookery_stock_aid;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;

/** Entry point for the Stock-Aid baseline. Gameplay registration follows the book design. */
@Mod(StockAid.MOD_ID)
public final class StockAid {
    public static final String MOD_ID = "cookery_stock_aid";

    public StockAid() {
        LogUtils.getLogger().info("Cookery: Stock-Aid baseline loaded; recipe book is not implemented yet.");
    }
}
