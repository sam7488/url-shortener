package np.sumit.url_shortener.dto.response;

import java.time.LocalDateTime;

public record ClickDetails (
        String user,
        LocalDateTime clickedAt
) {
}
