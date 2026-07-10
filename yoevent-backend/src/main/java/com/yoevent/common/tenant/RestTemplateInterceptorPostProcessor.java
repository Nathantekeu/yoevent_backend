package com.yoevent.common.tenant;

import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

public class RestTemplateInterceptorPostProcessor implements BeanPostProcessor {

    private final HeaderPropagationInterceptor interceptor;

    public RestTemplateInterceptorPostProcessor(HeaderPropagationInterceptor interceptor) {
        this.interceptor = interceptor;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        if (bean instanceof RestTemplate restTemplate) {
            List<ClientHttpRequestInterceptor> interceptors = restTemplate.getInterceptors();
            if (interceptors == null) {
                interceptors = new ArrayList<>();
            } else {
                interceptors = new ArrayList<>(interceptors);
            }
            if (!interceptors.contains(interceptor)) {
                interceptors.add(interceptor);
                restTemplate.setInterceptors(interceptors);
            }
        }
        return bean;
    }
}
