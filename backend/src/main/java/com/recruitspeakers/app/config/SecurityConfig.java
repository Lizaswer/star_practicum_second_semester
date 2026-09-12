package com.recruitspeakers.app.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.*;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.*;
@Configuration
public class SecurityConfig {
    @Value("${app.jwt.secret}") private String secret;
    @Value("${app.cors.allowed-origins:http://localhost:3000,http://localhost:5173}") private String origins;
    private SecretKeySpec key() {
        if(secret.getBytes(StandardCharsets.UTF_8).length<32)throw new IllegalArgumentException("JWT secret must contain at least 32 bytes");
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256");
    }
    @Bean public PasswordEncoder passwordEncoder() {return new BCryptPasswordEncoder();}
    @Bean public JwtEncoder jwtEncoder() {return NimbusJwtEncoder.withSecretKey(key()).algorithm(MacAlgorithm.HS256).build();}
    @Bean public JwtDecoder jwtDecoder() {
        var decoder=NimbusJwtDecoder.withSecretKey(key()).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("recruit-speakers"));return decoder;
    }
    @Bean public JwtAuthenticationConverter jwtAuthenticationConverter() {
        var c=new JwtAuthenticationConverter();c.setJwtGrantedAuthoritiesConverter(jwt->{String role=jwt.getClaimAsString("role");return role==null?List.of():List.of(new SimpleGrantedAuthority("ROLE_"+role.toUpperCase(Locale.ROOT)));});return c;
    }
    @Bean public UrlBasedCorsConfigurationSource corsConfigurationSource() {
        var c=new CorsConfiguration();c.setAllowedOrigins(Arrays.stream(origins.split(",")).map(String::trim).filter(s->!s.isBlank()).toList());
        c.setAllowedMethods(List.of("GET","POST","PATCH","DELETE","OPTIONS"));c.setAllowedHeaders(List.of("Authorization","Content-Type","Accept"));
        c.setExposedHeaders(List.of("Content-Disposition"));c.setMaxAge(3600L);
        var source=new UrlBasedCorsConfigurationSource();source.registerCorsConfiguration("/**",c);return source;
    }
    @Bean public SecurityFilterChain securityFilterChain(HttpSecurity http,JwtAuthenticationConverter converter) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable).cors(c->c.configurationSource(corsConfigurationSource()))
            .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a->a
                .requestMatchers(HttpMethod.POST,"/api/auth/login","/users","/api/nps").permitAll()
                .requestMatchers(HttpMethod.GET,"/health","/nps.html","/api/performances/by-token/*","/performances/by-token/*").permitAll()
                .requestMatchers("/api/verification-queue","/api/performances/*/verify","/api/matching/**","/api/matching").hasAnyRole("ADMIN","DEVREL")
                .requestMatchers(HttpMethod.PATCH,"/api/performances/**","/performances/**").hasAnyRole("ADMIN","DEVREL")
                // Регулярный коммуникатор — только ввод через бота, без доступа к аналитике/экспорту (см. ТЗ).
                .requestMatchers(HttpMethod.GET,"/api/dashboard/**","/api/export/**").hasAnyRole("ADMIN","DEVREL")
                .requestMatchers(HttpMethod.GET,"/users","/users/*").hasAnyRole("ADMIN","DEVREL","COMMUNICATOR")
                .requestMatchers(HttpMethod.POST,"/performances","/api/performances","/talks","/evaluations","/api/evaluations","/media","/api/media").hasAnyRole("ADMIN","DEVREL","COMMUNICATOR","SPEAKER")
                .requestMatchers(HttpMethod.POST,"/speakers","/api/speakers","/conferences","/api/events").hasAnyRole("ADMIN","DEVREL","COMMUNICATOR")
                .requestMatchers(HttpMethod.PATCH,"/speakers/*","/api/speakers/*").hasAnyRole("ADMIN","DEVREL")
                .requestMatchers("/speaker-topics","/speaker-topics/**","/api/speaker-topics","/api/speaker-topics/**").hasAnyRole("ADMIN","DEVREL","COMMUNICATOR")
                .requestMatchers(HttpMethod.DELETE,"/speakers/**","/api/speakers/**","/evaluations/**","/api/evaluations/**","/media/**","/api/media/**","/api/nps/**").hasAnyRole("ADMIN","DEVREL","COMMUNICATOR")
                .requestMatchers(HttpMethod.PATCH,"/talks/*/status").hasAnyRole("ADMIN","DEVREL","COMMUNICATOR")
                .requestMatchers(HttpMethod.GET,"/speakers","/speakers/**","/api/speakers","/api/speakers/**","/performances","/performances/**","/api/performances","/api/performances/**","/conferences","/conferences/**","/api/events","/api/events/**","/talks","/talks/**","/evaluations","/evaluations/**","/api/evaluations","/api/evaluations/**","/media","/media/**","/api/media","/api/media/**","/api/nps","/api/nps/**","/api/auth/me").authenticated()
                .anyRequest().denyAll())
            .oauth2ResourceServer(o->o.jwt(x->x.jwtAuthenticationConverter(converter)));
        return http.build();
    }
}