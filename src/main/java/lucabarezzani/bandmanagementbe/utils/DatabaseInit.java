package lucabarezzani.bandmanagementbe.utils;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import jakarta.transaction.Transactional;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.repositories.UserRepository;
import lucabarezzani.bandmanagementbe.utils.enums.ApplicationRoleEnum;

// crea un utente admin con username e password definiti nelle property
@Component 
public class DatabaseInit implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder bcrypt;

    @Value ("${defaultadminuser.username}")
    private String adminUsername;
    @Value ("${defaultadminuser.password}")
    private String adminPassword;
    @Value ("${defaultadminuser.firstname}")
    private String adminFirstName;
    @Value ("${defaultadminuser.lastname}")
    private String adminLastName;
    @Value ("${defaultadminuser.email}")
    private String adminEmail;

    public DatabaseInit(UserRepository userRepository, PasswordEncoder bcrypt) {
        this.userRepository = userRepository;
        this.bcrypt = bcrypt;
    }

    @Override
    @Transactional 
    public void run(String... args) throws Exception {
        if (!userRepository.existsByUsername(adminUsername)) {
            User tocreate = new User();
            tocreate.setUsername(adminUsername);
            tocreate.setPassword(bcrypt.encode(adminPassword));
            tocreate.setRole(ApplicationRoleEnum.ADMIN);
            tocreate.setFirstName(adminFirstName);
            tocreate.setLastName(adminLastName);
            tocreate.setEmail(adminEmail);
            tocreate.setActive(Boolean.TRUE);

            userRepository.save(tocreate);
        } else
            System.out.println("L'admin user di default esiste già");
    }

}
