package com.sbwork.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

/**
 * @author sbjw
 */
@Order(1)
@Configuration
public class CacheConfig {


//    @Resource
//    private RedisConfigHelper redisConfigHelper;

//    @Profile("webjar")
//    @Bean("redisProperties")
//    @ConfigurationProperties(prefix = "spring.redis")
//    public RedisProperties druidConfiguration() {
//        return new RedisProperties();
//    }
//
//    @Profile("webjar")
//    @Bean(CacheManagerFactory.DEFAULT_CACHE_MANAGER_NAME)
//    public PageQueryCacheManager defaultPageQueryCacheManager(RedisProperties redisProperties) {
//        JedisPool jedisPool = redisConfigHelper.convertToJedisPool(redisProperties);
//        return new PageQueryRedisCacheManager(jedisPool);
//    }
}
