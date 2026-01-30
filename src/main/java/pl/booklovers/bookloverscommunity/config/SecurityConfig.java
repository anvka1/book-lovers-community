package pl.booklovers.bookloverscommunity.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import pl.booklovers.bookloverscommunity.service.UserDetailsServiceImpl;

@EnableMethodSecurity
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;

    public SecurityConfig(UserDetailsServiceImpl userDetailsService) {
        this.userDetailsService = userDetailsService;
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth
                        // PUBLICZNE
                        .requestMatchers(
                                "/",
                                "/books",
                                "/books/**",
                                "/auth/login",
                                "/auth/register",
                                "/css/**",
                                "/js/**",
                                "/images/**"
                        ).permitAll()

                        // ADMIN PANEL
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // WYMAGAJĄ LOGOWANIA
                        .requestMatchers(
                                "/profile/**",
                                "/shelves/**",
                                "/userbook/**",
                                "/stats/**",
                                "/reviews/**"
                        ).authenticated()

                        .anyRequest().authenticated()
                )

                .userDetailsService(userDetailsService)


                .formLogin(login -> login
                        .loginPage("/auth/login")            // GET -> strona logowania
                        .loginProcessingUrl("/auth/login")   // POST -> przetwarzanie logowania
                        .defaultSuccessUrl("/", false)       // Po udanym logowaniu idzie na /
                        .failureUrl("/auth/login?error=true")// Jeśli błąd -> ?error
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/auth/logout")
                        .logoutSuccessUrl("/")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
