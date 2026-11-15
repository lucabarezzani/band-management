package lucabarezzani.bandmanagementbe.services;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.transaction.Transactional;
import lucabarezzani.bandmanagementbe.entities.Instrument;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.repositories.InstrumentRepository;
import lucabarezzani.bandmanagementbe.repositories.UserRepository;
import lucabarezzani.bandmanagementbe.security.TokenTools;
import lucabarezzani.bandmanagementbe.utils.enums.ApplicationRoleEnum;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.auth.LoginRequestPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.auth.RegisterRequestPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.UserPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.auth.LoginResponsePayload;

@Service 
public class AuthService {
    
    private final UserRepository userRepository;
    private final InstrumentRepository instrumentRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenTools tokenTools;

    public AuthService(UserRepository userRepository, InstrumentRepository instrumentRepository,
                       PasswordEncoder passwordEncoder, TokenTools tokenTools) {
        this.userRepository = userRepository;
        this.instrumentRepository = instrumentRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenTools = tokenTools;
    }

    public LoginResponsePayload login(LoginRequestPayload request) {
        // Stesso messaggio se lo username non esiste o la password è sbagliata:
        // così nessuno può scoprire quali username sono registrati.
        User user = userRepository.findByUsername(request.username())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        if (!user.isEnabled()) {
            throw new DisabledException("Account disabled: please contact the band secretary");
        }

        return new LoginResponsePayload(tokenTools.generateToken(user));
    }

    @Transactional
    public UserPayload register(RegisterRequestPayload request) {
        // Sostituisci ResponseStatusException con le tue eccezioni di dominio, se le hai già.
        if (userRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already in use");
        }

        Instrument instrument = instrumentRepository.findById(request.instrumentId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Instrument not found"));

        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setEmail(request.email());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setPhone(request.phone());
        user.setRole(ApplicationRoleEnum.MUSICIAN);
        user.setActive(true);
        user.assignInstrument(instrument, userRepository.findMaxSectionOrder(instrument.getId())
            .orElseThrow(() -> new RuntimeException("Instrument id not valid")) 
            + 1);

        User saved = userRepository.save(user);
        
        return new UserPayload(
            saved.getId(),
            saved.getUsername(),
            saved.getEmail(),
            saved.getFirstName(),
            saved.getLastName(),
            saved.getPhone(),
            saved.getAvatarUrl(),
            saved.getAvatarPublicId(),
            saved.getRole(),
            saved.getActive(),
            saved.getInstrument() != null ? saved.getInstrument().getId() : null,
            saved.getSectionOrder(),
            saved.getRegisteredAt(),
            saved.getUpdatedAt()
        );
    }
}
