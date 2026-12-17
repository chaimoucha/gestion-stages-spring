package tn.iit.gestionstages.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** API REST : TEMPORAIREMENT ouverte. Firas la protégera avec JWT. */
    @Bean
    @Order(1)
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/**")
            .authorizeHttpRequests(a -> a.anyRequest().permitAll())
            .csrf(c -> c.disable());
        return http.build();
    }

    /** Pages SSR (Eya). */
    @Bean
    @Order(2)
    SecurityFilterChain web(HttpSecurity http, UtilisateurConnecte utilisateur) throws Exception {
        http.authorizeHttpRequests(a -> a
                .requestMatchers("/login", "/css/**", "/js/**", "/error").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/enseignant/{id}/**").access((auth, ctx) -> new AuthorizationDecision(
                        utilisateur.estEnseignant(auth.get(), ctx.getVariables().get("id"))))
                .requestMatchers("/etudiant/{id}/**").access((auth, ctx) -> new AuthorizationDecision(
                        utilisateur.estEtudiant(auth.get(), ctx.getVariables().get("id"))))
                .anyRequest().authenticated())
            .formLogin(f -> f
                .loginPage("/login")
                .successHandler((req, res, auth) ->
                        res.sendRedirect(req.getContextPath() + utilisateur.accueilPour(auth)))
                .permitAll())
            .logout(l -> l.logoutSuccessUrl("/login?logout").permitAll());
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** TEMPORAIRE : comptes de démonstration. Chaima les remplacera par des comptes en base. */
    @Bean
    UserDetailsService utilisateurs(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
            User.withUsername("admin@iit.tn").password(encoder.encode("Admin123!")).roles("ADMIN").build(),
            User.withUsername("m.trabelsi@iit.tn").password(encoder.encode("Prof123!")).roles("ENSEIGNANT").build(),
            User.withUsername("l.mansouri@iit.tn").password(encoder.encode("Prof123!")).roles("ENSEIGNANT").build(),
            User.withUsername("sami@iit.tn").password(encoder.encode("Etud123!")).roles("ETUDIANT").build(),
            User.withUsername("ines@iit.tn").password(encoder.encode("Etud123!")).roles("ETUDIANT").build());
    }
}
