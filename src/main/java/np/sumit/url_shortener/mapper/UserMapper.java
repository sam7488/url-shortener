package np.sumit.url_shortener.mapper;

import np.sumit.url_shortener.dto.request.UserRegisterRequest;
import np.sumit.url_shortener.dto.response.UserResponse;
import np.sumit.url_shortener.entity.Role;
import np.sumit.url_shortener.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public User toEntity(UserRegisterRequest registerRequest, Role role) {
        User user = new User();

        user.setEmail(registerRequest.email());
        user.setRole(role);

        return user;
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getRole().getName()
        );
    }
}
