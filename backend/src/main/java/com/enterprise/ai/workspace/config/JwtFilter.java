package com.enterprise.ai.workspace.config;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import jakarta.servlet.*;import jakarta.servlet.http.*;import java.io.IOException;import java.util.*;import javax.crypto.SecretKey;
import io.jsonwebtoken.*;import io.jsonwebtoken.security.Keys;
import com.enterprise.ai.workspace.entity.User;
import com.enterprise.ai.workspace.repository.UserRepository;
@Component public class JwtFilter extends OncePerRequestFilter {
 private final SecretKey key;private final UserRepository users;
 public JwtFilter(@Value("${app.jwt-secret}") String secret,UserRepository users){this.users=users;key=secret.isBlank()?Jwts.SIG.HS256.key().build():Keys.hmacShaKeyFor(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8));}
 public String issue(User u){return Jwts.builder().subject(u.getEmail()).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+900000)).signWith(key).compact();}
 protected void doFilterInternal(HttpServletRequest r,HttpServletResponse s,FilterChain c)throws ServletException,IOException{String h=r.getHeader("Authorization");if(h!=null&&h.startsWith("Bearer "))try{String email=Jwts.parser().verifyWith(key).build().parseSignedClaims(h.substring(7)).getPayload().getSubject();users.findByEmail(email).filter(User::isActive).ifPresent(u->SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(email,null,List.of(new SimpleGrantedAuthority(u.getRole().name())))));}catch(JwtException|IllegalArgumentException e){s.sendError(401,"Invalid token");return;}c.doFilter(r,s);}
}