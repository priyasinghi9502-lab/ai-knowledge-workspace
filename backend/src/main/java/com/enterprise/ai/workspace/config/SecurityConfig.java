package com.enterprise.ai.workspace.config;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
import java.util.List;
@Configuration public class SecurityConfig {
 @Bean PasswordEncoder encoder(){return new BCryptPasswordEncoder();}
 @Bean SecurityFilterChain chain(HttpSecurity http,JwtFilter jwt,@Value("${app.require-auth}") boolean auth)throws Exception{return http.csrf(c->c.disable()).cors(c->c.configurationSource(r->{var x=new CorsConfiguration();x.setAllowedOrigins(List.of("http://localhost:4200","http://localhost:3000","http://127.0.0.1:4200"));x.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));x.setAllowedHeaders(List.of("*"));return x;})).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).addFilterBefore(jwt,UsernamePasswordAuthenticationFilter.class).authorizeHttpRequests(a->{a.requestMatchers("/auth/**","/health","/swagger-ui/**","/v3/api-docs/**").permitAll();if(auth)a.requestMatchers("/admin/**").hasRole("ADMIN").anyRequest().authenticated();else a.anyRequest().permitAll();}).build();}
}