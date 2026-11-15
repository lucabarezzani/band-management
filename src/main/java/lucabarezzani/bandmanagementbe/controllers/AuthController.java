package lucabarezzani.bandmanagementbe.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lucabarezzani.bandmanagementbe.services.AuthService;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.auth.LoginRequestPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.auth.RegisterRequestPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.UserPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.auth.LoginResponsePayload;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserPayload register(@RequestBody @Valid RegisterRequestPayload request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public LoginResponsePayload login(@RequestBody @Valid LoginRequestPayload request) {
        return authService.login(request);
    }
}