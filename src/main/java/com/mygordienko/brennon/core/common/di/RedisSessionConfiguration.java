package com.mygordienko.brennon.core.common.di;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.security.jackson.SecurityJacksonModules;

@Configuration
public class RedisSessionConfiguration {

    /**
     * NOTE: session entries are stored as JSON, so serialization needs the Spring Security type
     * metadata/mixins (SecurityContext, granted authorities). The validator is restricted to Spring
     * Security types, which means every other session attribute must be explicitly allowlisted.
     */
    @Bean
    public RedisSerializer<Object> springSessionDefaultRedisSerializer() {
        return GenericJacksonJsonRedisSerializer.builder()
                .customize(mapperBuilder -> mapperBuilder.addModules(
                        SecurityJacksonModules.getModules(RedisSessionConfiguration.class.getClassLoader())))
                .build();
    }
}
