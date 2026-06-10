package com.yoevent.common.tenant;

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
}
