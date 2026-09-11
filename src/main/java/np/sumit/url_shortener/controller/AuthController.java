package np.sumit.url_shortener.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import np.sumit.url_shortener.dto.request.UserLoginRequest;
import np.sumit.url_shortener.dto.request.UserRegisterRequest;
import np.sumit.url_shortener.dto.response.UserLoginResponse;
import np.sumit.url_shortener.dto.response.UserResponse;
import np.sumit.url_shortener.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody UserRegisterRequest request
    ) {
        UserResponse registerResponse = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(registerResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<UserLoginResponse> login(
            @Valid @RequestBody UserLoginRequest request
    ) {

        UserLoginResponse loginResponse = authService.login(request);

        return ResponseEntity.ok(loginResponse);
    }
}
