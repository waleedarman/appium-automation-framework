package utils;

import java.math.BigDecimal;

/** Converts displayed monetary values, including Arabic digits, to BigDecimal. */
public final class MoneyParser {

    private MoneyParser() {
    }

    public static BigDecimal parseAmount(String displayedAmount) {
        if (displayedAmount == null || displayedAmount.isBlank()) {
            throw new IllegalArgumentException("Displayed monetary value must not be null or blank.");
        }

        int decimalSeparatorPosition = findDecimalSeparatorPosition(displayedAmount);
        StringBuilder normalizedAmount = new StringBuilder();
        for (int index = 0; index < displayedAmount.length(); index++) {
            char character = displayedAmount.charAt(index);
            int digit = Character.digit(character, 10);
            if (digit >= 0) {
                normalizedAmount.append(digit);
            } else if (index == decimalSeparatorPosition) {
                normalizedAmount.append('.');
            }
        }

        try {
            return new BigDecimal(normalizedAmount.toString());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Displayed monetary value does not contain a valid decimal amount: '" + displayedAmount + "'.",
                    exception);
        }
    }

    private static int findDecimalSeparatorPosition(String displayedAmount) {
        int lastSeparatorPosition = -1;
        for (int index = 0; index < displayedAmount.length(); index++) {
            char character = displayedAmount.charAt(index);
            if (character == '.' || character == ',' || character == '\u066B') {
                lastSeparatorPosition = index;
            }
        }
        return lastSeparatorPosition;
    }
}
