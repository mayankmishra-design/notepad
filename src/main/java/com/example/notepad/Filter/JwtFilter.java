package com.example.notepad.Filter;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.notepad.TokenUtil;
import com.sun.net.httpserver.Filter.Chain;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {
	@Autowired
	private TokenUtil tokenUtil;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String header =request.getHeader("Authorization");
		if (header !=null && header.startsWith("Bearer"))
		{
			String token =header.substring(7);
			Claims claims=tokenUtil.validateToken(token);
			if(claims!=null) {
				String username=claims.getSubject();
				String role=(String) claims.get("role");
				List<GrantedAuthority> authorities=List.of(new SimpleGrantedAuthority("ROLE_"+role));
				//step 5: Create authentication object
				UsernamePasswordAuthenticationToken auth= new UsernamePasswordAuthenticationToken(username,null,authorities);
				//step 6: Set authentication in context
				SecurityContextHolder.getContext().setAuthentication(auth);
			}
		}
		//step 7:Set authentication in context
		filterChain.doFilter(request,response);
		
}}