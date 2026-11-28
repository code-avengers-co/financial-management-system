package web.financialmanagement.core.security;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(configurer -> configurer
                        .requestMatchers("/favicon.ico", "/css/**", "/js/**", "/images/**", "/layout/**", "/components/**",
                                "/login-error", "/error")
                        .permitAll()
                        .requestMatchers("/categories/**", "/users/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/")
                        .successHandler(successHandler())
                        .failureForwardUrl("/login-error")
                        .permitAll())
                .logout(logout -> logout.logoutUrl("/logout")
                        .logoutSuccessHandler((request, response, authentication) -> {
                            if ("true".equals(request.getHeader("HX-Request"))) {
                                response.addHeader("HX-Trigger", "atualizarAuth");
                                String hxLocationPayload = "{\"path\":\"/\", \"target\":\"#main\", \"swap\":\"outerHTML\"}";
                                response.addHeader("HX-Location", hxLocationPayload);
                                response.setStatus(HttpServletResponse.SC_OK);
                            } else {
                                response.sendRedirect("/");
                            }
                        }).invalidateHttpSession(true).deleteCookies("JSESSIONID"))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.ALWAYS))
                .csrf((csrf) -> csrf
                        .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler()));
        return http.build();
    }

    private AuthenticationSuccessHandler successHandler() {
        return (request, response, authentication) -> {
            String targetUrl = "/";
            RequestCache requestCache = new HttpSessionRequestCache();
            SavedRequest savedRequest = requestCache.getRequest(request, response);
            if (savedRequest != null) {
                targetUrl = savedRequest.getRedirectUrl();
                requestCache.removeRequest(request, response);
            }
            if ("true".equals(request.getHeader("HX-Request"))) {
                String hxLocationPayload = String
                        .format("{\"path\":\"%s\", \"target\":\"#main\", \"swap\":\"outerHTML\"}", targetUrl);
                response.addHeader("HX-Location", hxLocationPayload);
                response.addHeader("HX-Trigger", "atualizarAuth");
                response.setStatus(HttpServletResponse.SC_OK);
            } else {
                response.sendRedirect(targetUrl);
            }
        };
    }

    @Bean
    public UserDetailsService userDetailsService(DataSource dataSource) {
        JdbcUserDetailsManager manager = new JdbcUserDetailsManager(dataSource);
        manager.setUsersByUsernameQuery("select email, hash_password, active from users where email = ?");
        manager.setAuthoritiesByUsernameQuery("select email, 'ROLE_' || role from users where email = ?");
        return manager;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        String idEnconder = "argon2";
        Map<String, PasswordEncoder> encoders = new HashMap<>();
        encoders.put("argon2", Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8());
        PasswordEncoder passwordEncoder = new DelegatingPasswordEncoder(idEnconder, encoders);
        return passwordEncoder;
    }
}

final class SpaCsrfTokenRequestHandler implements CsrfTokenRequestHandler {

    private final CsrfTokenRequestHandler xor = new XorCsrfTokenRequestAttributeHandler();

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       Supplier<CsrfToken> csrfToken) {
        this.xor.handle(request, response, csrfToken);
        CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (token != null) {
            response.setHeader(token.getHeaderName(), token.getToken());
        }
    }

    @Override
    public String resolveCsrfTokenValue(HttpServletRequest request, CsrfToken csrfToken) {
        return this.xor.resolveCsrfTokenValue(request, csrfToken);
    }
}
