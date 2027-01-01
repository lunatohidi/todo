package todo.domain;

import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public record Password(String salt, String digest) {
    private static final SecureRandom RANDOM = new SecureRandom();

    public static Password hash(String raw) {
        if (raw == null || raw.codePointCount(0, raw.length()) < 8)
            throw new Rule("رمز عبور باید دست‌کم ۸ نویسه باشد");
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        String salt = Base64.getEncoder().encodeToString(bytes);
        return new Password(salt, Base64.getEncoder().encodeToString(derive(raw, salt)));
    }

    private static byte[] derive(String raw, String salt) {
        var spec = new PBEKeySpec(raw.toCharArray(), Base64.getDecoder().decode(salt), 600_000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException(ex);
        } finally {
            spec.clearPassword();
        }
    }

    public boolean matches(String raw) {
        return raw != null && MessageDigest.isEqual(Base64.getDecoder().decode(digest), derive(raw, salt));
    }

    @Override public String toString() { return "[protected]"; }
}
