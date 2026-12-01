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
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import es.etg.daw.dawes.store.pokemon.domain.error.EntityNotFoundException.EntityNotFoundException;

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

    // JSON mal escrito o con tipos incorrectos → 400 Bad Request
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleMalformedRequest(HttpMessageNotReadableException ex) {
        return buildProblem(ApiError.MALFORMED);
    }

    // Entidad no encontrada (por ejemplo PokemonNotFoundException) → 404 Not Found
    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail handleNotFound(EntityNotFoundException ex) {
        ProblemDetail pd = buildProblem(ApiError.NOT_FOUND);
        pd.setDetail(ex.getMessage());
        return pd;
    }

    //Error de NullPointerException → 500
    @ExceptionHandler(NullPointerException.class)
    public ProblemDetail nullPointerHandler(NullPointerException nfe) {
        return buildProblem(ApiError.INTERNAL);
    }

    // Otros errores → 500
    // Las excepciones propias de Spring (ruta inexistente 404, metodo no permitido 405, etc.)
    // ya traen su ProblemDetail con el codigo correcto, asi que se devuelve tal cual
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGenericException(Exception ex) {
        if(ex instanceof ErrorResponse errorResponse){
            return errorResponse.getBody();
        }
        return buildProblem(ApiError.GENERIC);
    }

    private ProblemDetail buildProblem(ApiError error) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                error.getStatus(), getMessage(error.getDetailKey()));
        pd.setTitle(getMessage(error.getTitleKey()));
        pd.setProperty("timestamp", LocalDateTime.now());
        return pd;
    }

    private String getMessage(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
