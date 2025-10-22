package iosolution.com.derby.service.user;

import iosolution.com.derby.controller.login.AuthenticationResponse;
import iosolution.com.derby.controller.login.MobileAuthenticationRequest;
import iosolution.com.derby.controller.login.MobileRegistrationRequest;
import iosolution.com.derby.entity.user.MobileUsers;
import iosolution.com.derby.repository.user.MobileUsersRepository;
import iosolution.com.derby.util.CustomMobileUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;

@Service
@RequiredArgsConstructor
public class MobileAuthenticationService {

    private final MobileUsersRepository mobileUsersRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public void register(MobileRegistrationRequest request) {
        MobileUsers mobileUser = new MobileUsers();
        mobileUser.setMobileUsername(request.getUsername());
        mobileUser.setMobilePassword(passwordEncoder.encode(request.getPassword()));
        mobileUser.setMobileName(request.getName());
        mobileUser.setMobileWalletAmount(BigDecimal.valueOf(0));
        mobileUser.setMobileRegisteredAt(new Date());

        mobileUsersRepository.save(mobileUser);
    }

    public AuthenticationResponse authenticate(MobileAuthenticationRequest request) {
        var auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        var customMobileUserDetails = (CustomMobileUserDetails) auth.getPrincipal();
        var mobileUser = customMobileUserDetails.getMobileUsers();
        var claims = new HashMap<String, Object>();
        claims.put("name", mobileUser.getMobileName());
        claims.put("mobileUsersId", mobileUser.getMobileUsersId());
        var jwtToken = jwtService.generateToken(claims, customMobileUserDetails);
        return AuthenticationResponse.builder().token(jwtToken).build();
    }

    public boolean usernameExists(String username) {
        return mobileUsersRepository.existsByMobileUsername(username);
    }

    public boolean mobileUserIdExists(int mobileUserId) {
        return mobileUsersRepository.existsByMobileUsersId(mobileUserId);
    }

    //TODO :: use cache
    public boolean checkMobileUserId(int mobileUserId) {
        return mobileUsersRepository.existsByMobileUsersId(mobileUserId);
    }

}
