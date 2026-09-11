package np.sumit.url_shortener.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import np.sumit.url_shortener.dto.request.UserLoginRequest;
import np.sumit.url_shortener.dto.request.UserRegisterRequest;
import np.sumit.url_shortener.dto.response.UserLoginResponse;
import np.sumit.url_shortener.dto.response.UserResponse;
import np.sumit.url_shortener.entity.ERole;
import np.sumit.url_shortener.entity.Role;
import np.sumit.url_shortener.entity.User;
import np.sumit.url_shortener.exception.EmailAlreadyExistsException;
import np.sumit.url_shortener.exception.RoleNotFoundException;
import np.sumit.url_shortener.mapper.UserMapper;
import np.sumit.url_shortener.repository.RoleRepository;
import np.sumit.url_shortener.repository.UserRepository;
import np.sumit.url_shortener.security.CustomUserDetails;
import np.sumit.url_shortener.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    private final UserMapper userMapper;

    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public UserResponse register(UserRegisterRequest registerRequest) {

        if(userRepository.existsByEmail(registerRequest.email())) {

            throw new EmailAlreadyExistsException(
                    "Email : " + registerRequest.email() + " is already in use"
            );
        }

        Role role = roleRepository
                .findByName(ERole.USER)
                .orElseThrow(() ->
                        new RoleNotFoundException(
                                "Role with name USER not found"
                        )
                );


        User user = userMapper.toEntity(registerRequest, role);
        user.setPassword(passwordEncoder.encode(registerRequest.password()));

        User savedUser = userRepository.save(user);

        log.info(
                "User saved successfully: userId={}, email={}",
                savedUser.getId(),
                savedUser.getEmail()
        );

        return userMapper.toResponse(user);
    }

    public UserLoginResponse login(UserLoginRequest loginRequest) {

        log.info("Login request received: identifier={}",
                loginRequest.email()
        );

        try {

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.email(),
                            loginRequest.password()
                    )
            );

            CustomUserDetails userDetails =
                    (CustomUserDetails) authentication.getPrincipal();

            String token = jwtService.generateJwtToken(
                    userDetails.getUsername(),
                    userDetails.getRole()
            );

            log.info("User logged in successfully: identifier={}",
                    loginRequest.email()
            );

            return new UserLoginResponse(token);
        }
        catch (AuthenticationException e) {
            log.warn("Login failed: invalid credentials for identifier={}",
                    loginRequest.email());

            throw e;
        }
    }
}
