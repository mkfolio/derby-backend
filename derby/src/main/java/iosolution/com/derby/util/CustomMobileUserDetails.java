package iosolution.com.derby.util;

import iosolution.com.derby.entity.user.MobileUsers;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class CustomMobileUserDetails implements UserDetails {

    private final MobileUsers mobileUsers;

    public CustomMobileUserDetails(MobileUsers mobileUsers) {
        this.mobileUsers = mobileUsers;
    }

    public MobileUsers getMobileUsers() {
        return mobileUsers;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_MOBILE_USER"));
    }

    @Override
    public String getPassword() {
        return mobileUsers.getMobilePassword();
    }

    @Override
    public String getUsername() {
        return mobileUsers.getMobileUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
