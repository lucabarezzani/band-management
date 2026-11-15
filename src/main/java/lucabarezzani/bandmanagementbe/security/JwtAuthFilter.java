package lucabarezzani.bandmanagementbe.security;

import java.io.IOException;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.repositories.UserRepository;
import lucabarezzani.bandmanagementbe.utils.exceptions.UnauthorizedException;

/**
 * Eseguito a ogni richiesta: se c'è un token valido, dice a Spring chi è l'utente.
 *
 * NON annotarlo con @Component: lo crea SecurityConfig. Se fosse un bean, Spring Boot lo
 * registrerebbe anche come filtro "normale", fuori dalla catena di sicurezza, e l'utente
 * autenticato verrebbe perso.
 */
@Component 
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final TokenTools tokenTools;
    private final UserRepository userRepository;
    private final HandlerExceptionResolver exceptionResolver;

    public JwtAuthFilter(TokenTools tokenTools, UserRepository userRepository,
                         HandlerExceptionResolver exceptionResolver) {
        this.tokenTools = tokenTools;
        this.userRepository = userRepository;
        this.exceptionResolver = exceptionResolver;
    }

    /**
     * Login e registrazione non passano dal filtro: anche se il client manda per sbaglio
     * un vecchio token scaduto, deve poter fare login.
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getServletPath().startsWith("/api/auth/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        // Nessun token: la richiesta prosegue come anonima.
        // Saranno le regole di SecurityConfig a decidere se l'endpoint è pubblico
        // (se non lo è, risponde l'authenticationEntryPoint con un 401).
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(BEARER_PREFIX.length());

        try {
            // 1. Il token è valido? Se no, UnauthorizedException con il motivo
            tokenTools.validateToken(token);

            // 2. Di chi è?
            String id = tokenTools.extractId(token);

            // 3. Controllo se l'utente esiste ancora ed è attivo
            User user = userRepository.findById(UUID.fromString(id))
                    .filter(User::isEnabled)
                    .orElseThrow(() -> new UnauthorizedException("User not found or disabled"));

            // 4. Comunico a Spring chi sta facendo la richiesta
            var authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (UnauthorizedException e) {
            // Siamo in un filtro, prima dei controller: il @RestControllerAdvice non vedrebbe
            // l'eccezione. La giriamo al resolver, che la passa all'advice: così il 401 ha
            // lo stesso formato JSON di tutti gli altri errori.
            SecurityContextHolder.clearContext();
            exceptionResolver.resolveException(request, response, null, e);
            return; // la richiesta si ferma qui
        }

        filterChain.doFilter(request, response);
    }
}