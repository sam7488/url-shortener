package np.sumit.url_shortener.dto.response;

import java.time.LocalDateTime;

public record UrlClicksStatsResponse(
        Long click,
        String user,
        LocalDateTime clickedAt,
        String IP
){}
