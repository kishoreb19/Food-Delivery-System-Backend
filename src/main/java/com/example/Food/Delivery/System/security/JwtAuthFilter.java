package com.example.Food.Delivery.System.security;

import com.example.Food.Delivery.System.entity.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JWTUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;
    private final HandlerExceptionResolver handlerExceptionResolver;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            log.info("Incoming Request: {}", request.getRequestURI());

            final String authHeader = request.getHeader("Authorization");

            if(authHeader == null || !authHeader.startsWith("Bearer ")){
                log.info("Request header empty or doesn't start with 'Bearer ' ");
                filterChain.doFilter(request, response);
                return;
            }

            String token = authHeader.substring(7); // length of "Bearer "

//            if(!jwtUtil.isTokenValid(token)){
//                log.info("Token Invalid!");
//                filterChain.doFilter(request,response);
//                return;
//            }

            String email = jwtUtil.getEmailFromToken(token);

            UserDetails user = userDetailsService.loadUserByUsername(email);

            if(user!=null && SecurityContextHolder.getContext().getAuthentication() == null){
                Authentication authentication = new UsernamePasswordAuthenticationToken(user,null,user.getAuthorities());
                //Fill the Security Context Holder
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }

            filterChain.doFilter(request,response);
        }catch (Exception e){
            handlerExceptionResolver.resolveException(request,response,null,e);
        }
    }
}
