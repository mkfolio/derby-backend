package iosolution.com.derby.service.user;

import iosolution.com.derby.entity.user.MobileUsers;
import iosolution.com.derby.repository.user.MobileUsersRepository;
import iosolution.com.derby.util.CustomMobileUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomMobileUserDetailsService implements UserDetailsService {

    private final MobileUsersRepository mobileUsersRepository;

    @Autowired
    public CustomMobileUserDetailsService(MobileUsersRepository mobileUsersRepository) {
        this.mobileUsersRepository = mobileUsersRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        MobileUsers mobileUser = mobileUsersRepository.findByMobileUsername(username).orElseThrow(() ->
                new UsernameNotFoundException("Could not found user"));

        return new CustomMobileUserDetails(mobileUser);
    }

}
