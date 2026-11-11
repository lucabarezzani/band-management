package lucabarezzani.bandmanagementbe.utils;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException; // NON java.nio.file.AccessDeniedException
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import lucabarezzani.bandmanagementbe.utils.payloads.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.ErrorResponsePayload;

@RestControllerAdvice 
public class GlobalExceptionHandler {

    @ExceptionHandler(value = IllegalArgumentException.class, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ErrorResponsePayload> handleIllegalArgument(IllegalArgumentException ex) {
        String message = "Invalid input: " + ex.getMessage();

        ErrorResponsePayload body = new ErrorResponsePayload(
                "Invalid input", message, Instant.now());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }

    // 401: credenziali sbagliate, account disattivato, token mancante/scaduto/non valido
    @ExceptionHandler(value = AuthenticationException.class, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ResponseEntity<ErrorResponsePayload> handleAuthentication(AuthenticationException ex) {
        ex.printStackTrace();
        String message = (ex instanceof BadCredentialsException || ex instanceof DisabledException)
                ? ex.getMessage()
                : "Autenticazione richiesta: token mancante, non valido o scaduto";

        ErrorResponsePayload body = new ErrorResponsePayload(
                "Unauthorized", message, Instant.now());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }

    // 403: utente autenticato ma con un ruolo che non basta
    @ExceptionHandler(value = AccessDeniedException.class, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ResponseEntity<ErrorResponsePayload> handleAccessDenied(AccessDeniedException ex) {
        String message = ex.getMessage();

        ErrorResponsePayload body = new ErrorResponsePayload(
                "Unauthorized", message, Instant.now());

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }

    // 404 - NotFoundException
    @ExceptionHandler(value = NotFoundException.class, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<ErrorResponsePayload> handleEntityNotFound(NotFoundException ex) {
        String message = ex.getMessage();

        ErrorResponsePayload body = new ErrorResponsePayload(
                "NotFound", message, Instant.now());

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }
}
