package com.trustwave.springsec.config;

import static org.springframework.security.config.Customizer.withDefaults;
import java.util.Arrays;
import java.util.Collections;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.password.CompromisedPasswordChecker;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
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
import com.trustwave.springsec.filter.JWTTokenGeneratorFilter;
import com.trustwave.springsec.filter.JWTTokenValidatorFilter;
import com.trustwave.springsec.filter.RequestValidateBeforeFilter;

@Profile("prod")
@Configuration
public class ProdSecurityConfig {

  @Bean
  SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
    CsrfTokenRequestAttributeHandler requestHandler = new CsrfTokenRequestAttributeHandler();

    http.sessionManagement(smc -> smc.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .cors(corsConfig -> corsConfig.configurationSource((CorsConfigurationSource) request -> {

          CorsConfiguration config = new CorsConfiguration();
          config.setAllowedOrigins(Collections.singletonList("https://trustwave.com"));
          config.setAllowedHeaders(Collections.singletonList("*"));
          config.setAllowedMethods(Collections.singletonList("*"));
          config.setExposedHeaders(Arrays.asList("Authorization"));
          config.setAllowCredentials(true);
          config.setMaxAge(3600L);
          return config;
        }))
        .csrf(csrfConfig -> csrfConfig.csrfTokenRequestHandler(requestHandler)
            .ignoringRequestMatchers("/contact", "/register", "/apiLogin")
            .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()))
        .redirectToHttps(hrc -> hrc.requestMatchers(AnyRequestMatcher.INSTANCE))
        .addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class)
        .addFilterBefore(new RequestValidateBeforeFilter(), BasicAuthenticationFilter.class)
        .addFilterAfter(new AuthoritiesLoggingAfterFilter(), BasicAuthenticationFilter.class)
        .addFilterAt(new AuthoritiesLoggingAtFilter(), BasicAuthenticationFilter.class)
        .addFilterAfter(new JWTTokenGeneratorFilter(), BasicAuthenticationFilter.class)
        .addFilterBefore(new JWTTokenValidatorFilter(), BasicAuthenticationFilter.class)
        .authorizeHttpRequests((requests) -> requests.requestMatchers("/myAccount").hasRole("USER")
            .requestMatchers("/myBalance").hasAnyRole("USER", "ADMIN").requestMatchers("/myCards")
            .hasRole("USER").requestMatchers("/myLoans").authenticated().requestMatchers("/user")
            .authenticated().requestMatchers("/notices", "/contact", "/error", "/register",
                "/invalidSession", "/apiLogin")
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

  @Bean
  AuthenticationManager authenticationManager(UserDetailsService userDetailsService,
      PasswordEncoder passwordEncoder) {
    TrustWaveUsernamePwdAuthenticationProvider authProvider =
        new TrustWaveUsernamePwdAuthenticationProvider(userDetailsService, passwordEncoder);
    ProviderManager providerManager = new ProviderManager(authProvider);
    providerManager.setEraseCredentialsAfterAuthentication(false);

    return providerManager;
  }
}
