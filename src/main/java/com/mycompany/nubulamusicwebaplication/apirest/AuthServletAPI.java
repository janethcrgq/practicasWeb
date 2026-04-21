/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.mycompany.nubulamusicwebaplication.apirest;

import com.mycompany.nubulamusicwebaplication.dto.ResponseMessageDTO;
import com.mycompany.nubulamusicwebaplication.dto.UsuarioAuthDTO;
import com.mycompany.nubulamusicwebaplication.model.Usuario;
import com.mycompany.nubulamusicwebaplication.service.IUsuarioService;
import com.mycompany.nubulamusicwebaplication.service.UsuarioService;
import com.mycompany.nubulamusicwebaplication.util.JWTUtil;
import com.mycompany.nubulamusicwebaplication.util.JsonMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;


/**
 *
 * @author janethcristinagalvanquinonez
 */
@WebServlet(name = "AuthServletAPI", urlPatterns = {"/api/auth/*"})
public class AuthServletAPI extends HttpServlet {
    
    private IUsuarioService usuarioService= new UsuarioService();


    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        UsuarioAuthDTO req= JsonMapper.mapper
                .readValue(request.getInputStream(), UsuarioAuthDTO.class);
        
        Usuario usuario= usuarioService.autenticar(req.getCorreo(), req.getContrasenia());
        
        if(usuario == null){
            response.setStatus(401);
            return;
        }
        
        String token= JWTUtil.generarToken(usuario.getCorreo());
        
        ResponseMessageDTO mensaje= new ResponseMessageDTO();
        
        mensaje.setSuccess(true);
        mensaje.setMessage(token);
        
        response.setContentType("aplication/json");
        JsonMapper.mapper
                .writeValue(response.getWriter(), mensaje);
        
    }

   
}
