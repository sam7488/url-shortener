package np.sumit.url_shortener.dto.response;

import java.time.LocalDateTime;

public record UrlResponse (
    String originalUrl,
    String shortCode,
    LocalDateTime createdAt,
    LocalDateTime expiresAt
) {}
