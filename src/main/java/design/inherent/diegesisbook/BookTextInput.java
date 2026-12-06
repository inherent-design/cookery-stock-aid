package design.inherent.diegesisbook;

import java.util.function.Consumer;

/** Borrowed UI-local text engine. The bridge paints cached facts; it owns no document or matcher. */
public interface BookTextInput {
    record Display(String text, float caret, float selectionFrom, float selectionTo, boolean focused) {}
    void open(String current, int maximumCharacters, Consumer<String> changed);
    boolean expanded();
    boolean focused();
    String value();
    void blur();
    void clear();
    void close();
    boolean key(int key, int scan, int modifiers);
    boolean character(char character, int modifiers);
    void click(float x, boolean extendSelection);
    /** Native-frame boundary, never called from painting. Width and offsets are in page units. */
    void update(float width, float scale);
    Display display();
}
