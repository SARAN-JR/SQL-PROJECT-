package supermarket;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public final class Field {
    public enum Type {
        INT, DECIMAL, DATE, EMAIL, PHONE, PIN, TEXT
    }

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10}$");
    private static final Pattern PIN_PATTERN = Pattern.compile("^\\d{6}$");

    private final String label;
    private final String column;
    private final Type type;
    private final boolean required;
    private final boolean key;

    public Field(String label, String column, Type type, boolean required, boolean key) {
        this.label = label;
        this.column = column;
        this.type = type;
        this.required = required;
        this.key = key;
    }

    public String getLabel() {
        return label;
    }

    public String getColumn() {
        return column;
    }

    public Type getType() {
        return type;
    }

    public boolean isRequired() {
        return required;
    }

    public boolean isKey() {
        return key;
    }

    public String validate(String value) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            return required ? label + " is required." : null;
        }

        try {
            switch (type) {
                case INT:
                    Integer.parseInt(text);
                    break;
                case DECIMAL:
                    new BigDecimal(text);
                    break;
                case DATE:
                    LocalDate.parse(text);
                    break;
                case EMAIL:
                    if (!EMAIL_PATTERN.matcher(text).matches()) {
                        return label + " must be a valid email address.";
                    }
                    break;
                case PHONE:
                    if (!PHONE_PATTERN.matcher(text).matches()) {
                        return label + " must contain exactly 10 digits.";
                    }
                    break;
                case PIN:
                    if (!PIN_PATTERN.matcher(text).matches()) {
                        return label + " must contain exactly 6 digits.";
                    }
                    break;
                case TEXT:
                    break;
                default:
                    throw new IllegalStateException("Unsupported field type: " + type);
            }
        } catch (NumberFormatException ex) {
            return label + (type == Type.INT ? " must be a whole number." : " must be a decimal number.");
        } catch (DateTimeParseException ex) {
            return label + " must use the yyyy-MM-dd format.";
        }
        return null;
    }

    public Object toDatabaseValue(String value) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            return null;
        }
        switch (type) {
            case INT:
                return Integer.valueOf(text);
            case DECIMAL:
                return new BigDecimal(text);
            case DATE:
                return Date.valueOf(text);
            default:
                return text;
        }
    }
}
