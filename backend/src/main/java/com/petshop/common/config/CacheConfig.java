package com.petshop.common.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * 本地热点缓存（Caffeine）。
 *
 * <p>单实例即可支撑数百并发浏览；多实例部署时请替换为 Redis，
 * 并将 {@code @CacheEvict} 改为发布缓存失效事件。</p>
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String HOME = "home";
    public static final String PRODUCT_DETAIL = "productDetail";
    public static final String CATEGORIES = "categories";
    public static final String BRANDS = "brands";
    public static final String RECOMMEND = "recommend";
    public static final String DASHBOARD = "dashboard";

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager(
                HOME, PRODUCT_DETAIL, CATEGORIES, BRANDS, RECOMMEND, DASHBOARD);
        manager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(3_000)
                .expireAfterWrite(60, TimeUnit.SECONDS)
                .recordStats());
        return manager;
    }
}
