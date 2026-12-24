package com.fooddonation.document;

import com.fooddonation.model.user.User;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public abstract class DocumentGenerator {
    protected static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    protected static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public final String generate() {
        String title = title();
        List<String> parts = new ArrayList<>();
        parts.add(header());
        parts.add(title + "\n" + "=".repeat(title.length()));
        parts.add(body());
        if (shouldAddFooter()) {
            parts.add(footer());
        }
        return String.join("\n\n", parts);
    }

    protected boolean shouldAddFooter() {
        return true;
    }

    protected abstract String title();

    protected abstract String body();

    protected String header() {
        return "Kheir - Food Donation Management";
    }

    protected abstract String footer();

    protected static String person(User user) {
        return user.getEmail() == null ? user.getName() : user.getName() + " (" + user.getEmail() + ")";
    }

    protected static String number(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    protected static String label(Enum<?> value) {
        String name = value.name().replace('_', ' ').toLowerCase();
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}
