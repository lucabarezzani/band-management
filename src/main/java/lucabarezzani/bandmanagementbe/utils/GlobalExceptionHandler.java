package lucabarezzani.bandmanagementbe.utils;

import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import tools.jackson.databind.exc.InvalidFormatException;

import org.springframework.dao.DataIntegrityViolationException;

import lucabarezzani.bandmanagementbe.utils.exceptions.AlreadyExistsException;
import lucabarezzani.bandmanagementbe.utils.exceptions.BadRequestException;
import lucabarezzani.bandmanagementbe.utils.exceptions.DeleteException;
import lucabarezzani.bandmanagementbe.utils.exceptions.ExternalServiceException;
import lucabarezzani.bandmanagementbe.utils.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.exceptions.UnauthorizedException;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.ErrorResponsePayload;

@RestControllerAdvice 
public class GlobalExceptionHandler {

    // 401 dal filtro: token scaduto, token non valido, utente disattivato.
    // OBBLIGATORIO: se manca, il filtro risponde con un corpo vuoto.
    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ResponseEntity<ErrorResponsePayload> handleUnauthorized(UnauthorizedException ex) {
        ErrorResponsePayload body = new ErrorResponsePayload(ex.getMessage(), Instant.now());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body);
    }

    // 401 da Spring Security: credenziali sbagliate al login, account disattivato,
    // token assente su un endpoint protetto.
    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ResponseEntity<ErrorResponsePayload> handleAuthentication(AuthenticationException ex) {
        String message = (ex instanceof BadCredentialsException || ex instanceof DisabledException)
                ? ex.getMessage()
                : "Authentication required: please log in";

        ErrorResponsePayload body = new ErrorResponsePayload(message, Instant.now());
        HttpStatus status = message.equals("The oldPassword did not match") ? HttpStatus.BAD_REQUEST : HttpStatus.UNAUTHORIZED;
        return ResponseEntity.status(status)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body);
    }

    // 403: utente autenticato ma con un ruolo che non basta
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ResponseEntity<ErrorResponsePayload> handleAccessDenied(AccessDeniedException e) {
        ErrorResponsePayload body = new ErrorResponsePayload("You don't have permission to perform this operation", Instant.now());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body);
    }

    // 400
    @ExceptionHandler(value = IllegalArgumentException.class, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ErrorResponsePayload> handleIllegalArgument(IllegalArgumentException ex) {
        String message = "Invalid input: " + ex.getMessage();

        ErrorResponsePayload body = new ErrorResponsePayload(message, Instant.now());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body);
    }

    // 400 - enum non valido
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponsePayload> handleNotReadable(HttpMessageNotReadableException ex) {
        System.out.println("Causa: " + (ex.getCause() == null ? "nessuna" : ex.getCause()));
        ErrorResponsePayload body = null;

        if (ex.getCause() instanceof InvalidFormatException ife) {
            String field = ife.getPath().isEmpty()
                ? "unknown"
                : ife.getPath().get(ife.getPath().size() - 1).getPropertyName();
            
            if (ife.getTargetType().isEnum()) {
                String allowed = Arrays.stream(ife.getTargetType().getEnumConstants())
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));

                body = new ErrorResponsePayload("value: " + ife.getValue() + " not valid for the field '" + field + "'. Permitted values: [" + allowed + "]", 
                    Instant.now());
            } else if (ife.getMessage().contains("java.util.UUID")) {
                body = new ErrorResponsePayload("value: " + ife.getValue() + " not valid for the field '" + field + "'. Must be a valid UUID", 
                    Instant.now());
            }
        } else {
            body = new ErrorResponsePayload("Request not well formed", 
            Instant.now());
        }
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body);
    }

    // 400 - MethodArgumentNotValidException
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponsePayload> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();

        // Errori legati a un campo: @NotBlank, @Size, @Email, @AssertTrue...
        ex.getBindingResult().getFieldErrors()
                .forEach(err -> errors.putIfAbsent(err.getField(), err.getDefaultMessage()));

        // Errori sull'oggetto intero, se un giorno userai validatori a livello di classe
        ex.getBindingResult().getGlobalErrors()
                .forEach(err -> errors.putIfAbsent(err.getObjectName(), err.getDefaultMessage()));

        ErrorResponsePayload body = new ErrorResponsePayload("Non valid Data", Instant.now(), errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body);
    }

    // 400 - BadRequestException
    @ExceptionHandler(BadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponsePayload> handleBadRequestException(BadRequestException ex) {
        ErrorResponsePayload body = new ErrorResponsePayload(ex.getMessage(), Instant.now());
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body);
    }

    // 404: NotFoundException
    @ExceptionHandler(value = NotFoundException.class, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<ErrorResponsePayload> handleEntityNotFound(NotFoundException ex) {
        String message = ex.getMessage();

        ErrorResponsePayload body = new ErrorResponsePayload(message, Instant.now());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body);
    }

    // 409: DeleteException
    @ExceptionHandler(value = DeleteException.class, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ResponseEntity<ErrorResponsePayload> handleDeleteException(DeleteException ex) {
        String message = ex.getMessage();

        ErrorResponsePayload body = new ErrorResponsePayload(message, Instant.now());

        return ResponseEntity.status(HttpStatus.CONFLICT)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body);
    }

    // 409: AlreadyExistsException
    @ExceptionHandler(value = AlreadyExistsException.class, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ResponseEntity<ErrorResponsePayload> handleAlreadyExistsException(AlreadyExistsException ex) {
        String message = ex.getMessage();

        ErrorResponsePayload body = new ErrorResponsePayload(message, Instant.now());

        return ResponseEntity.status(HttpStatus.CONFLICT)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body);
    }

    // 500 - DataIntegrityViolationException
    @ExceptionHandler(value = DataIntegrityViolationException.class, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<ErrorResponsePayload> handlePSQLException(DataIntegrityViolationException ex) {
        System.out.println(ex);
        String message = ex.getMessage();
        if (message.contains("users_username_key") && message.contains("already exists"))
            message = "An user with the same username already exists";
        else if (message.contains("instruments_name_key"))
            message = "An instrument with the same name already exists";

        ErrorResponsePayload body = new ErrorResponsePayload(message, Instant.now());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body);
    }

    // 500 - RuntimeException
    @ExceptionHandler(value = RuntimeException.class, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<ErrorResponsePayload> handleRuntimeException(RuntimeException ex) {
        System.out.println(ex);
        String message = ex.getMessage();
        ErrorResponsePayload body = new ErrorResponsePayload(message, Instant.now());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body);
    }

    // 502 - RuntimeException
    @ExceptionHandler(value = ExternalServiceException.class, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ResponseEntity<ErrorResponsePayload> handleExternalServiceException(ExternalServiceException ex) {
        System.out.println(ex);
        String message = ex.getMessage();
        ErrorResponsePayload body = new ErrorResponsePayload(message, Instant.now());

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body);
    }
}
