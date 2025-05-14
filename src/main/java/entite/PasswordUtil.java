package entite;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordUtil {
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    // Hacher un mot de passe avec $2y
    public static String hashPassword(String password) {
        if (password == null) {
            return null; // Allow null passwords for OAuth users
        }
        return encoder.encode(password);
    }

    // Vérifier un mot de passe
    public static boolean checkPassword(String password, String hashed) {
        return encoder.matches(password, hashed);
    }
}