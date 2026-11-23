package kg.addtech.brokersclient.configuration.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Spring Security 6 configuration.
 *
 * <p>Migrated from {@code WebSecurityConfigurerAdapter} (removed in Security 6)
 * to the component-based model: a single {@link SecurityFilterChain} bean
 * configures the filter chain, and authentication is assembled from the
 * {@code AppUserDetailsService} + {@code PasswordEncoder} beans that Spring
 * picks up automatically to build a {@code DaoAuthenticationProvider}.</p>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/auth/**",
                                "/assets/**",
                                "/favicon.ico",
                                "/.well-known/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/auth/login")
                        .defaultSuccessUrl("/", true)
                        .failureHandler(authenticationFailureHandler())
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/auth/logout")
                        .logoutSuccessUrl("/auth/login")
                        .permitAll()
                )
                .rememberMe(rm -> rm
                        .tokenValiditySeconds(864000)
                        .key("gsin")
                )
                .csrf(csrf -> csrf.disable())
                // Enable CORS with the default filter — it wires in the
                // `corsConfigurationSource` @Bean below. Empty-lambda form
                // `cors -> {}` is the same thing, but Customizer.withDefaults()
                // signals intent more clearly.
                .cors(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        final CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowCredentials(true);
        // In Spring 6, setAllowedOrigins("*") is rejected when allowCredentials=true.
        // Use patterns instead, which permit the "*" wildcard together with credentials.
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(List.of("HEAD", "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Cache-Control", "Content-Type"));
        final UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        return (request, response, exception) -> {
            if (exception instanceof CredentialsExpiredException) {
                response.sendRedirect(String.format("/auth/update-password?email=%s", request.getParameter("username")));
            } else {
                response.sendRedirect("/auth/login?error=true");
            }
        };
    }

}
