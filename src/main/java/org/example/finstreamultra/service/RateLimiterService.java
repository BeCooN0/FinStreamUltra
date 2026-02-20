package org.example.finstreamultra.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class RateLimiterService {

    private final StringRedisTemplate stringRedisTemplate;

    @Value("${finstream.ratelimit.max-requests}")
    private Long maxRequests;

    @Value("${finstream.ratelimit.window-seconds}")
    private String windowSeconds;

    public void checkLimit(String accountNumber) {
        String key = "rate_limit:" + accountNumber;
        String luaScript =
                "local current = redis.call('INCR', KEYS[1]) " +
                        "if tonumber(current) == 1 then " +
                        "   redis.call('EXPIRE', KEYS[1], ARGV[1]) " +
                        "end " +
                        "return current";

        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
        redisScript.setScriptText(luaScript);
        redisScript.setResultType(Long.class);

        Long count = stringRedisTemplate.execute(redisScript, Collections.singletonList(key), windowSeconds);

        if (count != null && count > maxRequests) {
            throw new RuntimeException("Too many requests");
        }
    }
}