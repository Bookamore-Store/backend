package com.bookamore.backend.web;

import com.bookamore.backend.dto.error.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class InvalidQueryEncodingFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String invalidParameter = firstInvalidEncodedParameter(request.getQueryString());
        if (invalidParameter != null) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            objectMapper.writeValue(response.getWriter(), ErrorResponse.builder()
                    .timestamp(LocalDateTime.now())
                    .status(HttpStatus.BAD_REQUEST.value())
                    .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                    .message("Invalid URL encoding in " + invalidParameter)
                    .path(request.getRequestURI())
                    .build());
            return;
        }
        filterChain.doFilter(request, response);
    }

    private static String firstInvalidEncodedParameter(String queryString) {
        if (queryString == null || queryString.isEmpty()) {
            return null;
        }
        int from = 0;
        while (from <= queryString.length()) {
            int separator = queryString.indexOf('&', from);
            int end = separator < 0 ? queryString.length() : separator;
            String pair = queryString.substring(from, end);
            int equals = pair.indexOf('=');
            String name = equals < 0 ? pair : pair.substring(0, equals);
            String value = equals < 0 ? "" : pair.substring(equals + 1);
            if (hasInvalidPercentEncoding(name) || hasInvalidPercentEncoding(value)) {
                return name.isEmpty() ? "query string" : name;
            }
            if (separator < 0) {
                break;
            }
            from = separator + 1;
        }
        return null;
    }

    private static boolean hasInvalidPercentEncoding(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) != '%') {
                continue;
            }
            if (i + 2 >= value.length()
                    || !isHex(value.charAt(i + 1))
                    || !isHex(value.charAt(i + 2))) {
                return true;
            }
            i += 2;
        }
        return false;
    }

    private static boolean isHex(char character) {
        return character >= '0' && character <= '9'
                || character >= 'a' && character <= 'f'
                || character >= 'A' && character <= 'F';
    }
}
