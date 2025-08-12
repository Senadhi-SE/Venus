package model;

public class Util {

    public static String generateCode() {
        int r = (int) (Math.random() * 100000);
        return String.format("%05d", r);
    }

    public static boolean isEmailValid(String email) {
        return email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

    public static boolean isPasswordValid(String pwd) {
        return pwd.matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,10}$");
    }

    public static boolean isCodeValid(String code) {
        return code.matches("^\\d{5,6}$");
    }

    public static boolean isInteger(String value) {
        return value.matches("^-?\\d+$");
    }

    public static boolean isDouble(String value) {
        return value.matches("^\\d+(\\.\\d{2})?$");
    }
}
