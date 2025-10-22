package iosolution.com.derby.repository.user;

import iosolution.com.derby.entity.user.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsersRepository extends JpaRepository<Users, Integer> {
    Optional<Users> findByUsername(String username);
    //Users findByUsername(String username);
    boolean existsByUsername(String username);
}
