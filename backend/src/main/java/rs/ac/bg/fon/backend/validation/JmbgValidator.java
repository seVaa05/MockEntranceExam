package rs.ac.bg.fon.backend.validation;

import java.time.DateTimeException;
import java.time.LocalDate;

public final class JmbgValidator {
    private static final int JMBG_LENGTH = 13;

    private JmbgValidator() {
    }

    public static boolean isValid(String jmbg) {
        if (jmbg == null || !jmbg.matches("\\d{" + JMBG_LENGTH + "}")) {
            return false;
        }

        int day = Integer.parseInt(jmbg.substring(0, 2));
        int month = Integer.parseInt(jmbg.substring(2, 4));
        int yearPart = Integer.parseInt(jmbg.substring(4, 7));
        int year = yearPart >= 900 ? 1000 + yearPart : 2000 + yearPart;

        try {
            LocalDate birthDate = LocalDate.of(year, month, day);
            return !birthDate.isAfter(LocalDate.now());
        } catch (DateTimeException exception) {
            return false;
        }
    }
}
