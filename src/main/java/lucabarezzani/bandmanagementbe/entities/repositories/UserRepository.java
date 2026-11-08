package lucabarezzani.bandmanagementbe.entities.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import lucabarezzani.bandmanagementbe.entities.User;

public interface UserRepository extends JpaRepository<User,UUID> {

}
