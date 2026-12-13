package app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import app.mapper.UserMapper;
import app.model.Role;
import app.repository.UserRepository;
import app.security.AppUserDetails;
import app.security.LoginValidationFilter;
import app.util.Hash;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Validator;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            AuthenticationSuccessHandler successHandler, Validator validator,
            @Value("${app.security.remember-me-key}") String rememberMeKey) throws Exception {
        http
                .addFilterBefore(new LoginValidationFilter(validator),
                        UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/register", "/admin/register",
                                "/verify-email", "/verify-email/resend",
                                "/forgot-password", "/reset-password").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**",
                                "/favicon.ico", "/error").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler(successHandler)
                        .failureUrl("/login?error")
                        .permitAll())
                .rememberMe(remember -> remember
                        .key(rememberMeKey)
                        .rememberMeParameter("remember-me")
                        .tokenValiditySeconds(14 * 24 * 60 * 60))
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID", "remember-me"));
        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return (request, response, authentication) -> {
            AppUserDetails user = (AppUserDetails) authentication.getPrincipal();

            HttpSession session = request.getSession();
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole().name());
            session.setAttribute("avatarUrl", user.getAvatarUrl());

            String target = user.getRole() == Role.ADMIN ? "/admin" : "/home";
            response.sendRedirect(request.getContextPath() + target);
        };
    }

    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository, UserMapper userMapper) {
        return username -> userRepository.findByUsername(username)
                .map(userMapper::toUserDetails)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid username or password."));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                return Hash.hashPassword(rawPassword.toString());
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                return Hash.checkPassword(rawPassword.toString(), encodedPassword);
            }
        };
    }
}
