package com.Notes.notes_app.security.jwt;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;


@Component
public class JwtUtils {

   @Value("${spring.app.jwt.secret}")
    private String jwtSecret;
   @Value("${spring.app.jwt.expirationTime}")
    private int jwtExpiration;
public static final Logger logger= LoggerFactory.getLogger(JwtUtils.class);
    //get jwt from jwt header
   public String getJwtFromHeader(HttpServletRequest request){
       String bearerToken=request.getHeader("Authorization");
       logger.debug("Authorization Header: {}", bearerToken);
       if(bearerToken!=null && bearerToken.startsWith("Bearer")){
           return bearerToken.substring(7);
       }
       return null;
   }
    //get username from jwt
    public String getUsername(String token){
       return Jwts
               .parser()
               .verifyWith((SecretKey) key())
               .build().parseSignedClaims(token)
               .getPayload()
               .getSubject();
    }
    // creating key function
    public Key key(){
       return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }
    //create token from username
    public String generateTokenFromUsername(UserDetails userDetails){
       String username=userDetails.getUsername();
       return Jwts.builder()
               .subject(username)
               .issuedAt(new Date())
               .expiration(new Date(new Date().getTime()+jwtExpiration))
               .signWith(key())
               .compact();

    }
    //validate token
    public boolean validateToken(String authToken){
       try{

           Jwts.parser()
                   .verifyWith((SecretKey) key())
                   .build()
                   .parseSignedClaims(authToken);
           System.out.println("validate");
           return true;
       }
       catch (MalformedJwtException e) {
           System.out.println("Invalid JWT token: {}"+ e.getMessage());
           logger.error("Invalid JWT token: {}", e.getMessage());
       } catch (ExpiredJwtException e) {
           System.out.println("JWT token is expired: {}"+ e.getMessage());
           logger.error("JWT token is expired: {}", e.getMessage());
       } catch (UnsupportedJwtException e) {
           System.out.println("JWT token is unsupported: {}"+ e.getMessage());
           logger.error("JWT token is unsupported: {}", e.getMessage());
       } catch (IllegalArgumentException e) {
           System.out.println("JWT claims string is empty: {}"+ e.getMessage());
           logger.error("JWT claims string is empty: {}", e.getMessage());
       }
        return false;
    }
}
