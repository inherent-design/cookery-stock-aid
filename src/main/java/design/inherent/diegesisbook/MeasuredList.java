package design.inherent.diegesisbook;

import java.util.ArrayList;
import java.util.List;

/** One measured geometry shared by rendering, pointer selection, and native page restoration. */
public record MeasuredList(List<List<Row>> pages, int size) {
    public record Row(int index, float y, float height) {}
    public static MeasuredList of(List<Float> heights) {
        List<List<Row>> pages = new ArrayList<>(); List<Row> rows = new ArrayList<>(); float y = 5;
        for (int i = 0; i < heights.size(); i++) {
            float height = Math.clamp(heights.get(i), 9, 72);
            if (!rows.isEmpty() && y + height > 77) { pages.add(List.copyOf(rows)); rows.clear(); y = 5; }
            rows.add(new Row(i, y, height)); y += height;
        }
        if (!rows.isEmpty() || pages.isEmpty()) pages.add(List.copyOf(rows));
        return new MeasuredList(List.copyOf(pages), heights.size());
    }
    public List<Row> page(int page) { return pages.get(Math.clamp(page, 0, pages.size() - 1)); }
    public int pageOf(int index) { for (int p = 0; p < pages.size(); p++) for (Row r : pages.get(p)) if (r.index == index) return p; return 0; }
    public int at(int page, float x, float y) { if (x < 3 || x >= 66) return -1; for (Row r : page(page)) if (y >= r.y && y < r.y + r.height) return r.index; return -1; }
}
