package com.yoevent.common.tenant;

import com.yoevent.common.security.SystemTokenProvider;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class TenantAutoConfiguration {

    @Bean
    public TenantInterceptor tenantInterceptor(org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        return new TenantInterceptor(jdbcTemplate);
    }

    @org.springframework.context.annotation.Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(org.springframework.data.redis.core.StringRedisTemplate.class)
    static class RedisQuotaConfiguration {
        @Bean
        public TenantQuotaEnforcer tenantQuotaInterceptor(org.springframework.data.redis.core.StringRedisTemplate redisTemplate) {
            return new TenantQuotaInterceptor(redisTemplate);
        }
    }

    @Bean
    @ConditionalOnClass(WebMvcConfigurer.class)
    public TenantWebMvcConfig tenantWebMvcConfig(TenantInterceptor tenantInterceptor,
                                                 ObjectProvider<TenantQuotaEnforcer> tenantQuotaEnforcerProvider) {
        return new TenantWebMvcConfig(tenantInterceptor, tenantQuotaEnforcerProvider);
    }

    @Bean
    @ConditionalOnClass(name = "jakarta.persistence.EntityManager")
    public TenantFilterAspect tenantFilterAspect() {
        return new TenantFilterAspect();
    }

    @Bean
    public SystemTokenProvider systemTokenProvider(
            @Value("${jwt.secret:defaultSecretKeyWithAtLeast256BitsLength1234567890}") String secret) {
        return new SystemTokenProvider(secret);
    }

    @Bean
    public HeaderPropagationInterceptor headerPropagationInterceptor(SystemTokenProvider systemTokenProvider) {
        return new HeaderPropagationInterceptor(systemTokenProvider);
    }

    @Bean
    public RestTemplateInterceptorPostProcessor restTemplateInterceptorPostProcessor(
            HeaderPropagationInterceptor headerPropagationInterceptor) {
        return new RestTemplateInterceptorPostProcessor(headerPropagationInterceptor);
    }

    @Bean
    @ConditionalOnClass(name = "org.springframework.kafka.annotation.KafkaListener")
    public TenantKafkaListenerAspect tenantKafkaListenerAspect() {
        return new TenantKafkaListenerAspect();
    }
}
