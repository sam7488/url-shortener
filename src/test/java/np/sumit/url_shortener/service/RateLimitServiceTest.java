package np.sumit.url_shortener.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class RateLimitServiceTest {

    @Autowired
    private RateLimitService rateLimitService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private final String ipAddress = "test-ip";

    @BeforeEach
    void clearRateLimit() {
        redisTemplate.delete("rate_limit:" + ipAddress);
    }

    @Test
    void shouldAllowRequestsWithinLimit() {

        for (int i = 0; i < 10; i++) {
            assertThat(rateLimitService.isAllowed(ipAddress))
                    .isTrue();
        }
    }

    @Test
    void shouldRejectRequestAfterLimitIsReached() {

        for (int i = 0; i < 10; i++) {
            rateLimitService.isAllowed(ipAddress);
        }

        assertThat(rateLimitService.isAllowed(ipAddress))
                .isFalse();
    }
}