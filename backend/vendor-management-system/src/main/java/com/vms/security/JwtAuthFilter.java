package com.vms.security;

import jakarta.servlet.FilterChain;
  import jakarta.servlet.ServletException;
  import jakarta.servlet.http.HttpServletRequest;
  import jakarta.servlet.http.HttpServletResponse;
  import lombok.RequiredArgsConstructor;
  import org.slf4j.Logger;
  import org.slf4j.LoggerFactory;
  import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
  import org.springframework.security.core.context.SecurityContextHolder;
  import org.springframework.security.core.userdetails.UserDetails;
  import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
  import org.springframework.stereotype.Component;
  import org.springframework.util.StringUtils;
  import org.springframework.web.filter.OncePerRequestFilter;

  import java.io.IOException;

  @Component
  @RequiredArgsConstructor
  public class JwtAuthFilter extends OncePerRequestFilter {

      private static final Logger logger = LoggerFactory.getLogger(JwtAuthFilter.class);

      private final JwtUtils jwtUtils;
      private final UserDetailsServiceImpl userDetailsService;

      @Override
      protected void doFilterInternal(
              HttpServletRequest request,
              HttpServletResponse response,
              FilterChain filterChain) throws ServletException, IOException {

          try {
              // Step 1: Extract JWT token from Authorization header
              String jwt = parseJwt(request);

              // Step 2: Validate token if present
              if (jwt != null && jwtUtils.validateJwtToken(jwt)) {

                  // Step 3: Get email from token
                  String email = jwtUtils.getEmailFromToken(jwt);

                  // Step 4: Load user from database
                  UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                  // Step 5: Create authentication object
                  UsernamePasswordAuthenticationToken authentication =
                      new UsernamePasswordAuthenticationToken(
                          userDetails, null, userDetails.getAuthorities()
                      );
                  authentication.setDetails(
                      new WebAuthenticationDetailsSource().buildDetails(request)
                  );

                  // Step 6: Set in Security Context (marks user as authenticated)
                  SecurityContextHolder.getContext().setAuthentication(authentication);
              }
          } catch (Exception e) {
              logger.error("Cannot set user authentication: {}", e.getMessage());
          }

          // Step 7: Continue to next filter or controller
          filterChain.doFilter(request, response);
      }

      // Helper: Extract token from "Authorization: Bearer <token>" header
      private String parseJwt(HttpServletRequest request) {
          String headerAuth = request.getHeader("Authorization");
          if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
              return headerAuth.substring(7); // Remove "Bearer " prefix
          }
          return null;
      }
  }
