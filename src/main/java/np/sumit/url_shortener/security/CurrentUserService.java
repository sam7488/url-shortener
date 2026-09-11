package np.sumit.url_shortener.security;

import lombok.RequiredArgsConstructor;
import np.sumit.url_shortener.entity.User;
import np.sumit.url_shortener.exception.UserNotFoundException;
import np.sumit.url_shortener.repository.UserRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    public Optional<User> getOptionalCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            return Optional.empty();
        }

        return userRepository.findByEmail(authentication.getName());
    }

    public User getCurrentUser() {

        return getOptionalCurrentUser()
                .orElseThrow(() ->
                        new UserNotFoundException("Authenticated user not found")
                );
    }

}
