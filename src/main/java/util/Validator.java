package util;

import java.util.regex.Pattern;

public final class Validator {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^[0-9]{10}$");

    private Validator() { }

    public static boolean isEmail(String s) { return s != null && s.length() <= 100 && EMAIL.matcher(s).matches(); }
    public static boolean isPhone(String s) { return s != null && PHONE.matcher(s).matches(); }

    /** At least 6 characters, containing a letter and a digit. */
    public static boolean isValidPassword(String s) {
        if (s == null || s.length() < 6 || s.length() > 64) return false;
        boolean letter = false, digit = false;
        for (char c : s.toCharArray()) {
            if (Character.isLetter(c)) letter = true;
            if (Character.isDigit(c)) digit = true;
        }
        return letter && digit;
    }
}
