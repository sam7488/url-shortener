package np.sumit.url_shortener.security;

import lombok.RequiredArgsConstructor;
import np.sumit.url_shortener.entity.User;
import np.sumit.url_shortener.exception.UserNotFoundException;
import np.sumit.url_shortener.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User with email " + email + " not found"
                        )
                );

        return new CustomUserDetails(user);
    }
}
