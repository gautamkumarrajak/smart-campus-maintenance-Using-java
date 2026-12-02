package campus.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Passwords {

    // Generate a derived password hash using PBKDF2
    private static byte[] derive(
            String password,
            byte[] salt
    ) throws GeneralSecurityException {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                600000,
                256
        );

        try {

            return SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();

        } finally {

            spec.clearPassword();
        }
    }

    // Generate a salted password hash
    public static String hash(
            String password
    ) throws GeneralSecurityException {

        byte[] salt = new byte[16];

        new SecureRandom().nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt)
                + ":"
                + Base64.getEncoder().encodeToString(
                        derive(password, salt)
                );
    }

    // Verify the entered password against the stored hash
    public static boolean verify(
            String password,
            String hash
    ) throws GeneralSecurityException {

        String[] p = hash.split(":");

        return MessageDigest.isEqual(
                Base64.getDecoder().decode(p[1]),
                derive(
                        password,
                        Base64.getDecoder().decode(p[0])
                )
        );
    }
}