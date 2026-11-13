package lucabarezzani.bandmanagementbe.services;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import lucabarezzani.bandmanagementbe.entities.Instrument;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.repositories.UserRepository;
import lucabarezzani.bandmanagementbe.utils.UserFilters;
import lucabarezzani.bandmanagementbe.utils.enums.ApplicationRoleEnum;
import lucabarezzani.bandmanagementbe.utils.payloads.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateUserPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.UserPayload;

@Service 
public class UserService {

    private final UserRepository userRepository;
    private final InstrumentService instrumentService;

    public UserService(UserRepository userRepository, InstrumentService instrumentService) {
        this.userRepository = userRepository;
        this.instrumentService = instrumentService;
    }

    private UserPayload getUserPayload(User u) {
        return new UserPayload(
            u.getId(),
            u.getUsername(),
            u.getEmail(),
            u.getFirstName(),
            u.getLastName(),
            u.getPhone(),
            u.getAvatarUrl(),
            u.getAvatarPublicId(),
            u.getRole(),
            u.getActive(),
            u.getInstrument() != null ? u.getInstrument().getId() : null,
            u.getSectionOrder(),
            u.getRegisteredAt(),
            u.getUpdatedAt()
        );
    }

    private static String toLikePattern(String q) {
        if (q == null || q.isBlank()) {
            return "%";
        }
        String escaped = q.trim().toLowerCase()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }

    public Page<UserPayload> search(UserFilters uf, Pageable pageable) {
        String q = uf.q() == null ? "" : uf.q().trim().toLowerCase();

        return userRepository.search(uf.role(), uf.instrumentId(), uf.active(), toLikePattern(q), pageable).map(this::getUserPayload);
    }

    public UserPayload findById(UUID userId) {
        return getUserPayload(userRepository.findById(userId).orElseThrow(() -> new NotFoundException("user not found: " + userId)));
    }

    public UserPayload save(CreateUserPayload payload) {
        User toCreate = new User();
        toCreate.setUsername(payload.username());
        toCreate.setEmail(payload.email());
        toCreate.setPassword(payload.password());
        toCreate.setFirstName(payload.firstName());
        toCreate.setLastName(payload.lastName());
        toCreate.setPhone(payload.phone());
        if (payload.role() == null)
            toCreate.setRole(ApplicationRoleEnum.MUSICIAN);
        else
            toCreate.setRole(payload.role());
        toCreate.setActive(Boolean.TRUE);
        Instrument instrument = payload.instrumentId() != null
                ? instrumentService.findById(payload.instrumentId())
                : null;
        Integer order = instrument != null
                ? (userRepository.findMaxSectionOrder(instrument.getId()).orElse(0)) + 1
                : null;
        toCreate.assignInstrument(instrument, order);

        userRepository.save(toCreate);
        return getUserPayload(toCreate);
    }
}
