package mx.ipn.com.security;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Autenticacion con JWT (Authorization: Bearer) y permisos por rol.
 * Las reglas por rol estan aqui; las reglas "solo lo suyo" estan en los controladores con @PreAuthorize.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final String ORGANIZADOR = "ORGANIZADOR";
    private static final String ALUMNO = "ALUMNO";

    private static final String[] SWAGGER_WHITELIST = {
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/v3/api-docs/**"
    };

    /** Rutas de la API accesibles sin sesion. */
    private static final RequestMatcher RUTAS_PUBLICAS_API = new OrRequestMatcher(
            publica(HttpMethod.POST, "/api/v1/auth/registro"),
            publica(HttpMethod.POST, "/api/v1/auth/login"),
            publica(HttpMethod.GET, "/api/v1/eventos/**"),
            publica(HttpMethod.GET, "/api/v1/categorias/**"),
            publica(HttpMethod.GET, "/api/v1/insignias/**"),
            publica(HttpMethod.GET, "/api/v1/resenas/evento/**"));

    private static RequestMatcher publica(HttpMethod metodo, String patron) {
        return PathPatternRequestMatcher.withDefaults().matcher(metodo, patron);
    }

    /**
     * Origenes permitidos para CORS. Por defecto solo Angular en local.
     * En desarrollo se puede usar app.cors.allowed-origins=* (se aplica como patron).
     */
    @Value("${app.cors.allowed-origins:http://localhost:4200}")
    private List<String> allowedOrigins;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityErrorHandlers errores,
                                                   JwtService jwtService) throws Exception {
        http
                // API REST stateless con token en el encabezado: CSRF no aplica
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt
                                .decoder(jwtService.getDecoder())
                                .jwtAuthenticationConverter(jwtAuthenticationConverter()))
                        .bearerTokenResolver(tokenIgnoradoEnRutasPublicas())
                        .authenticationEntryPoint(errores)
                        .accessDeniedHandler(errores))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(errores)
                        .accessDeniedHandler(errores))
                .authorizeHttpRequests(auth -> auth
                        // Publico
                        .requestMatchers(SWAGGER_WHITELIST).permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(RUTAS_PUBLICAS_API).permitAll()

                        // Solo organizador
                        .requestMatchers("/api/v1/eventos/**", "/api/v1/categorias/**", "/api/v1/insignias/**")
                            .hasRole(ORGANIZADOR)
                        .requestMatchers(HttpMethod.GET, "/api/v1/inscripciones/evento/**").hasRole(ORGANIZADOR)
                        .requestMatchers(HttpMethod.POST, "/api/v1/asistencias").hasRole(ORGANIZADOR)
                        .requestMatchers(HttpMethod.PUT, "/api/v1/asistencias/*/constancia").hasRole(ORGANIZADOR)
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/asistencias/*/constancia").hasRole(ORGANIZADOR)
                        .requestMatchers(HttpMethod.GET, "/api/v1/usuarios").hasRole(ORGANIZADOR)
                        .requestMatchers(HttpMethod.POST, "/api/v1/usuarios").hasRole(ORGANIZADOR)
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/usuarios/**").hasRole(ORGANIZADOR)
                        .requestMatchers("/api/v1/notificaciones/**").hasRole(ORGANIZADOR)

                        // Solo alumno (y solo para si mismo: el idUsuario se toma del token)
                        .requestMatchers(HttpMethod.POST, "/api/v1/resenas").hasRole(ALUMNO)

                        // Resto: cualquier usuario con sesion; "solo lo suyo" se valida con @PreAuthorize
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().authenticated());
        return http.build();
    }

    /**
     * En las rutas publicas el token se ignora: un token vencido guardado en el front no debe
     * romper paginas que no requieren sesion (p. ej. el listado de eventos).
     */
    private static BearerTokenResolver tokenIgnoradoEnRutasPublicas() {
        DefaultBearerTokenResolver resolver = new DefaultBearerTokenResolver();
        return request -> RUTAS_PUBLICAS_API.matches(request) ? null : resolver.resolve(request);
    }

    /** Convierte el claim "rol" del token en la autoridad ROLE_ALUMNO / ROLE_ORGANIZADOR. */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName(JwtService.CLAIM_ROL);
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);
        return converter;
    }

    @Bean
    public JwtDecoder jwtDecoder(JwtService jwtService) {
        return jwtService.getDecoder();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // allowedOriginPatterns admite "*" ademas de origenes exactos
        config.setAllowedOriginPatterns(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Location", "Content-Disposition"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
