package br.edu.espm.seguranca;
import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import static org.springframework.security.config.Customizer.withDefaults;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean JdbcUserDetailsManager jdbcUsers(DataSource dataSource){return new JdbcUserDetailsManager(dataSource);}
 @Bean AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception{return configuration.getAuthenticationManager();}
 @Bean SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
  return http.csrf(csrf->csrf.disable()) // somente demonstração REST sem cookie de sessão
   .sessionManagement(sm->sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(req->req
    .requestMatchers(HttpMethod.POST,"/login").permitAll()
    .requestMatchers(HttpMethod.PUT,"/trocarsenha/*").permitAll()
    .requestMatchers("/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**","/actuator/health","/actuator/prometheus").permitAll()
    .requestMatchers(HttpMethod.PUT,"/unlock/*").hasRole("ADMIN")
    .requestMatchers(HttpMethod.POST,"/").hasRole("MANUTENCAO")
    .requestMatchers(HttpMethod.GET,"/").hasRole("MANUTENCAO")
    .anyRequest().denyAll())
   .httpBasic(withDefaults())
   .build();
 }
}
