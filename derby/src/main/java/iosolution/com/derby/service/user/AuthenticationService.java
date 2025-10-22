package iosolution.com.derby.service.user;

import iosolution.com.derby.controller.login.AuthenticationRequest;
import iosolution.com.derby.controller.login.AuthenticationResponse;
import iosolution.com.derby.controller.login.RegistrationRequest;
import iosolution.com.derby.entity.TellerCashOnHand;
import iosolution.com.derby.entity.user.Users;
import iosolution.com.derby.entity.user.UsersType;
import iosolution.com.derby.repository.TellerCashOnHandRepository;
import iosolution.com.derby.repository.user.UserTypeRepository;
import iosolution.com.derby.repository.user.UsersRepository;
import iosolution.com.derby.util.CustomUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserTypeRepository userTypeRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsersRepository usersRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CustomUserDetailsService customUserDetailsService;
    private final TellerCashOnHandRepository tellerCashOnHandRepository;

    public void register(RegistrationRequest request) {
        UsersType userType = userTypeRepository.findById(request.getUsersTypeId()).orElseThrow();

        Users users = new Users();
        users.setUsername(request.getUsername());
        users.setPassword(passwordEncoder.encode(request.getPassword()));
        users.setActive(true);
        users.setName(request.getName());
        users.setRegistrationDate(new Date(System.currentTimeMillis()));
        users.setUserTypeId(userType);
        usersRepository.save(users);

        if(request.getUsersTypeId() == 2){
            TellerCashOnHand tellerCashOnHand = new TellerCashOnHand();
            tellerCashOnHand.setUserId(users.getUserId());
            tellerCashOnHand.setCashOnHand(new BigDecimal(0));

            tellerCashOnHandRepository.save(tellerCashOnHand);
        }

        //usersRepository.save(users);
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        var auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        var claims = new HashMap<String, Object>();
        var customUserDetails = (CustomUserDetails) auth.getPrincipal();
        var user = customUserDetails.getUsers();
        claims.put("name", user.getName());
        claims.put("userId", user.getUserId());
        var jwtToken = jwtService.generateToken(claims, customUserDetails);
        return AuthenticationResponse.builder().token(jwtToken).build();
    }

    public List<UsersType> getAllusersType() {
        return userTypeRepository.findAll();
    }

    public boolean usernameExists(String username) {
        return usersRepository.existsByUsername(username);
    }

    public void changePassword(String username, String currentPassword, String newPassword) {
        Users users = usersRepository.findByUsername(username).orElseThrow();

        if (!passwordEncoder.matches(currentPassword, users.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        users.setPassword(passwordEncoder.encode(newPassword));
        usersRepository.save(users);
    }

    public void deleteUser(int userId){
        Users users = usersRepository.findById(userId).orElseThrow();
        usersRepository.delete(users);
    }

    public String resetPassword(String username) {
        Users user = usersRepository.findByUsername(username)
                .orElseThrow();

        String newPassword = generateRandomPassword();
        user.setPassword(passwordEncoder.encode(newPassword));
        usersRepository.save(user);

        return newPassword;
    }

    private String generateRandomPassword() {
        int length = 10;
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
        Random rnd = new Random();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(rnd.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
