package com.ra.base_spring_boot.security;

import com.ra.base_spring_boot.model.constants.RoleName;
import com.ra.base_spring_boot.security.exception.AccessDenied;
import com.ra.base_spring_boot.security.exception.CustomOAuth2FailureHandler;
import com.ra.base_spring_boot.security.exception.JwtEntryPoint;
import com.ra.base_spring_boot.security.jwt.JwtProvider;
import com.ra.base_spring_boot.security.jwt.JwtTokenFilter;
import com.ra.base_spring_boot.security.principle.CustomOAuth2Service;
import com.ra.base_spring_boot.security.principle.CustomOAuth2User;
import com.ra.base_spring_boot.security.principle.MyUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig
{
    private final MyUserDetailsService userDetailsService;
    private final JwtEntryPoint jwtEntryPoint;
    private final AccessDenied accessDenied;
    private final JwtTokenFilter jwtTokenFilter;
    private final CustomOAuth2Service customOAuth2UserService;
    private final CustomOAuth2FailureHandler customOAuth2FailureHandler;
    private final JwtProvider jwtProvider;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception
    {
        return http
                .cors(cf -> cf.configurationSource(request ->
                {
                    CorsConfiguration config = new CorsConfiguration();
                    config.setAllowedOrigins(List.of("http://localhost:5173"));
                    config.setAllowedMethods(List.of("*"));
                    config.setAllowCredentials(true);
                    config.setAllowedHeaders(List.of("*"));
                    config.setExposedHeaders(List.of("*"));
                    return config;
                }))
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(
                        url -> url
                                // Swagger
                                .requestMatchers(
                                        "/swagger-ui/**",
                                        "/swagger-resources/**",
                                        "/v3/api-docs/**",
                                        "/webjars/**",
                                        "/oauth2/**",
                                        "/login/**",
                                        "/login/oauth2/**"
                                ).permitAll()



                                // Public endpoints (không require token)
                                .requestMatchers("/api/v1/auth/login", "/api/v1/auth/register", "/api/v1/auth/verify-otp",
                                        "/api/v1/auth/forgot-password", "/api/v1/auth/reset-password"
                                ).permitAll()

                                //Movie endpoints
                                .requestMatchers(HttpMethod.GET, "/api/v1/movies/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/v1/movies/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.PUT, "/api/v1/movies/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.DELETE, "/api/v1/movies/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.PATCH, "/api/v1/movies/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.GET, "/api/v1/movies/now-showing", "/api/v1/movies/coming-soon").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/v1/movies/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.PATCH, "/api/v1/movies/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.DELETE, "/api/v1/movies/**").hasAuthority(RoleName.ROLE_ADMIN.name())

                                // theater endpoints
                                .requestMatchers(HttpMethod.GET, "/api/v1/theaters/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/v1/theaters/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.PUT, "/api/v1/theaters/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.DELETE, "/api/v1/theaters/**").hasAuthority(RoleName.ROLE_ADMIN.name())

                                // Banner endpoints
                                .requestMatchers(HttpMethod.GET,"/api/v1/banners/**").hasAnyAuthority(RoleName.ROLE_ADMIN.name(), RoleName.ROLE_USER.name())
                                .requestMatchers(HttpMethod.POST,"/api/v1/banners/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.DELETE,"/api/v1/banners/**").hasAuthority(RoleName.ROLE_ADMIN.name())

                                // Booking endpoints
                                .requestMatchers(HttpMethod.GET, "/api/v1/bookings/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.POST, "/api/v1/bookings").hasAuthority(RoleName.ROLE_USER.name())
                                .requestMatchers(HttpMethod.POST, "/api/v1/bookings/{id}/confirm-payment").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.PUT, "/api/v1/bookings/**").hasAuthority(RoleName.ROLE_ADMIN.name())

                                // Discount endpoints
                                .requestMatchers(HttpMethod.GET,"/api/v1/discounts/{id}").hasAnyAuthority(RoleName.ROLE_ADMIN.name(), RoleName.ROLE_USER.name())
                                .requestMatchers(HttpMethod.GET, "/api/v1/discounts/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.POST, "/api/v1/discounts/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.PUT, "/api/v1/discounts/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.DELETE, "/api/v1/discounts/**").hasAuthority(RoleName.ROLE_ADMIN.name())

                                // Reward endpoints
                                .requestMatchers(HttpMethod.POST, "/api/v1/rewards/redeem").hasAuthority(RoleName.ROLE_USER.name())
                                .requestMatchers("/api/v1/rewards/**").hasAuthority(RoleName.ROLE_ADMIN.name())

                                // Genres endpoints
                                .requestMatchers(HttpMethod.GET, "/api/v1/genres/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/v1/genres/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.PUT, "/api/v1/genres/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.DELETE, "/api/v1/genres/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                // Screen endpoints
                                .requestMatchers(HttpMethod.GET, "/api/v1/screens/{screenId}").hasAnyAuthority(RoleName.ROLE_USER.name(), RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.GET, "/api/v1/screens/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.POST, "/api/v1/screens/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.PUT, "/api/v1/screens/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.DELETE, "/api/v1/screens/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                // Seat endpoints
                                .requestMatchers(HttpMethod.GET,"/api/v1/seats/screen/{screenId}").hasAuthority(RoleName.ROLE_USER.name())
                                .requestMatchers(HttpMethod.GET, "/api/v1/seats/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.GET, "/api/v1/seats/{id}").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.POST, "/api/v1/seats/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.PUT, "/api/v1/seats/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.DELETE, "/api/v1/seats/**").hasAuthority(RoleName.ROLE_ADMIN.name())

                                // Festival endpoints
                                .requestMatchers(HttpMethod.GET, "/api/v1/festivals/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/v1/festivals/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.PUT, "/api/v1/festivals/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.DELETE, "/api/v1/festivals/**").hasAuthority(RoleName.ROLE_ADMIN.name())

                                // News endpoints
                                .requestMatchers(HttpMethod.GET, "/api/v1/news/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/v1/news/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.PUT, "/api/v1/news/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.DELETE, "/api/v1/news/**").hasAuthority(RoleName.ROLE_ADMIN.name())

                                // Showtime endpoints
                                .requestMatchers(HttpMethod.GET, "/api/v1/showtimes/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/v1/showtimes/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                // payment provider endpoints
                                .requestMatchers("/api/v1/payment-providers/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                // report endpoints
                                .requestMatchers("/api/v1/reports/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                //statistics endpoints
                                .requestMatchers("/api/v1/statistics/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                // User endpoints
                                .requestMatchers(HttpMethod.GET, "/api/v1/users/me").hasAnyAuthority(RoleName.ROLE_USER.name(), RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.GET, "/api/v1/users/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.PATCH, "/api/v1/users/me").hasAnyAuthority( RoleName.ROLE_USER.name(), RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.PUT, "/api/v1/users/change-password").hasAnyAuthority(RoleName.ROLE_USER.name(), RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.PUT, "/api/v1/users/**").hasAuthority( RoleName.ROLE_ADMIN.name())

                                // ticket price endpoints
                                .requestMatchers(HttpMethod.POST, "/api/v1/ticket-prices/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.GET, "/api/v1/ticket-prices/{id}").permitAll()
                                .requestMatchers(HttpMethod.GET, "/api/v1/ticket-prices/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.PUT, "/api/v1/ticket-prices/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.DELETE, "/api/v1/ticket-prices/**").hasAuthority(RoleName.ROLE_ADMIN.name())

                                // theater endpoints
                                .requestMatchers(HttpMethod.GET, "/api/v1/theaters/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/v1/theaters/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.PUT, "/api/v1/theaters/**").hasAuthority(RoleName.ROLE_ADMIN.name())
                                .requestMatchers(HttpMethod.DELETE, "/api/v1/theaters/**").hasAuthority(RoleName.ROLE_ADMIN.name())

                )
                .oauth2Login(oauth2 -> oauth2

                        .userInfoEndpoint(userInfo -> userInfo.oidcUserService(customOAuth2UserService))
                        .failureHandler(customOAuth2FailureHandler)
                        .successHandler((request, response, authentication) -> {
                            CustomOAuth2User oAuth2User = (CustomOAuth2User) authentication.getPrincipal();
                            String token = jwtProvider.generateToken(oAuth2User.getUser().getEmail());

                            response.setContentType("application/json");
                            response.getWriter().write("{\"token\": \"" + token + "\" \n \"type: \"  Bearer\"} }");

                        }))
                .authenticationProvider(authenticationProvider())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(
                        exception -> exception
                                .authenticationEntryPoint(jwtEntryPoint)
                                .accessDeniedHandler(accessDenied)
                )
                .addFilterAfter(jwtTokenFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider()
    {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setPasswordEncoder(passwordEncoder());
        provider.setUserDetailsService(userDetailsService);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration auth) throws Exception
    {
        return auth.getAuthenticationManager();
    }
}
