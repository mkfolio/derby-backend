package iosolution.com.derby.repository.user;

import iosolution.com.derby.entity.user.UsersType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserTypeRepository extends JpaRepository<UsersType, Integer> {
}
