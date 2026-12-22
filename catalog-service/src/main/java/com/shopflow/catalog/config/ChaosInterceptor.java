package com.shopflow.catalog.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.concurrent.ThreadLocalRandom;

@Configuration
public class ChaosInterceptor implements HandlerInterceptor, WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(ChaosInterceptor.class);
    private final ChaosProperties chaos;

    public ChaosInterceptor(ChaosProperties chaos) {
        this.chaos = chaos;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).addPathPatterns("/api/products/**");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (chaos.delayMs() > 0) {
            log.warn("[CHAOS] latence simulée de {} ms", chaos.delayMs());
            Thread.sleep(chaos.delayMs());
        }
        if (chaos.failureRate() > 0 && ThreadLocalRandom.current().nextDouble() < chaos.failureRate()) {
            log.warn("[CHAOS] panne simulée -> HTTP 500");
            response.sendError(500, "Panne simulée");
            return false;
        }
        return true;
    }
}
