import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/** encrypts every msg w/ AES so nobody can snoop. client & srv share the same key */
public class Encryptor {
    private static final SecretKeySpec KEY = new SecretKeySpec("e-chat-key-12345".getBytes(), "AES");   // 16 bytes -> AES-128

    public static String encrypt(String text) throws Exception {
        byte[] iv = new byte[12];
        new SecureRandom().nextBytes(iv);   // fresh random IV each time so same msg never encrypts the same
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, KEY, new GCMParameterSpec(128, iv));
        byte[] encrypted = cipher.doFinal(text.getBytes("UTF-8"));

        byte[] all = new byte[iv.length + encrypted.length];   // stick the IV at the front, encrypted bytes right after
        System.arraycopy(iv, 0, all, 0, iv.length);
        System.arraycopy(encrypted, 0, all, iv.length, encrypted.length);
        return Base64.getEncoder().encodeToString(all);
    }

    public static String decrypt(String data) throws Exception {
        byte[] all = Base64.getDecoder().decode(data);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, KEY, new GCMParameterSpec(128, all, 0, 12));
        return new String(cipher.doFinal(all, 12, all.length - 12), "UTF-8");
    }
}
