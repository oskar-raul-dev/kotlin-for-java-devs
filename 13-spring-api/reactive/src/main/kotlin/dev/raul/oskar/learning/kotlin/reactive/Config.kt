package dev.raul.oskar.learning.kotlin.reactive

import com.github.benmanes.caffeine.cache.Caffeine
import org.springframework.cache.CacheManager
import org.springframework.cache.caffeine.CaffeineCacheManager
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock
import java.time.Duration

/** Caffeine en modo **asíncrono**: la condición para que `@Cacheable` funcione sobre funciones `suspend` (y `Mono`). */
@Configuration
class CacheConfig {
    @Bean
    fun cacheManager(): CacheManager = CaffeineCacheManager("accounts").apply {
        setAsyncCacheMode(true)
        setCaffeine(Caffeine.newBuilder().expireAfterWrite(Duration.ofSeconds(60)).maximumSize(1_000).recordStats())
    }

    @Bean
    fun clock(): Clock = Clock.systemUTC()
}
