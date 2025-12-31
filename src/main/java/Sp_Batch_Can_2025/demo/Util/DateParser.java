package Sp_Batch_Can_2025.demo.Util;

import Sp_Batch_Can_2025.demo.Exception.ValidationException;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public final class DateParser {
    private DateParser() {}

    public static LocalDateTime parseIso(String value) {
        if (value == null) throw new ValidationException("entryTime missing");
        try {
            return LocalDateTime.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new ValidationException("Bad entryTime format: " + value);
        }
    }
}
