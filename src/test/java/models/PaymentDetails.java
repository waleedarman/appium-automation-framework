package models;

/** Immutable test payment details entered during checkout. */
public final class PaymentDetails {

    private final String cardholderName;
    private final String cardNumber;
    private final String expirationDate;
    private final String securityCode;

    public PaymentDetails(String cardholderName, String cardNumber, String expirationDate, String securityCode) {
        this.cardholderName = requireValue(cardholderName, "cardholderName");
        this.cardNumber = requireValue(cardNumber, "cardNumber");
        this.expirationDate = requireValue(expirationDate, "expirationDate");
        this.securityCode = requireValue(securityCode, "securityCode");
    }

    public String getCardholderName() {
        return cardholderName;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    public String getSecurityCode() {
        return securityCode;
    }

    private static String requireValue(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Payment detail '" + fieldName + "' must not be blank.");
        }
        return value;
    }
}
