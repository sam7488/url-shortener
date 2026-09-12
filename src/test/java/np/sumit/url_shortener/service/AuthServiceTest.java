package np.sumit.url_shortener.service;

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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_ThrowEmailAlreadyExistsException() {
        UserRegisterRequest request =
                new UserRegisterRequest(
                        "user@gmail.com",
                        "password"
                );

        when(userRepository.existsByEmail(request.email()))
                .thenReturn(true);

        EmailAlreadyExistsException ex =
                assertThrows(
                        EmailAlreadyExistsException.class,
                        () -> authService.register(request)
                );

        assertEquals("Email : " + request.email() + " is already in use", ex.getMessage());

        verify(userRepository).existsByEmail(request.email());
    }

    @Test
    void register_ThrowRoleNotFoundException() {
        UserRegisterRequest request =
                new UserRegisterRequest(
                        "user@gmail.com",
                        "password"
                );

        when(userRepository.existsByEmail(request.email()))
                .thenReturn(false);

        when(roleRepository.findByName(ERole.USER))
                .thenReturn(Optional.empty());

        RoleNotFoundException ex =
                assertThrows(
                        RoleNotFoundException.class,
                        () -> authService.register(request)
                );

        assertEquals("Role with name " + ERole.USER + " not found", ex.getMessage());

        verify(userRepository).existsByEmail(request.email());

        verify(roleRepository).findByName(ERole.USER);

    }

    @Test
    void register_shouldRegisterSuccessfully() {
        UserRegisterRequest request =
                new UserRegisterRequest(
                        "user@gmail.com",
                        "password"
                );

        Role userRole = new Role();
        userRole.setName(ERole.USER);

        User user = new User();
        user.setEmail(request.email());
        user.setRole(userRole);

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setEmail(user.getEmail());
        savedUser.setPassword(request.password());
        savedUser.setRole(userRole);

        UserResponse expectedResponse = new UserResponse(
                1L,
                user.getEmail(),
                user.getRole().getName()
        );

        when(userRepository.existsByEmail(request.email()))
                .thenReturn(false);

        when(roleRepository.findByName(ERole.USER))
                .thenReturn(Optional.of(userRole));

        when(userMapper.toEntity(request, userRole))
                .thenReturn(user);

        when(passwordEncoder.encode(request.password()))
                .thenReturn("encoded_password");

        when(userRepository.save(user))
                .thenReturn(savedUser);

        when(userMapper.toResponse(user))
                .thenReturn(expectedResponse);

        assertEquals(expectedResponse, authService.register(request));

        verify(userRepository).existsByEmail(request.email());
        verify(roleRepository).findByName(ERole.USER);
        verify(userMapper).toEntity(request, userRole);
        verify(passwordEncoder).encode(request.password());
        verify(userMapper).toResponse(user);
    }

    @Test
    void login_shouldThrowAuthenticationException_whenCredentialsAreInvalid() {

        UserLoginRequest loginRequest = new UserLoginRequest(
                "test@gmail.com",
                "wrong@password"
        );

        AuthenticationException authenticationException =
                new BadCredentialsException("Invalid Credentials");

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenThrow(authenticationException);

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isSameAs(authenticationException);

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void login_shouldReturnToken_whenCredentialsAreValid() {
        UserLoginRequest loginRequest = new UserLoginRequest(
                "test@gmail.com",
                "test@password"
        );

        Authentication authentication = mock(Authentication.class);

        CustomUserDetails userDetails = mock(CustomUserDetails.class);

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenReturn(authentication);

        when(authentication.getPrincipal())
                .thenReturn(userDetails);

        when(userDetails.getUsername())
                .thenReturn("test@gmail.com");

        when(userDetails.getRole())
                .thenReturn("USER");

        when(jwtService.generateJwtToken(
                "test@gmail.com",
                "USER"
        )).thenReturn("token");

        UserLoginResponse expectedResponse = new UserLoginResponse("token");

        UserLoginResponse actualResponse = authService.login(loginRequest);

        assertEquals(expectedResponse, actualResponse);

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(authentication).getPrincipal();
        verify(userDetails).getUsername();
        verify(userDetails).getRole();
        verify(jwtService).generateJwtToken("test@gmail.com", "USER");

    }
}
