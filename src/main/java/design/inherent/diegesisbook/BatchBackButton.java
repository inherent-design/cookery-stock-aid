package design.inherent.diegesisbook;

/** One geometry for the back arrow and its hit area, below the native variants grid. */
public record BatchBackButton(float x, float y, float width, float height) {
    public static BatchBackButton below(int visible, boolean paged) {
        int rows = (Math.clamp(visible, 1, 12) + 2) / 3;
        float top = 5 + rows * 18 - 1, bottom = paged ? 83 : 92;
        float height = Math.min(14, bottom - top);
        return new BatchBackButton(26, (top + bottom - height) / 2, 20, height);
    }
    public boolean contains(float px, float py) { return px >= x && px < x + width && py >= y && py < y + height; }
    public float centerY() { return y + height / 2; }
}
