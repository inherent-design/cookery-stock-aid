package design.inherent.diegesisbook;

/** Implemented only when the reviewed native implementation can be adapted safely. */
public interface ExtendedBook {
    void stockAid$attach(BookBinding binding);
    void stockAid$openSearch();
    boolean stockAid$key(int key, int scan, int modifiers);
    boolean stockAid$character(char character, int modifiers);
}
