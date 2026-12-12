package br.com.kyb.kyb_engine.domain.validation;

public class CnpjValidator {

    private static final int[] WEIGHTS_FIRST = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] WEIGHTS_SECOND = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private CnpjValidator() {}

    public static String sanitize(String rawCnpj) {
        if (rawCnpj == null) return "";
        return rawCnpj.replaceAll("[^0-9]", "");
    }

    public static boolean isValid(String rawCnpj) {
        String cnpj = sanitize(rawCnpj);
        if (cnpj.length() != 14 || cnpj.chars().distinct().count() == 1) {
            return false;
        }

        int firstDigit = calculateDigit(cnpj.substring(0, 12), WEIGHTS_FIRST);
        int secondDigit = calculateDigit(cnpj.substring(0, 12) + firstDigit, WEIGHTS_SECOND);

        return firstDigit == Character.getNumericValue(cnpj.charAt(12))
                && secondDigit == Character.getNumericValue(cnpj.charAt(13));
    }

    private static int calculateDigit(String base, int[] weights) {
        int sum = 0;
        for (int i = 0; i < weights.length; i++) {
            sum += Character.getNumericValue(base.charAt(i)) * weights[i];
        }
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }

}
