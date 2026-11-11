package lucabarezzani.bandmanagementbe.services;

import java.util.List;

import org.springframework.stereotype.Service;

import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.repositories.UserRepository;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.UserPayload;

@Service 
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserPayload> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream().map(u -> new UserPayload(
            u.getId(),
            u.getFirstName(),
            u.getEmail()
        )).toList();
    }

    public UserPayload save(UserPayload user) {
        User u = new User();
        userRepository.save(u);
        return user;
    }
}
