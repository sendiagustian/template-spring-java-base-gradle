package com.sendistudio.base.app.filters;

import java.io.IOException;
import java.util.Optional;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.sendistudio.base.app.utils.JwtTokenUtil;
import com.sendistudio.base.data.models.UserModel;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/*
 * Stateless JWT authentication: the principal is built from the token claims (sub, userId, role), without a
 * database lookup. An invalid or expired token leaves the context empty, so the request is rejected later
 * by the security chain unless the endpoint is public.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenUtil.AccessToken accessToken;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader(HEADER);
        if (header != null && !header.isBlank() && SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = header.startsWith(BEARER_PREFIX) ? header.substring(BEARER_PREFIX.length()) : header;
            accessToken.verify(token).flatMap(this::toUser).ifPresent(user -> {
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            });
        }

        filterChain.doFilter(request, response);
    }

    private Optional<UserModel> toUser(Claims claims) {
        String username = claims.getSubject();
        String userId = claims.get(JwtTokenUtil.AccessToken.USER_ID_CLAIM, String.class);
        if (username == null || userId == null) {
            return Optional.empty();
        }
        return Optional.of(new UserModel(userId, username,
                claims.get(JwtTokenUtil.AccessToken.ROLE_CLAIM, String.class)));
    }
}
