package dev.raul.oskar.learning.kotlin.mvc

import org.springframework.cache.CacheManager
import org.springframework.cache.jcache.JCacheCacheManager
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.data.redis.cache.RedisCacheConfiguration
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.data.redis.connection.RedisConnectionFactory
import java.time.Clock
import javax.cache.Caching

const val LOCAL_CACHE = "localCacheManager"
const val REDIS_CACHE = "redisCacheManager"

/**
 * Dos cachés con dos dueños: EhCache (local a cada instancia, para las cuentas, con TTL corto y nivel off-heap) y
 * Valkey (compartida, para las tasas). Cada `@Cacheable` dice qué `cacheManager` usa.
 */
@Configuration
class CacheConfig {

    @Bean(LOCAL_CACHE)
    @Primary
    fun localCacheManager(): CacheManager {
        val provider = Caching.getCachingProvider("org.ehcache.jsr107.EhcacheCachingProvider")
        val manager = provider.getCacheManager(javaClass.getResource("/ehcache.xml")!!.toURI(), javaClass.classLoader)
        return JCacheCacheManager(manager)
    }

    @Bean(REDIS_CACHE)
    fun redisCacheManager(factory: RedisConnectionFactory, properties: BankProperties): CacheManager =
        RedisCacheManager.builder(factory)
            .cacheDefaults(RedisCacheConfiguration.defaultCacheConfig().entryTtl(properties.fx.cacheTtl))
            .build()

    @Bean
    fun clock(): Clock = Clock.systemUTC()
}
