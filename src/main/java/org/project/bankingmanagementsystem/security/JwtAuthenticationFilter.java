package org.project.bankingmanagementsystem.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    //Constructor injection to use your brand new JwtUtil bean
    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException{

        String path  = request.getRequestURI();

        // 1. COMPLETELY BYPASS LOGINS AND REGISTRATIONS
      if (path.startsWith("/api/auth/")){
          filterChain.doFilter(request, response);
          return;
        }
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userName;

        // 2. Safely check for No "Bearer" with the space included
        if (authHeader == null || !authHeader.startsWith("Bearer")){
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Extract the token (skipping the 7 characters of "Bearer")
        jwt = authHeader.substring(7);
        userName = jwtUtil.extractUserName(jwt);

        // 4. If there's a valid username and the request isn't authenticated yet, check it
        if (userName != null && SecurityContextHolder.getContext().getAuthentication() ==  null){

            if (jwtUtil.validateToken(jwt, userName)) {
                // 1. Extract the role string from the token claims
                String role = jwtUtil.extractClaim(jwt, claims -> claims.get("role", String.class));

                // 2. Convert the role string into a GrantedAuthority object Spring understands
                java.util.List<org.springframework.security.core.GrantedAuthority> authorities =
                        java.util.Collections.singletonList(new org.springframework.security.core.authority
                                .SimpleGrantedAuthority(role));
                org.springframework.security.core.userdetails.User principalUser =
                        new org.springframework.security.core.userdetails.User(userName,"",authorities);

                // Token is authentic! Set up Spring Security authentication token
                // 3. Pass the authorities list as the 3rd argument instead of null!
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(principalUser, null,  authorities);
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                //Set the user as authenticated in the global context holder
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
            }
        // 5. Let the request continue its journey to the endpoint controller
        filterChain.doFilter(request, response);
        }
    }







