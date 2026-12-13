package pl.put.poznan.sqc.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Collections;
import java.util.Map;

/**
 * Ujednolica odpowiedzi błędów wejściowych endpointów REST.
 */
@RestControllerAdvice
public class ScenarioRestExceptionHandler {

    /**
     * Zwraca czytelną odpowiedź JSON dla niepoprawnego lub niezgodnego z modelem żądania.
     *
     * @param exception błąd odczytu treści żądania
     * @return obiekt JSON z opisem błędu
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleUnreadableRequestBody(HttpMessageNotReadableException exception) {
        return Collections.singletonMap("error", "Niepoprawne lub nieczytelne dane JSON.");
    }
}