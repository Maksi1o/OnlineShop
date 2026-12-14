package com.maksio.validator;

import com.maksio.exception.ValidationException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Objects;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Validation {
    private static final int MONEY_SCALE = 2;

    public static String requireNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName, "cannot be blank");
        }
        return value;
    }

    public static BigDecimal requireNonNegative(BigDecimal value, String fieldName) {
        if (value == null || value.signum() < 0) {
            throw new ValidationException(fieldName, "cannot be null or negative");
        }
        return value;
    }

    public static BigDecimal requireMoney(BigDecimal value, String fieldName) {
        requireNonNegative(value, fieldName);
        if (value.stripTrailingZeros().scale() > MONEY_SCALE) {
            throw new ValidationException(fieldName, "cannot have more than " + MONEY_SCALE + " decimal places");
        }
        return value.setScale(MONEY_SCALE);
    }

    public static int requireNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new ValidationException(fieldName, "cannot be negative");
        }
        return value;
    }

    public static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new ValidationException(fieldName, "must be positive");
        }
        return value;
    }

    public static int requireIndex(int index, int size, String fieldName) {
        if (index < 0 || index >= size) {
            throw new ValidationException(fieldName, "is out of range");
        }
        return index;
    }

    public static <T> T requireNonNullValue(T value, String fieldName) {
        if (value == null) {
            throw new ValidationException(fieldName, "cannot be null");
        }
        return value;
    }

    public static <C extends Collection<?>> C requireNoNullElements(C value, String fieldName) {
        requireNonNullValue(value, fieldName);
        if (value.stream().anyMatch(Objects::isNull)) {
            throw new ValidationException(fieldName, "cannot contain null");
        }
        return value;
    }

    public static <C extends Collection<?>> C requireNotEmpty(C value, String fieldName) {
        requireNoNullElements(value, fieldName);
        if (value.isEmpty()) {
            throw new ValidationException(fieldName, "cannot be empty");
        }
        return value;
    }
}
