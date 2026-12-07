package com.mygordienko.brennon.core.common.di;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.security.jackson.SecurityJacksonModules;
import org.springframework.session.config.SessionRepositoryCustomizer;
import org.springframework.session.data.redis.RedisSessionRepository;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

@Configuration
@ConditionalOnProperty(prefix = "brennon.session.redis", name = "enabled", havingValue = "true")
@EnableRedisHttpSession(redisNamespace = "spring:session:brennon")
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

    @Bean
    public SessionRepositoryCustomizer<RedisSessionRepository> redisSessionRepositoryCustomizer(
            @Value("${server.servlet.session.timeout:10m}") Duration sessionTimeout) {
        return repository -> repository.setDefaultMaxInactiveInterval(sessionTimeout);
    }
}
