package kitchenpanicmainpage;

import java.nio.file.*;
import java.io.*;
import java.util.*;
import java.security.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
public class PlayerManager {
    private static final Path FILE = Paths.get("game-data", "accounts.properties");
    private static Player current;
    public static Player getCurrentPlayer() { return current; }
    public static void logout() { current = null; }
    private static Properties load() throws IOException {
        Properties p = new Properties();
        if (Files.exists(FILE)) try (InputStream in = Files.newInputStream(FILE)) { p.load(in); }
        return p;
    }
    private static void save(Properties p) throws IOException {
        Files.createDirectories(FILE.getParent());
        try (OutputStream out = Files.newOutputStream(FILE)) { p.store(out, "Kitchen Panic accounts"); }
    }
    private static String hash(String password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 120000, 256);
        try { return Base64.getEncoder().encodeToString(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded()); }
        finally { spec.clearPassword(); }
    }
    public static void register(String username, String name, String password) throws Exception {
        username = username.trim().toLowerCase(Locale.ROOT); name = name.trim();
        if (!username.matches("[a-z0-9_]{3,24}")) throw new IllegalArgumentException("Use 3–24 letters, digits or underscores.");
        if (name.isEmpty() || name.length() > 50 || password.length() < 8) throw new IllegalArgumentException("Enter a name (max 50 characters) and password of at least 8 characters.");
        Properties p = load();
        if (p.containsKey(username + ".hash")) throw new IllegalArgumentException("Username already exists.");
        byte[] salt = new byte[16]; new SecureRandom().nextBytes(salt);
        p.setProperty(username + ".salt", Base64.getEncoder().encodeToString(salt));
        p.setProperty(username + ".hash", hash(password, salt));
        p.setProperty(username + ".name", name); save(p);
    }
    public static boolean login(String username, String password) throws Exception {
        username = username.trim().toLowerCase(Locale.ROOT);
        Properties p = load(); String expected = p.getProperty(username + ".hash");
        if (expected == null) return false;
        String actual = hash(password, Base64.getDecoder().decode(p.getProperty(username + ".salt")));
        if (!MessageDigest.isEqual(expected.getBytes(java.nio.charset.StandardCharsets.UTF_8), actual.getBytes(java.nio.charset.StandardCharsets.UTF_8))) return false;
        current = new Player(username, p.getProperty(username + ".name")); return true;
    }
    public static void updateProfile(String name) throws IOException {
        if (current == null) throw new IllegalStateException("Sign in first.");
        name = name.trim(); if (name.isEmpty() || name.length() > 50) throw new IllegalArgumentException("Enter a name of 1–50 characters.");
        Properties p = load(); p.setProperty(current.getUsername() + ".name", name); save(p); current.setDisplayName(name);
    }
}
