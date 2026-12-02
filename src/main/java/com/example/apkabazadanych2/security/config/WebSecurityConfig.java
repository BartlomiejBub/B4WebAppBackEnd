package com.example.apkabazadanych2.security.config;

import com.example.apkabazadanych2.user.UserRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DefaultAuthenticationEventPublisher;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.Customizer;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.bind.annotation.RequestMapping;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    private final BCryptPasswordEncoder bcryptPasswordEncoder;
    private final UserDetailsService userDetailsService;
    private final JwtFilter jwtFilter;


    public WebSecurityConfig(JwtFilter jwtFilter, BCryptPasswordEncoder bcryptPasswordEncoder, UserDetailsService userDetailsService, UserRepository userRepository) {
        this.bcryptPasswordEncoder = bcryptPasswordEncoder;
        this.userDetailsService = userDetailsService;
        this.jwtFilter = jwtFilter;
    }


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/api/v*/registration/**").permitAll()
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .requestMatchers("/api/v1/user/login/try").permitAll()

                        // admin only: managing all users (admin panel) - must be above the general "/user/**" rule,
                        // because the first matching rule wins. "/user/me/goals" still falls to authenticated() below
                        .requestMatchers(HttpMethod.GET, "/api/v1/user").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/user").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/user").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/user/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/user/*").hasRole("ADMIN")
                        // admin only: editing shared products/exercises (no owner check yet, frontend doesn't use it)
                        .requestMatchers(HttpMethod.PUT, "/api/v1/product", "/api/v1/exercise").hasRole("ADMIN")

                        .requestMatchers("/api/v*/user/**").authenticated()
                        .requestMatchers("/api/v*/product/**").authenticated()
                        .requestMatchers("/api/v1/productsByUser").authenticated()
                        .requestMatchers("/api/v1/productsByUser/add").authenticated()
                        .requestMatchers("/api/v1/productsByUser/**").authenticated()
                        .requestMatchers("/api/v1/productsCreatedByUsers/**").authenticated()
                        .requestMatchers("/api/v1/recipe/").authenticated()
                        .requestMatchers("/api/v1/recipe/**").authenticated()
                        .requestMatchers("/api/v1/recipesByUser/**").authenticated()

                        .anyRequest().authenticated()

                )
        ;

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider() {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(bcryptPasswordEncoder);

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

}