package web.financialmanagement.core.web.config;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxViewResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import web.financialmanagement.core.web.interceptor.NotificacaoHeaderInterceptor;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final NotificacaoHeaderInterceptor notificacaoInterceptor;

    public WebMvcConfig(NotificacaoHeaderInterceptor notificacaoInterceptor) {
        this.notificacaoInterceptor = notificacaoInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(notificacaoInterceptor);
    }

    @Bean
    public HtmxViewResolver htmxViewResolver() {
        HtmxViewResolver resolver = new HtmxViewResolver();
        resolver.setOrder(Ordered.LOWEST_PRECEDENCE - 10);
        return resolver;
    }
}
