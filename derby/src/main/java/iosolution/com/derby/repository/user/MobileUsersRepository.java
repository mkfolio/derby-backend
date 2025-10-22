package iosolution.com.derby.repository.user;

import iosolution.com.derby.entity.user.MobileUsers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MobileUsersRepository extends JpaRepository<MobileUsers, Integer> {
    Optional<MobileUsers> findByMobileUsername(String username);
    boolean existsByMobileUsername(String username);
    boolean existsByMobileUsersId(int mobileUserId);

}
