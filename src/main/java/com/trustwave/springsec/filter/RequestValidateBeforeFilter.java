package com.trustwave.springsec.filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class RequestValidateBeforeFilter implements Filter {

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest httpRequest = (HttpServletRequest) request;
    HttpServletResponse httpResponse = (HttpServletResponse) response;

    String authorizationHeader = httpRequest.getHeader(HttpHeaders.AUTHORIZATION);
    if (authorizationHeader != null) {
      authorizationHeader = authorizationHeader.trim();

      if (StringUtils.startsWithIgnoreCase(authorizationHeader, "Basic ")) {
        byte[] base64Credentials =
            authorizationHeader.substring(6).getBytes(StandardCharsets.UTF_8);
        byte[] decodedCredentials;

        try {
          decodedCredentials = Base64.getDecoder().decode(base64Credentials);
          String credentials = new String(decodedCredentials, StandardCharsets.UTF_8);
          int separatorIndex = credentials.indexOf(':');
          if (separatorIndex == -1) {
            httpResponse.sendError(HttpServletResponse.SC_BAD_REQUEST,
                "Invalid Basic authentication token");
            return;
          }
          String email = credentials.substring(0, separatorIndex);

          if (email.toLowerCase().contains("test")) {
            httpResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);;
            return;
          }
        } catch (IllegalArgumentException e) {
          httpResponse.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid Base64 encoding");
          return;
        }
      }
    }

    chain.doFilter(request, response);
  }

}
