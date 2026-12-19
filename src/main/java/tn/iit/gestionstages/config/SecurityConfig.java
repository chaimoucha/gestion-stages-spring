package tn.iit.gestionstages.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;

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
    SecurityFilterChain web(HttpSecurity http, UtilisateurConnecte utilisateur,
                            JournalSecurite journal) throws Exception {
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
            .logout(l -> l.logoutSuccessUrl("/login?logout").permitAll())
            // Accès refusé : on l'écrit dans le journal, puis page 403 (OWASP A09)
            .exceptionHandling(e -> e.accessDeniedHandler((req, res, ex) -> {
                journal.accesRefuse(req);
                res.sendError(403);
            }))
            // En-têtes de sécurité (OWASP A02)
            .headers(h -> h
                .contentSecurityPolicy(csp -> csp.policyDirectives(CSP))
                .frameOptions(f -> f.deny())
                .referrerPolicy(r -> r.policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)));
        return http.build();
    }

    /**
     * Content-Security-Policy : le navigateur n'exécute que les scripts de l'application
     * et du CDN jsDelivr (aucun script écrit dans les pages). Les styles en ligne restent
     * autorisés pour les barres de progression (style="width: …").
     */
    private static final String CSP = String.join("; ",
            "default-src 'self'",
            "script-src 'self' https://cdn.jsdelivr.net",
            "style-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net",
            "font-src 'self' https://cdn.jsdelivr.net",
            "img-src 'self' data:",
            "connect-src 'self'",
            "object-src 'none'",
            "base-uri 'self'",
            "form-action 'self'",
            "frame-ancestors 'none'");

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** TEMPORAIRE : comptes de démonstration. Chaima les remplacera par des comptes en base. */
    @Bean
    UserDetailsService utilisateurs(PasswordEncoder encoder, TentativesConnexion tentatives) {
        InMemoryUserDetailsManager comptes = new InMemoryUserDetailsManager(
            User.withUsername("admin@iit.tn").password(encoder.encode("Admin123!")).roles("ADMIN").build(),
            User.withUsername("mohamed.zayani@iit.tn").password(encoder.encode("Prof123!")).roles("ENSEIGNANT").build(),
            User.withUsername("sana.benali@iit.tn").password(encoder.encode("Prof123!")).roles("ENSEIGNANT").build(),
            User.withUsername("amira.trabelsi@iit.tn").password(encoder.encode("Etud123!")).roles("ETUDIANT").build(),
            User.withUsername("ahmed.masmoudi@iit.tn").password(encoder.encode("Etud123!")).roles("ETUDIANT").build());

        // Compte bloqué après 5 échecs : Spring refuse la connexion même avec le bon mot de passe (OWASP A07)
        return email -> {
            UserDetails compte = comptes.loadUserByUsername(email);
            return tentatives.estBloque(email)
                    ? User.withUserDetails(compte).accountLocked(true).build()
                    : compte;
        };
    }
}
