package iosolution.com.derby.controller.login;

import iosolution.com.derby.repository.user.MobileUsersRepository;
import iosolution.com.derby.service.user.MobileAuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mobileAuth")
@RequiredArgsConstructor
public class MobileAuthenticationController {


    private final MobileAuthenticationService mobileService;
    private final MobileUsersRepository mobileUsersRepository;

    @PostMapping("/mobile/register")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ResponseEntity<?> registerMobile(
            @RequestBody @Valid MobileRegistrationRequest request
    ) {
        if (mobileService.usernameExists(request.getUsername())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Username already taken");
        }
        mobileService.register(request);
        return ResponseEntity.accepted().build();
    }


    @PostMapping("/mobile/authenticate")
    public ResponseEntity<AuthenticationResponse> authenticateMobile(
            @RequestBody @Valid MobileAuthenticationRequest request
    ) {
        return ResponseEntity.ok(mobileService.authenticate(request));
    }

    @GetMapping("/mobile/checkUsername")
    public ResponseEntity<CheckResponse> checkUsername(@RequestParam String username) {
        boolean exists = mobileUsersRepository.existsByMobileUsername(username);
        return ResponseEntity.ok(new CheckResponse(exists));
    }

    @GetMapping("/mobile/checkMobileUserId")
    public ResponseEntity<CheckResponse> checkMobileUserId(@RequestParam int mobileUserId) {
        boolean exists = mobileUsersRepository.existsByMobileUsersId(mobileUserId);
        return ResponseEntity.ok(new CheckResponse(exists));
    }
}
