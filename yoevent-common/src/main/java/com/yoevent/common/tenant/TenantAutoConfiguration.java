package com.yoevent.common.tenant;

import com.yoevent.common.security.SystemTokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class TenantAutoConfiguration {

    @Bean
    public TenantInterceptor tenantInterceptor() {
        return new TenantInterceptor();
    }

    @Bean
    @ConditionalOnClass(WebMvcConfigurer.class)
    public TenantWebMvcConfig tenantWebMvcConfig(TenantInterceptor tenantInterceptor) {
        return new TenantWebMvcConfig(tenantInterceptor);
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
