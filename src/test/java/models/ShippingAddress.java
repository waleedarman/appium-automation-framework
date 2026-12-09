package models;

/** Immutable shipping address entered during checkout. */
public final class ShippingAddress {

    private final String fullName;
    private final String addressLine1;
    private final String addressLine2;
    private final String city;
    private final String state;
    private final String postalCode;
    private final String country;

    private ShippingAddress(Builder builder) {
        this.fullName = requireValue(builder.fullName, "fullName");
        this.addressLine1 = requireValue(builder.addressLine1, "addressLine1");
        this.addressLine2 = requireValue(builder.addressLine2, "addressLine2");
        this.city = requireValue(builder.city, "city");
        this.state = requireValue(builder.state, "state");
        this.postalCode = requireValue(builder.postalCode, "postalCode");
        this.country = requireValue(builder.country, "country");
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getFullName() {
        return fullName;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getCountry() {
        return country;
    }

    private static String requireValue(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Shipping address field '" + fieldName + "' must not be blank.");
        }
        return value;
    }

    public static final class Builder {

        private String fullName;
        private String addressLine1;
        private String addressLine2;
        private String city;
        private String state;
        private String postalCode;
        private String country;

        private Builder() {
        }

        public Builder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public Builder addressLine1(String addressLine1) {
            this.addressLine1 = addressLine1;
            return this;
        }

        public Builder addressLine2(String addressLine2) {
            this.addressLine2 = addressLine2;
            return this;
        }

        public Builder city(String city) {
            this.city = city;
            return this;
        }

        public Builder state(String state) {
            this.state = state;
            return this;
        }

        public Builder postalCode(String postalCode) {
            this.postalCode = postalCode;
            return this;
        }

        public Builder country(String country) {
            this.country = country;
            return this;
        }

        public ShippingAddress build() {
            return new ShippingAddress(this);
        }
    }
}
