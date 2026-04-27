package com.security.config;

import com.security.Service.CustomOAuth2UserService;
import com.security.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity()
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final CustomOAuth2UserService oAuth2UserService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;
    private final OAuth2LoginFailureHandler oAuth2LoginFailureHandler;

    @Bean
    public SecurityFilterChain securityFilterChain (HttpSecurity http) throws Exception{
        http.
                csrf(csrf -> csrf.ignoringRequestMatchers("/api/auth/**", "/api/console/**")).
                authorizeHttpRequests(auth -> auth.requestMatchers(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/oauth2/**",
                        "/login/**"
                ).permitAll().requestMatchers("/api/students/me").authenticated().
                        requestMatchers("/api/students",
                                "/api/students/**",
                                "/api/courses/create").
                        hasAnyRole("TEACHER", "ADMIN").
                        requestMatchers("/api/teachers/**",
                                "/api/admin/**",
                                "/api/users/**").hasRole("ADMIN").anyRequest().authenticated()).sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)).
                formLogin(form -> form.loginPage("/login").
                        loginProcessingUrl("/api/auth/form-login").
                        defaultSuccessUrl("/api/students/me").permitAll())//.
                //oauth2Login(oauth2 -> oauth2.loginPage("/login").
                        //authorizationEndpoint(auth ->
                                //auth.baseUri("/oauth2/authorization")).
                        //redirectionEndpoint(redirect->
                                //redirect.baseUri("/login/oauth2/code/*")).
                        //userInfoEndpoint(userInfo ->userInfo.userService(oAuth2UserService)).
                        //successHandler(oAuth2LoginSuccessHandler).
                        //failureHandler(oAuth2LoginFailureHandler)).authenticationProvider(authenticationProvider()).
                .addFilterBefore(jwtAuthenticationFilter, org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class).
                logout(logout -> logout.logoutUrl("/api/auth/logout").logoutSuccessUrl("/login").deleteCookies("JSESSIONID").permitAll());

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(){
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}

