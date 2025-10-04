package com.aegisq.security.config;

import com.aegisq.security.service.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final CustomUserDetailsService userDetailsService;
    private static final String TOKEN_QUERY_PARAM = "token";

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");

        String jwt = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7).trim();
            log.debug("Found Authorization Bearer header for request {}", request.getRequestURI());
        } else {
            // Dev fallback: check X-Auth-Token header or token query parameter
            String alt = request.getHeader("X-Auth-Token");
            if (alt != null && !alt.isBlank()) {
                jwt = alt.trim();
                log.debug("Found X-Auth-Token header for request {}", request.getRequestURI());
            } else if (request.getParameter(TOKEN_QUERY_PARAM) != null && !request.getParameter(TOKEN_QUERY_PARAM).isBlank()) {
                jwt = request.getParameter(TOKEN_QUERY_PARAM).trim();
                log.debug("Found token query parameter for request {}", request.getRequestURI());
            } else {
                log.debug("No Authorization header or alternate token for request {}", request.getRequestURI());
            }
        }

        if (jwt == null || jwt.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        // Handle the case where the token itself includes a leading Bearer (user pasted full "Bearer <token>" into Bearer field)
        while (jwt.startsWith("Bearer ")) {
            jwt = jwt.substring(7).trim();
            log.debug("Stripped nested 'Bearer ' prefix from token for request {}", request.getRequestURI());
        }

        // Log masked token start for debug (do not log full token)
        String masked = jwt.length() > 10 ? jwt.substring(0, 6) + "..." + jwt.substring(jwt.length() - 4) : "***";
        log.debug("Token (masked) used for request {}: {}", request.getRequestURI(), masked);

        try {
            final String userEmail = jwtUtils.extractUsername(jwt);
            log.debug("Extracted username from token: {} for request {}", userEmail, request.getRequestURI());

            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails;
                try {
                    userDetails = userDetailsService.loadUserByUsername(userEmail);
                } catch (Exception e) {
                    log.warn("Failed to load user details for {}: {}", userEmail, e.getMessage());
                    filterChain.doFilter(request, response);
                    return;
                }

                boolean valid = jwtUtils.validateToken(jwt);
                log.debug("Token validation result for user {}: {}", userEmail, valid);

                if (valid) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.info("Set SecurityContext for user {} on request {}", userEmail, request.getRequestURI());
                } else {
                    log.warn("Invalid JWT token for user {} on request {}", userEmail, request.getRequestURI());
                }
            }
        } catch (Exception ex) {
            log.error("Exception while processing JWT token for request {}: {}", request.getRequestURI(), ex.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}
