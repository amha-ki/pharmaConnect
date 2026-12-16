package com.pharmacaconnect.security;

import com.pharmacaconnect.entity.UserEntity;
import com.pharmacaconnect.entity.AccountStatus;
import com.pharmacaconnect.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class SessionAuthenticationFilter extends OncePerRequestFilter {
    private static final String SESSION_USER_ID = "USER_ID";
    private final UserRepository users;

    public SessionAuthenticationFilter(UserRepository users) {
        this.users = users;
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {
        var session = request.getSession(false);
        Object sessionUserId = session == null ? null : session.getAttribute(SESSION_USER_ID);
        if (sessionUserId instanceof Long userId
            && SecurityContextHolder.getContext().getAuthentication() == null) {
            users.findById(userId)
                .filter(this::canAuthenticate)
                .ifPresent(user -> authenticate(request, user));
        }
        filterChain.doFilter(request, response);
    }

    private boolean canAuthenticate(UserEntity user) {
        return user.getStatus() == AccountStatus.ACTIVE
            || user.getStatus() == AccountStatus.PENDING;
    }

    private void authenticate(HttpServletRequest request, UserEntity user) {
        var authority = new SimpleGrantedAuthority("ROLE_" + user.getRole().name());
        var authentication = new UsernamePasswordAuthenticationToken(
            user.getEmail(),
            null,
            List.of(authority)
        );
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
