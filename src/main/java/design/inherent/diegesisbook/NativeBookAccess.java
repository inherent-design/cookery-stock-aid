package design.inherent.diegesisbook;

import java.lang.reflect.*;
import java.util.HashMap;
import java.util.Map;

/** The sole version-bound private adapter. No recipe, storage, or network authority. */
public final class NativeBookAccess {
    private static final Map<String, Field> FIELDS = new HashMap<>();
    private static final Map<String, Method> METHODS = new HashMap<>();
    public static Object get(Object owner, String name) {
        try { String key = owner.getClass().getName() + ":" + name; Field f = FIELDS.get(key); if (f == null) { f = owner.getClass().getDeclaredField(name); f.setAccessible(true); FIELDS.put(key, f); } return f.get(owner); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException("Reviewed book field changed: " + name, e); }
    }
    public static void set(Object owner, String name, Object value) {
        get(owner, name); try { FIELDS.get(owner.getClass().getName() + ":" + name).set(owner, value); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException("Reviewed book field changed: " + name, e); }
    }
    public static Object call(Object owner, String name, Object... args) {
        try {
            String key = owner.getClass().getName() + ":" + name + java.util.Arrays.toString(java.util.Arrays.stream(args).map(a -> a == null ? Void.class : a.getClass()).toArray());
            Method m = METHODS.get(key);
            if (m == null) {
                outer: for (Method candidate : owner.getClass().getDeclaredMethods()) {
                    if (!candidate.getName().equals(name) || candidate.getParameterCount() != args.length) continue;
                    Class<?>[] types = candidate.getParameterTypes();
                    for (int i = 0; i < types.length; i++) if (args[i] != null && !boxed(types[i]).isInstance(args[i])) continue outer;
                    candidate.setAccessible(true); m = candidate; break;
                }
                if (m == null) throw new NoSuchMethodException(name); METHODS.put(key, m);
            }
            return m.invoke(owner, args);
        } catch (InvocationTargetException e) { throw new IllegalStateException("Book operation failed: " + name, e.getCause()); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException("Reviewed book method changed: " + name, e); }
    }
    public static Object sheet(Object book, com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers) {
        try {
            Class<?> type = Class.forName("com.pockyl.diegesis.api.client.book.Book$Sheet");
            Constructor<?> ctor = type.getDeclaredConstructors()[0]; ctor.setAccessible(true); return ctor.newInstance(book, pose, buffers);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Reviewed book sheet changed", e); }
    }
    private static Class<?> boxed(Class<?> c) { if (c == float.class) return Float.class; if (c == int.class) return Integer.class; if (c == boolean.class) return Boolean.class; if (c == double.class) return Double.class; return c; }
    private NativeBookAccess() {}
}
