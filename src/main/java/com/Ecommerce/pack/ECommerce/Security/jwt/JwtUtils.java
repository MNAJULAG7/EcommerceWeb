package com.Ecommerce.pack.ECommerce.Security.jwt;

import com.Ecommerce.pack.ECommerce.Security.service.UserDetailsImple;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {
    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    @Value("${spring.app.expirationTime}")
    private  int expirationTime;

    @Value("${spring.app.jwtSecret}")
    private  String jwtSecret;

    @Value("${spring.ecom.app.jwtCookie}")
    private  String jwtCookie;

    // Getting JWT from header
    public String getJwtFromHeader(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        logger.debug("Authorization header : {}", bearerToken);
        if (bearerToken != null && bearerToken.startsWith("Bearer "))
            return bearerToken.substring(7);
        return null;

    }

    // Getting JWT from cookie
    public String getJwtFromCookie(HttpServletRequest request)
    {
        Cookie cookie = WebUtils.getCookie(request,jwtCookie);
        if(cookie!=null)
        {
            return cookie.getValue();
        }
        else
            return null;

    }

    public ResponseCookie generateJwtCookie(UserDetailsImple userPrinciple){
        String jwt = generateTokenFromUsername(userPrinciple.getUsername());
        ResponseCookie cookie = ResponseCookie.from(jwtCookie,jwt)
                .maxAge(24*60*60)
                .httpOnly(false)
                .path("/")
                .build();
        return cookie;
    }

    // delete cookie for current authenticated person
    public ResponseCookie getCleanCookie()
    {
        ResponseCookie cookie = ResponseCookie.from(jwtCookie,null)
                .path("/")
                .maxAge(0)
                .build();
        return cookie;

    }

    // Generating Token from username
    public String generateTokenFromUsername(String username) {

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(new Date().getTime() + expirationTime))
                .signWith(key())
                .compact();
    }

    //  Getting user Name jwt token
    public String gettingUserNameFromJWT(String token)
    {
        return Jwts.parserBuilder()
                .setSigningKey(key())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    // generate the signing key
    public Key key()
    {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

    // validate the jwt token
    public boolean validateJwtToken(String authToken)
    {
        try
        {
            System.out.println("Validate");
            Jwts.parserBuilder()
                    .setSigningKey(key())
                    .build()
                    .parseClaimsJws(authToken);
            return true;
        }
        catch(MalformedJwtException e)
        {
            logger.error("Invalid JWT token : {}",e.getMessage());
        }
        catch(ExpiredJwtException e)
        {
            logger.error("Invalid JWT EXPIRED : {}",e.getMessage());
        }
        catch(UnsupportedJwtException e)
        {
            logger.error("Invalid JWT unsupported : {}",e.getMessage());
        }
        catch(IllegalArgumentException e)
        {
            logger.error("Jwt string claims are empty : {}",e.getMessage());
        }
        return false;

    }
}