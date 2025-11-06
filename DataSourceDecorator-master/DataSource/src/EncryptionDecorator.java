import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

public class EncryptionDecorator extends DataSourceDecorator {
    private static final int SALT_LEN = 16;
    private static final int IV_LEN = 12;
    private static final int GCM_TAG_BITS = 128;
    private static final int PBKDF2_ITERATIONS = 120_000;
    private static final int KEY_BITS = 256;

    private final String password;
    private final SecureRandom rng = new SecureRandom();

    public EncryptionDecorator(DataSource wrappee, String password) {
        super(wrappee);
        this.password = password;
    }

    @Override
    public void writeData(String data) throws IOException {
        try {
            byte[] salt = new byte[SALT_LEN]; rng.nextBytes(salt);
            byte[] keyBytes = deriveKey(password, salt);
            SecretKeySpec key = new SecretKeySpec(keyBytes, "AES");

            byte[] iv = new byte[IV_LEN]; rng.nextBytes(iv);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] ct = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));

            byte[] out = new byte[salt.length + iv.length + ct.length];
            System.arraycopy(salt, 0, out, 0, salt.length);
            System.arraycopy(iv, 0, out, salt.length, iv.length);
            System.arraycopy(ct, 0, out, salt.length + iv.length, ct.length);

            String b64 = Base64.getEncoder().encodeToString(out);
            super.writeData(b64);
        } catch (Exception e) { throw new IOException("Encryption failed", e); }
    }

    @Override
    public String readData() throws IOException {
        String b64 = super.readData();
        if (b64 == null || b64.isEmpty()) return "";
        try {
            byte[] all = Base64.getDecoder().decode(b64);
            if (all.length < SALT_LEN + IV_LEN + 1) throw new IOException("Ciphertext too short");

            byte[] salt = new byte[SALT_LEN];
            byte[] iv = new byte[IV_LEN];
            byte[] ct = new byte[all.length - SALT_LEN - IV_LEN];

            System.arraycopy(all, 0, salt, 0, SALT_LEN);
            System.arraycopy(all, SALT_LEN, iv, 0, IV_LEN);
            System.arraycopy(all, SALT_LEN + IV_LEN, ct, 0, ct.length);

            byte[] keyBytes = deriveKey(password, salt);
            SecretKeySpec key = new SecretKeySpec(keyBytes, "AES");

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] pt = cipher.doFinal(ct);

            return new String(pt, StandardCharsets.UTF_8);
        } catch (Exception e) { throw new IOException("Decryption failed", e); }
    }

    private static byte[] deriveKey(String password, byte[] salt) throws Exception {
        SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_BITS);
        return skf.generateSecret(spec).getEncoded();
    }
}
