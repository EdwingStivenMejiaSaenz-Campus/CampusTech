package com.campustech.config;
import com.campustech.repository.UserAccountRepository;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfiguration {
    @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
    @Bean UserDetailsService userDetailsService(UserAccountRepository users){
        return email -> users.findByEmailIgnoreCase(email)
            .map(u -> User.withUsername(u.getEmail()).password(u.getPasswordHash())
                .authorities("ROLE_"+u.getRole().name()).disabled(!u.isActive()).build())
            .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas"));
    }
    @Bean SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/css/**", "/js/**", "/favicon.svg", "/error").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/gestion/**").hasAnyRole("LAB_MANAGER","ADMIN")
                .requestMatchers("/coordinacion/**").hasAnyRole("COORDINATOR","ADMIN")
                .requestMatchers("/reservas/**").hasAnyRole("STUDENT","TEACHER")
                .anyRequest().authenticated())
            .formLogin(login -> login.loginPage("/login").usernameParameter("email")
                .defaultSuccessUrl("/panel",true).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/?salida").permitAll())
            .exceptionHandling(e -> e.accessDeniedPage("/denegado"));
        return http.build();
    }
}
