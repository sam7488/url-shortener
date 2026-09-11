package np.sumit.url_shortener.dto.response;

import np.sumit.url_shortener.entity.ERole;

public record UserResponse (
        Long id,
        String email,
        ERole role
) {
}
