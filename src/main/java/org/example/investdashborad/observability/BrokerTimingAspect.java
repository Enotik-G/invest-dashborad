package org.example.investdashborad.observability;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Aspect
@Component
public class BrokerTimingAspect {
    private static final Logger log = LoggerFactory.getLogger(BrokerTimingAspect.class);

    @Around("execution(* org.example.investdashborad.application.BrokerGateway.*(..))")
    public Object measure(ProceedingJoinPoint call) throws Throwable {
        long start = System.nanoTime();
        boolean success = false;
        try {
            Object result = call.proceed();
            success = true;
            return result;
        } finally {
            long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            log.info("Broker operation={} success={} durationMs={}", call.getSignature().getName(), success, elapsed);
        }
    }
}
