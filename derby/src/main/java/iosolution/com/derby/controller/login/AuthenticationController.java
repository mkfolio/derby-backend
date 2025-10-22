package iosolution.com.derby.controller.login;

import iosolution.com.derby.dto.ChangePasswordRequestDTO;
import iosolution.com.derby.entity.user.UsersType;
import iosolution.com.derby.service.user.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService service;
    private final CustomUserDetailsService customUserDetailsService;
    private final JwtService jwtService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ResponseEntity<?> register(
            @RequestBody @Valid RegistrationRequest request
    ) {
        if (service.usernameExists(request.getUsername())) { // Check if username already exists
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Username already taken");
        }
        service.register(request);
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/userType")
    public List<UsersType> getTypes(){
       return service.getAllusersType();
    }


    @PostMapping("/authenticate")
    public ResponseEntity<AuthenticationResponse> authenticate(
            @RequestBody @Valid AuthenticationRequest request
    ){
        return ResponseEntity.ok(service.authenticate(request));
    }

    @GetMapping("/exists/{username}")
    public ResponseEntity<Boolean> usernameExists(@PathVariable String username) {
        boolean exists = service.usernameExists(username);
        return ResponseEntity.ok(exists);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<AuthenticationResponse> refreshToken(HttpServletRequest request) {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            String username = jwtService.extractUsername(token);
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

            // Here, check if the current token is still valid or if we need to use the refresh token
            if (jwtService.isTokenValid(token, userDetails)) {
                String newToken = jwtService.generateToken(new HashMap<>(), userDetails);
                return ResponseEntity.ok(new AuthenticationResponse(newToken));
            } else {
                // Handle the case where the token is not valid (e.g., expired)
                // This might involve checking a refresh token (if implemented)
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequestDTO changePasswordRequest, Principal principal) {
        String username = principal.getName();
        service.changePassword(username, changePasswordRequest.getCurrentPassword(), changePasswordRequest.getNewPassword());
        return ResponseEntity.ok("Password changed successfully");
    }

    @DeleteMapping("/delete/{userId}")
    public ResponseEntity<?> deleteEvent(@PathVariable int userId) {
        service.deleteUser(userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/resetPassword")
    public ResponseEntity<String> resetPassword(@RequestParam String username) {
        String newPassword = service.resetPassword(username);
        return ResponseEntity.ok(newPassword);
    }

}
