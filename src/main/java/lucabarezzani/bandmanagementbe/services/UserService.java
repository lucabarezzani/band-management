package lucabarezzani.bandmanagementbe.services;

import java.util.List;

import org.springframework.stereotype.Service;

import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.repositories.UserRepository;
import lucabarezzani.bandmanagementbe.utils.enums.ApplicationRoleEnum;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateUserPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.UserPayload;

@Service 
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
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
            u.getRole().toString(),
            u.getActive(),
            u.getInstrument() != null ? u.getInstrument().getId() : null,
            u.getSectionOrder(),
            u.getRegisteredAt(),
            u.getUpdatedAt()
        );
    }

    public List<UserPayload> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream().map(u -> getUserPayload(u)
        ).toList();
    }

    public UserPayload save(CreateUserPayload payload) {
        User u = new User();
        u.setUsername(payload.username());
        u.setEmail(payload.email());
        u.setPassword(payload.password());
        u.setFirstName(payload.firstName());
        u.setLastName(payload.lastName());
        u.setPhone(payload.phone());
        if (payload.role() == null)
            u.setRole(ApplicationRoleEnum.MUSICIAN);
        else
            u.setRole(payload.role());
        u.setActive(Boolean.TRUE);
        u.setInstrument(null);
        u.setSectionOrder(payload.sectionOrder());

        
        userRepository.save(u);
        return getUserPayload(u);
    }
}
