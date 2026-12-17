package es.etg.daw.dawes.store.common.infraestructure.web.error;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import es.etg.daw.dawes.store.common.domain.error.EntityNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    // Error de validación de @Valid → 400 Bad Request
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationExceptions(MethodArgumentNotValidException ex) {

        Map<String, List<String>> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.computeIfAbsent(error.getField(), k -> new ArrayList<>())
                      .add(error.getDefaultMessage())
        );

        ProblemDetail pd = buildProblem(ApiError.VALIDATION);
        pd.setProperty("errors", errors);
        return pd;
    }

    // Entidad no encontrada (PokemonNotFoundException y las de otros slices) → 404
    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail handleNotFound(EntityNotFoundException ex) {
        return buildProblem(ApiError.NOT_FOUND, ex.getMessage());
    }

    // JSON mal formado o parámetro con tipo incorrecto (p. ej. id no numérico) → 400
    @ExceptionHandler({ HttpMessageNotReadableException.class,
                        MethodArgumentTypeMismatchException.class })
    public ProblemDetail handleBadRequest(Exception ex) {
        return buildProblem(ApiError.BAD_REQUEST);
    }

    // NullPointerException → 500
    @ExceptionHandler(NullPointerException.class)
    public ProblemDetail handleNullPointer(NullPointerException ex) {
        return buildProblem(ApiError.INTERNAL);
    }

    // Cualquier otro error no controlado → 500
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGenericException(Exception ex) {
        return buildProblem(ApiError.GENERIC);
    }

    private ProblemDetail buildProblem(ApiError error) {
        return buildProblem(error, getMessage(error.getDetailKey()));
    }

    private ProblemDetail buildProblem(ApiError error, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(error.getStatus(), detail);
        pd.setTitle(getMessage(error.getTitleKey()));
        pd.setProperty("timestamp", LocalDateTime.now());
        return pd;
    }

    private String getMessage(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}