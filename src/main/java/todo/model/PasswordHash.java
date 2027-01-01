package todo.model;

import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHash {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final String salt;
    private final String digest;

    private PasswordHash(byte[] salt, byte[] digest) {
        this.salt = Base64.getEncoder().encodeToString(salt);
        this.digest = Base64.getEncoder().encodeToString(digest);
    }

    public static PasswordHash create(String raw) {
        if (Rule.trim(raw).isEmpty() || raw.codePointCount(0, raw.length()) < 8)
            throw new Rule("رمز عبور الزامی است و باید دست‌کم ۸ نویسه باشد.");
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return new PasswordHash(salt, derive(raw, salt));
    }

    public boolean matches(String raw) {
        return raw != null && MessageDigest.isEqual(Base64.getDecoder().decode(digest),
                derive(raw, Base64.getDecoder().decode(salt)));
    }

    private static byte[] derive(String raw, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(raw.toCharArray(), salt, 600_000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Password hashing unavailable", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
