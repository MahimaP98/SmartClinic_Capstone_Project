package com.smartclinic.apigateway.filter;

import com.smartclinic.apigateway.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.GenericFilterBean;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.Set;

public class JwtFilter extends GenericFilterBean {

    private static final String PUBLIC_PREFIX = "/api/auth/";   // register and login
    private static final String USER_ID = "User-Id";
    private static final String USER_ROLE = "User-Role";

    private final JwtUtil jwtUtil;

    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String path = request.getRequestURI();
        String method = request.getMethod();

        // Login/register are open. Browser pre-flight (OPTIONS) requests carry no token.
        if (path.startsWith(PUBLIC_PREFIX) || "OPTIONS".equalsIgnoreCase(method)) {
            chain.doFilter(req, res);
            return;
        }

        // 1. Is there a token?
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            reject(response, HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid Authorization header");
            return;
        }

        // 2. Is the token valid?
        Claims claims;
        try {
            claims = jwtUtil.validate(header.substring(7));
        } catch (JwtException | IllegalArgumentException e) {
            reject(response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token");
            return;
        }
        String userId = claims.get("userId", String.class);
        String role = claims.get("role", String.class);
        if (userId == null || role == null) {
            reject(response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
            return;
        }

        // 3. Is this role allowed on this path?
        if (!isAllowed(method, path, role)) {
            reject(response, HttpServletResponse.SC_FORBIDDEN, "Role " + role + " is not allowed here");
            return;
        }

        // 4. Pass the request on with the user id and role taken from the token
        chain.doFilter(new AuthenticatedRequest(request, userId, role), res);
    }

    // Role rules (RBAC). Anything not listed is open to every logged-in user,
    // and the service itself checks the finer rules (for example "own profile only").
    private boolean isAllowed(String method, String path, String role) {
        boolean read = "GET".equalsIgnoreCase(method);

        if (path.equals("/api/doctors/me"))        return role.equals("DOCTOR");
        if (path.equals("/api/patients/me"))       return role.equals("PATIENT");
        if (path.startsWith("/api/schedule"))      return read || role.equals("DOCTOR") || role.equals("STAFF");
        if (path.startsWith("/api/clinical"))      return role.equals("DOCTOR") || role.equals("STAFF");
        if (path.startsWith("/api/prescriptions")) return read || role.equals("DOCTOR");
        if (path.startsWith("/api/briefing"))      return role.equals("DOCTOR");
        if (path.startsWith("/api/reports"))       return role.equals("STAFF");
        return true;
    }

    private void reject(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }

    // Wraps the request so the two headers always come from the token.
    // A client cannot fake them, because any value it sends is ignored.
    private static class AuthenticatedRequest extends HttpServletRequestWrapper {

        private final String userId;
        private final String role;

        AuthenticatedRequest(HttpServletRequest request, String userId, String role) {
            super(request);
            this.userId = userId;
            this.role = role;
        }

        @Override
        public String getHeader(String name) {
            if (USER_ID.equalsIgnoreCase(name)) return userId;
            if (USER_ROLE.equalsIgnoreCase(name)) return role;
            return super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaders(String name) {
            if (USER_ID.equalsIgnoreCase(name) || USER_ROLE.equalsIgnoreCase(name)) {
                return Collections.enumeration(Collections.singletonList(getHeader(name)));
            }
            return super.getHeaders(name);
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            Set<String> names = new LinkedHashSet<>(Collections.list(super.getHeaderNames()));
            names.removeIf(n -> USER_ID.equalsIgnoreCase(n) || USER_ROLE.equalsIgnoreCase(n));
            names.add(USER_ID);
            names.add(USER_ROLE);
            return Collections.enumeration(names);
        }
    }
}
