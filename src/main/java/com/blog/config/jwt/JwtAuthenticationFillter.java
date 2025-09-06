package com.blog.config.jwt;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.blog.config.CustomUserDetailService;

import io.micrometer.common.util.StringUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFillter extends OncePerRequestFilter {

	private final JwtService jwtService;

	private final CustomUserDetailService customeUserDetailsService;

	public JwtAuthenticationFillter(JwtService jwtService, CustomUserDetailService customeUserDetailsService) {
		super();
		this.jwtService = jwtService;
		this.customeUserDetailsService = customeUserDetailsService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		
		String authHeader=request.getHeader("Authorization");
		String jwt;
		String userEmail;
		
		if(StringUtils.isEmpty(authHeader) || ! authHeader.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}
          
		jwt = authHeader.substring(7);
		userEmail = jwtService.extractUsername(jwt);
		if(StringUtils.isNotEmpty(userEmail) && SecurityContextHolder.getContext().getAuthentication() == null) {
		    UserDetails userDetails = customeUserDetailsService.loadUserByUsername(userEmail);

		    if (jwtService.isTokenValid(jwt, userDetails)) {
		        UsernamePasswordAuthenticationToken authToken =
		            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

		        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

		        SecurityContextHolder.getContext().setAuthentication(authToken);
		    }
		}
		
		filterChain.doFilter(request, response);


	}

}
