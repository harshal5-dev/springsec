package com.trustwave.springsec.filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import org.springframework.core.env.Environment;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import com.trustwave.springsec.constants.ApplicationConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JWTTokenValidatorFilter extends OncePerRequestFilter {

  @Override
  protected void doFilterInternal(@NonNull HttpServletRequest request,
      @NonNull HttpServletResponse response, @NonNull FilterChain filterChain)
      throws ServletException, IOException {

    String jwt = request.getHeader(ApplicationConstants.JWT_HEADER);

    if (jwt != null && !jwt.isEmpty()) {

      try {
        Environment env = getEnvironment();

        if (env != null) {
          String jwtSecret = env.getProperty(ApplicationConstants.JWT_SECRET,
              ApplicationConstants.JWT_SECRET_DEFAULT_VALUE);
          SecretKey secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
          Claims claims =
              Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(jwt).getPayload();

          String username = String.valueOf(claims.get("username"));
          String authorities = String.valueOf(claims.get("authorities"));

          Authentication authentication = new UsernamePasswordAuthenticationToken(username, null,
              AuthorityUtils.commaSeparatedStringToAuthorityList(authorities));

          SecurityContextHolder.getContext().setAuthentication(authentication);
        }
      } catch (Exception e) {
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT token");
        return;
      }
    }

    filterChain.doFilter(request, response);
  }

  @Override
  protected boolean shouldNotFilter(@NonNull HttpServletRequest request) throws ServletException {
    return request.getServletPath().equals("/user");
  }

}
