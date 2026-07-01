package com.yoevent.common.tenant;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

public class TenantWebMvcConfig implements WebMvcConfigurer {

    private final TenantInterceptor tenantInterceptor;
    private final TenantQuotaEnforcer tenantQuotaEnforcer;

    public TenantWebMvcConfig(TenantInterceptor tenantInterceptor,
                              ObjectProvider<TenantQuotaEnforcer> tenantQuotaEnforcerProvider) {
        this.tenantInterceptor = tenantInterceptor;
        this.tenantQuotaEnforcer = tenantQuotaEnforcerProvider.getIfAvailable();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(tenantInterceptor);
        if (tenantQuotaEnforcer != null) {
            registry.addInterceptor(tenantQuotaEnforcer);
        }
    }
}
