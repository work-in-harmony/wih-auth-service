package com.elu.wihauthservice.config;

import com.elu.wihauthservice.service.AppUserDetailsService;
import com.elu.wihauthservice.util.JwtUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.time.Duration;

@Service
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    Logger LOGGER =  LoggerFactory.getLogger(OAuth2AuthenticationSuccessHandler.class);
    private final AppUserDetailsService appUserDetailsService;
    private JwtUtil jwtUtil;

    public OAuth2AuthenticationSuccessHandler(AppUserDetailsService appUserDetailsService, JwtUtil jwtUtil) {
        this.appUserDetailsService = appUserDetailsService;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");

        LOGGER.info( "THIS IS INSIDE THE OAUTH SUCCESS HANDLER " + "email: " + email + "oAuth2User: " + oAuth2User.toString());
        System.out.println("email: " + email + "oAuth2User: " + oAuth2User.toString());

        // Create a UserDetails-like object for JWT generation
        final UserDetails userDetails = appUserDetailsService
                .loadUserByUsername(email);

        String token = jwtUtil.generateToken(userDetails);



        Cookie cookie = new Cookie("jwt", token);
        cookie.setHttpOnly(true);
        cookie.setSecure(false); // set true in production (false for localhost)
        cookie.setPath("/");
        cookie.setMaxAge(24 * 60 * 60); // 1 day

        response.addCookie(cookie);



        String targetUrl = UriComponentsBuilder.fromUriString("http://localhost:5173/oauth2/redirect")
                .queryParam("token", token)
                .queryParam("email", email)
                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
