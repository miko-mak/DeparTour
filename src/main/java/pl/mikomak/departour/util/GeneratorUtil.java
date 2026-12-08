package pl.mikomak.departour.util;

import java.security.SecureRandom;

public final class GeneratorUtil {

    private static final String LETTERS_AND_NUMBERS =
            "AaBbCcDdEeFfGgHhIiJjKkLlMmNnOoPpQqRrSsTtUuVvWwXxYyZz" + "123456789";
    private static final int CODE_LENGTH = 10;
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generateRandomCode() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(LETTERS_AND_NUMBERS.charAt(RANDOM.nextInt(LETTERS_AND_NUMBERS.length())));
        }
        return code.toString();
    }

    private GeneratorUtil() { }

}
