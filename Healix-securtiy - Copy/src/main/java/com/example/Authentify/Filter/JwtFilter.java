package com.example.Authentify.Filter;

import com.example.Authentify.Service.AppUserDetailService;
import com.example.Authentify.Util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@AllArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final AppUserDetailService appUserDetailService;
    private final JwtUtil jwtUtil;

    private static final List<String> PUBLIC_URLS= List.of(
            "/healix/v1.0/login",
            "/healix/v1.0/register",
            "/healix/v1.0/patient/login",
            "/healix/v1.0/patient/register",
            "/healix/v1.0/doctor/login",
            "/healix/v1.0/admin/login",
            "/healix/v1.0/admin/register",
            "/healix/v1.0/reset-otp",
            "/healix/v1.0/send-reset-password",
            "/healix/v1.0/send-verify-OTP",
            "/healix/v1.0/verify-OTP",
            "/healix/v1.0/logout",
            // Legacy (optional):
            "/healix/v1.0/send-reset-otp",
            "/healix/v1.0/reset-password",
            "/healix/v1.0/reset-OTP"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String path=request.getServletPath();
        
        // Debug logging
        System.out.println("JWT Filter - Request path: " + path);
        System.out.println("JWT Filter - Is public URL: " + PUBLIC_URLS.contains(path));

        if(PUBLIC_URLS.contains(path)){
            System.out.println("JWT Filter - Allowing public request: " + path);
            filterChain.doFilter(request,response);
            return;
        }

        String jwt=null;
        String email=null;

        //1. check the authorization header
        final String authorizationHeader=request.getHeader("Authorization");
        System.out.println("JWT Filter - Authorization header: " + authorizationHeader);
        if(authorizationHeader !=null && authorizationHeader.startsWith("Bearer ")){
            jwt=authorizationHeader.substring(7);
            System.out.println("JWT Filter - JWT extracted from header: " + jwt.substring(0, Math.min(20, jwt.length())) + "...");
        }

        //2. If not found in header, check cookies
        if (jwt==null){
            Cookie[] cookies= request.getCookies();
            System.out.println("JWT Filter - Cookies: " + (cookies != null ? cookies.length : "null"));
            if(cookies!=null){
                for(Cookie cookie: cookies){
                    System.out.println("JWT Filter - Cookie: " + cookie.getName() + " = " + cookie.getValue().substring(0, Math.min(20, cookie.getValue().length())) + "...");
                    if("jwt".equals(cookie.getName())){
                        jwt=cookie.getValue();
                        System.out.println("JWT Filter - JWT found in cookie: " + jwt.substring(0, Math.min(20, jwt.length())) + "...");
                        break;
                    }
                }
            }
        }

        //3. Validate the token and set the security context
        if(jwt!=null){
            System.out.println("JWT Filter - JWT token found: " + jwt.substring(0, Math.min(50, jwt.length())) + "...");
            try {
                email=jwtUtil.extractEmail(jwt);
                System.out.println("JWT Filter - Extracted email: " + email);
                if(email!=null && SecurityContextHolder.getContext().getAuthentication()==null){
                    UserDetails userDetails=appUserDetailService.loadUserByUsername(email);
                    System.out.println("JWT Filter - User details loaded: " + userDetails.getUsername());
                    if(jwtUtil.validateToken(jwt, userDetails)){
                        System.out.println("JWT Filter - Token is valid, setting authentication");
                        UsernamePasswordAuthenticationToken authenticationToken=
                                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                    } else {
                        System.out.println("JWT Filter - Token validation failed");
                    }
                }
            } catch (Exception e) {
                System.out.println("JWT Filter - Token validation failed: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.out.println("JWT Filter - No JWT token found");
        }

        //4. For protected endpoints, check if user is authenticated
        if(!PUBLIC_URLS.contains(path) && SecurityContextHolder.getContext().getAuthentication() == null) {
            System.out.println("JWT Filter - Blocking unauthenticated request to: " + path);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"authenticated\":false,\"message\": \"User is not authenticated\"}");
            return;
        }

        filterChain.doFilter(request,response);
    }
}
