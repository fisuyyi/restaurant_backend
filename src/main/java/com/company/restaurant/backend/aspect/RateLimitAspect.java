package com.company.restaurant.backend.aspect;

import com.company.restaurant.backend.annotation.RateLimited;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.Refill;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {

    private final HttpServletRequest request;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    @Around("@annotation(com.company.restaurant.backend.annotation.RateLimited)")
    public Object rateLimit(ProceedingJoinPoint joinPoint) throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        RateLimited rateLimited = method.getAnnotation(RateLimited.class);

        int limit = rateLimited.limit();
        int durationSeconds = rateLimited.durationInSeconds();

        String ip = request.getRemoteAddr();
        String methodName = method.getName();
        String key = methodName + ":" + ip;

        Bucket bucket = buckets.computeIfAbsent(key, k -> newBucket(limit, durationSeconds));

        if (bucket.tryConsume(1)) {
            return joinPoint.proceed();
        } else {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Слишком много запросов. Попробуйте позже.");
        }
    }

    private Bucket newBucket(int limit, int durationSeconds) {
        Refill refill = Refill.intervally(limit, Duration.ofSeconds(durationSeconds));
        Bandwidth limitConfig = Bandwidth.classic(limit, refill);
        return Bucket4j.builder()
                .addLimit(limitConfig)
                .build();
    }
}
