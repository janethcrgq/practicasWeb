/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nubulamusicwebaplication.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import javax.crypto.SecretKey;

/**
 *
 * @author janethcristinagalvanquinonez
 */
public class JWTUtil {
    
    // Palabra secreta que solo conoce el servidor
    // Se usa para firmar y verificar los tokens
    // NUNCA se debe compartir ni poner en el código público
    private static final String SECRET = "mi_super_secreta_firma_jwt_1234567891011";
    
    // Convierte el texto SECRET en una llave criptográfica
    // que entiende la librería JWT
    private static final SecretKey KEY = Keys.hmacShaKeyFor(SECRET.getBytes());
    
    
    // MÉTODO 1 - Genera un token nuevo
    // Recibe el correo o nombre del usuario que inició sesión
    // Regresa un token en formato texto largo: eyJhbG...
    public static String generarToken(String usuario) {
        return Jwts.builder()
                // guarda quién es el usuario dentro del token
                .subject(usuario)
                
                // guarda la fecha y hora en que se creó el token
                .issuedAt(new Date())
                
                // el token expira en 1 hora
                // 1000 = 1 segundo en milisegundos
                // * 60 = 1 minuto
                // * 60 = 1 hora
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60))
                
                // firma el token con la llave secreta
                // esto evita que alguien lo falsifique
                .signWith(KEY)
                
                // convierte todo a texto y lo regresa
                .compact();
    }
    
    
    // MÉTODO 2 - Valida un token que llegó del cliente
    // Recibe el token que mandó el cliente
    // Si el token es válido → regresa el usuario que está dentro
    // Si el token es falso o expiró → lanza una excepción (error)
    public static String validarToken(String token) {
        return Jwts.parser()
                // le dice con qué llave debe verificar el token
                .verifyWith(KEY)
                .build()
                
                // verifica que la firma sea correcta
                .parseSignedClaims(token)
                
                // obtiene los datos que están dentro del token
                .getPayload()
                
                // regresa el usuario que se guardó al crear el token
                .getSubject();
    }
}