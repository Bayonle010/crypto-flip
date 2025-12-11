package com.crypto_flip.core.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.codec.Hex;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.spec.KeySpec;
import java.util.Base64;
import org.apache.commons.codec.binary.Hex;

@Component
public class EncryptionProcessor {

    private final String password; // secret
    private final String salt;     // hex
    private final String iv;       // hex

    private static final String KEY_FACTORY_ALGO   = "PBKDF2WithHmacSHA1";
    private static final String CIPHER_TRANSFORM   = "AES/CBC/PKCS5Padding";
    private static final String KEY_ALGO           = "AES";
    private static final int    ITERATION_COUNT    = 1000;
    private static final int    KEY_LENGTH_BITS    = 128;

    public EncryptionProcessor(
            @Value("${payment.cash_connect.encryption.password}") String password,
            @Value("${payment.cash_connect.encryption.salt}") String salt,
            @Value("${payment.cash_connect.encryption.iv}") String iv
    ) {
        this.password = password;
        this.salt = salt;
        this.iv = iv;
    }

    public String encrypt(String value){
        try {
            IvParameterSpec ivSpec = new IvParameterSpec(Hex.decodeHex(iv.toCharArray()));
            SecretKeyFactory factory = SecretKeyFactory.getInstance(KEY_FACTORY_ALGO);
            KeySpec spec = new PBEKeySpec(password.toCharArray(),
                    Hex.decodeHex(salt.toCharArray()), ITERATION_COUNT, KEY_LENGTH_BITS);
            SecretKey tmp = factory.generateSecret(spec);
            SecretKeySpec secretKey = new SecretKeySpec(tmp.getEncoded(), KEY_ALGO);
            Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
            return Base64.getEncoder().encodeToString(cipher.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            System.out.println("Error while encrypting: " + e);
            throw new IllegalArgumentException("encryption failed", e);
        }
    }

    public String decrypt(String value){
        try {
            IvParameterSpec ivSpec = new IvParameterSpec(Hex.decodeHex(iv.toCharArray()));
            SecretKeyFactory factory = SecretKeyFactory.getInstance(KEY_FACTORY_ALGO);
            KeySpec spec = new PBEKeySpec(password.toCharArray(),
                    Hex.decodeHex(salt.toCharArray()), ITERATION_COUNT, KEY_LENGTH_BITS);
            SecretKey tmp = factory.generateSecret(spec);
            SecretKeySpec secretKey = new SecretKeySpec(tmp.getEncoded(), KEY_ALGO);
            Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
            return new String(cipher.doFinal(Base64.getDecoder().decode(value)), StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.out.println("Error while decrypting: " + e);
            throw new IllegalArgumentException("decryption failed", e);
        }
    }
}
