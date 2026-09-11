package np.sumit.url_shortener.service;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.UUID;

@Service
public class RateLimitService {

    private final RedisTemplate<String, String> redisTemplate;
    private final RedisScript<Long> rateLimitScript;

    public RateLimitService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.rateLimitScript = RedisScript.of(
                new ClassPathResource("rate_limit.lua"),
                Long.class
        );
    }

    public boolean isAllowed(String ipAddress) {

        String key = "rate_limit:" + ipAddress;

        long now = System.currentTimeMillis();
        long window = 60_000;
        long limit = 10;

        String requestId = now + ":" + UUID.randomUUID();

        Long result = redisTemplate.execute(
                rateLimitScript,
                Collections.singletonList(key),
                String.valueOf(now),
                String.valueOf(window),
                String.valueOf(limit),
                requestId
        );

        return result != null && result == 1;
    }
}
