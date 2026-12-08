package com.example.autocuidado.validation;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Pattern;

/**
 * Valida datas no formato ISO local yyyy-MM-dd.
 */
public final class ValidadorData {
    private static final Pattern DATE_PATTERN = Pattern.compile(
            "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$"
    );

    private ValidadorData() {
        // Classe utilitária; não deve ser instanciada.
    }

    /**
     * Verifica se o texto tem o formato yyyy-MM-dd e representa uma data existente.
     *
     * @param data data a validar
     * @return true se a data for válida; false se for nula, malformada ou inexistente
     */
    public static boolean isDataValida(String data) {
        if (data == null || !DATE_PATTERN.matcher(data).matches()) {
            return false;
        }

        SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
        parser.setLenient(false);
        parser.setTimeZone(TimeZone.getTimeZone("UTC"));

        ParsePosition position = new ParsePosition(0);
        Date parsedDate = parser.parse(data, position);
        return parsedDate != null && position.getIndex() == data.length();
    }
}
