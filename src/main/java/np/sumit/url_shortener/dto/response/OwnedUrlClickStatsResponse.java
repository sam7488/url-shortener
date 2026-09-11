package np.sumit.url_shortener.dto.response;

import java.util.List;

public record OwnedUrlClickStatsResponse (
        Long totalUrlClicks,
        List<ClickDetails> clickDetailsList
){
}
