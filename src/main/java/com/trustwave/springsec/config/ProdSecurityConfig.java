package com.trustwave.springsec.config;

import static org.springframework.security.config.Customizer.withDefaults;
import java.util.Collections;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.password.CompromisedPasswordChecker;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.password.HaveIBeenPwnedRestApiPasswordChecker;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import com.trustwave.springsec.exception.CustomAccessDeniedHandler;
import com.trustwave.springsec.exception.CustomBasicAuthenticationEntryPoint;
import com.trustwave.springsec.filter.AuthoritiesLoggingAfterFilter;
import com.trustwave.springsec.filter.AuthoritiesLoggingAtFilter;
import com.trustwave.springsec.filter.CsrfCookieFilter;
import com.trustwave.springsec.filter.RequestValidateBeforeFilter;

@Profile("prod")
@Configuration
public class ProdSecurityConfig {

  @Bean
  SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
    CsrfTokenRequestAttributeHandler requestHandler = new CsrfTokenRequestAttributeHandler();

    http.securityContext(contextConfig -> contextConfig.requireExplicitSave(false))
        .sessionManagement(smc -> smc.sessionCreationPolicy(SessionCreationPolicy.ALWAYS))
        .cors(corsConfig -> corsConfig.configurationSource((CorsConfigurationSource) request -> {

          CorsConfiguration config = new CorsConfiguration();
          config.setAllowedOrigins(Collections.singletonList("https://trustwave.com"));
          config.setAllowedHeaders(Collections.singletonList("*"));
          config.setAllowedMethods(Collections.singletonList("*"));
          config.setAllowCredentials(true);
          config.setMaxAge(3600L);
          return config;
        }))
        .csrf(csrfConfig -> csrfConfig.csrfTokenRequestHandler(requestHandler)
            .ignoringRequestMatchers("/contact", "/register")
            .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()))
        .redirectToHttps(hrc -> hrc.requestMatchers(AnyRequestMatcher.INSTANCE))
        .addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class)
        .addFilterBefore(new RequestValidateBeforeFilter(), BasicAuthenticationFilter.class)
        .addFilterAfter(new AuthoritiesLoggingAfterFilter(), BasicAuthenticationFilter.class)
        .addFilterAt(new AuthoritiesLoggingAtFilter(), BasicAuthenticationFilter.class)
        .authorizeHttpRequests(
            // (requests) -> requests.requestMatchers("/myAccount").hasAuthority("VIEWACCOUNT")
            // .requestMatchers("/myBalance").hasAnyAuthority("VIEWBALANCE", "VIEWACCOUNT")
            // .requestMatchers("/myCards").hasAuthority("VIEWCARDS").requestMatchers("/myLoans")
            // .hasAuthority("VIEWLOANS").requestMatchers("/user").authenticated()
            (requests) -> requests.requestMatchers("/myAccount").hasRole("USER")
                .requestMatchers("/myBalance").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/myCards").hasRole("USER").requestMatchers("/myLoans")
                .hasRole("USER").requestMatchers("/user").authenticated()
                .requestMatchers("/notices", "/contact", "/error", "/register", "/invalidSession")
                .permitAll());
    http.formLogin(withDefaults());
    http.httpBasic(hbc -> hbc.authenticationEntryPoint(new CustomBasicAuthenticationEntryPoint()));
    http.exceptionHandling(ehc -> ehc.accessDeniedHandler(new CustomAccessDeniedHandler()));
    return http.build();
  }

  @Bean
  PasswordEncoder passwordEncoder() {
    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
  }

  @Bean
  CompromisedPasswordChecker compromisedPasswordChecker() {
    return new HaveIBeenPwnedRestApiPasswordChecker();
  }
}
