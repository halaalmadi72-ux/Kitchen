package kitchenpanicmainpage;
import java.net.URL;
import java.nio.file.*;
import java.io.InputStream;
public final class Assets {
    private Assets() {}
    public static URL url(String path) {
        String name = path.startsWith("/") ? path.substring(1) : path;
        URL u = Assets.class.getResource("/" + name);
        if (u == null) u = Assets.class.getResource("/kitchenpanicmainpage/" + name);
        if (u != null) return u;
        for (String base : new String[]{"", "src", "src/kitchenpanicmainpage", "src/kitchenpanic"}) {
            try { Path f = Paths.get(base).resolve(name); if (Files.isRegularFile(f)) return f.toUri().toURL(); } catch (Exception ignored) {}
        }
        return null;
    }
    public static InputStream stream(String path) {
        try { URL u = url(path); return u == null ? null : u.openStream(); } catch (Exception e) { return null; }
    }
}
