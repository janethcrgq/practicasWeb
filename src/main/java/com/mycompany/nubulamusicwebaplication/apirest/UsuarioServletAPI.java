/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.mycompany.nubulamusicwebaplication.apirest;

import com.mycompany.nubulamusicwebaplication.dto.ResponseMessageDTO;
import com.mycompany.nubulamusicwebaplication.dto.UsuarioDTO;
import com.mycompany.nubulamusicwebaplication.dto.UsuarioRequestDTO;
import com.mycompany.nubulamusicwebaplication.model.Usuario;
import com.mycompany.nubulamusicwebaplication.service.IUsuarioService;
import com.mycompany.nubulamusicwebaplication.service.UsuarioService;
import com.mycompany.nubulamusicwebaplication.util.JsonMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.stream.Collectors;


/**
 *
 * @author janethcristinagalvanquinonez
 */
@WebServlet(name = "UsuarioServletAPI", urlPatterns = {"/api/usuario/*"})
public class UsuarioServletAPI extends HttpServlet {

    private IUsuarioService usuarioService= new UsuarioService();

    
     
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        try{
            String pathInfo= request.getPathInfo();
            if(pathInfo == null || pathInfo.equals("/")){
                List<Usuario> usuarios= usuarioService.listarTodos();
                List<UsuarioDTO> usuariosDTO= usuarios.stream().map(u -> {
                    UsuarioDTO dto= new UsuarioDTO();
                    dto.setId(u.getId());
                    dto.setNombre(u.getNombre());
                    dto.setCorreo(u.getCorreo());
                    dto.setPseudonimo(u.getPseudonimo());
                    return dto;
                }).collect(Collectors.toList());
                JsonMapper.mapper.writeValue(response.getWriter(), usuariosDTO);
   
            } else{
                Long id= Long.parseLong(pathInfo.substring(1));
                Usuario usuario= usuarioService.buscarPorId(id);
                
                if(usuario == null){
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    
                    ResponseMessageDTO mensaje= new ResponseMessageDTO();
                    mensaje.setSuccess(false);
                    mensaje.setMessage("No se encontro el usuario buscado");
                    JsonMapper.mapper.writeValue(response.getWriter(), mensaje);
                    return;
                }
                 UsuarioDTO dto= new UsuarioDTO();
                    dto.setId(usuario.getId());
                    dto.setNombre(usuario.getNombre());
                    dto.setCorreo(usuario.getCorreo());
                    dto.setPseudonimo(usuario.getPseudonimo());
                    JsonMapper.mapper.writeValue(response.getWriter(), dto);
            }
            
        } catch(Exception e){
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    ResponseMessageDTO mensaje= new ResponseMessageDTO();
                    mensaje.setSuccess(false);
                    mensaje.setMessage("Ocurrio un error al procesar la solicitud");
                    JsonMapper.mapper.writeValue(response.getWriter(), mensaje);
            
        }
        
        
    }

    /**
     * Handles the HTTP <code>POST</code> method.1  
     *
     * @param request servlet request ` 
     * @param response servlet response-\]0'o[;
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        ResponseMessageDTO apiResponse= new ResponseMessageDTO();
        
        try{
           UsuarioRequestDTO req= JsonMapper.mapper
                   .readValue(request.getInputStream(), UsuarioRequestDTO.class);
           
           usuarioService.registrar(
                   req.getNombre(),
                   req.getCorreo(), 
                   req.getContrasenia(),
                   req.getPseudonimo(),
                   req.getEstado(), 
                   req.getCuenta(),
                   req.getFechaNacimiento(), 
                   req.isTerminosAceptados()
           );
           
           response.setStatus(HttpServletResponse.SC_CREATED);
           apiResponse.setSuccess(true);
           apiResponse.setMessage("Usuario creado correctamente");
           
           JsonMapper.mapper.writeValue(response.getWriter(), apiResponse);
           
           
        } catch(Exception e){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            apiResponse.setSuccess(false);
            apiResponse.setMessage(e.getMessage());
            JsonMapper.mapper.writeValue(response.getWriter(), apiResponse);
        }
        
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        ResponseMessageDTO apiResponse= new ResponseMessageDTO();
        
        try{
            String pathInfo= request.getPathInfo();
            
            if(pathInfo == null || pathInfo.equals("/")){
                throw new IllegalArgumentException("El ID es obligatorio");
            }
            
            Long id= Long.parseLong(pathInfo.substring(1));
            
            UsuarioRequestDTO req= JsonMapper.mapper
                    .readValue(request.getInputStream(), UsuarioRequestDTO.class);
            
            Usuario usuario= new Usuario();
            usuario.setId(id);
            usuario.setNombre(req.getNombre());
            usuario.setCorreo(req.getCorreo());
            usuario.setPseudonimo(req.getPseudonimo());
            usuario.setCuenta(req.getCuenta());
            usuario.setFechaNacimiento(req.getFechaNacimiento());
            usuario.setEstado(req.getEstado());
            usuario.setContrasenia(req.getContrasenia());
            usuario.setTerminosAceptados(req.isTerminosAceptados());
            
            usuarioService.actualizarUsuario(usuario);
            apiResponse.setSuccess(true);
            apiResponse.setMessage("Usuario actualizado correctamente");
            
        } catch(Exception e){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            
            
            apiResponse.setSuccess(false);
            apiResponse.setMessage(e.getMessage());
           
            JsonMapper.mapper.writeValue(response.getWriter(), apiResponse);
            
        }
        
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        ResponseMessageDTO apiResponse= new ResponseMessageDTO();
        
        try{
            String pathInfo= request.getPathInfo();
            
            if(pathInfo == null || pathInfo.equals("/")){
                throw new IllegalArgumentException("El ID es obligatorio");
            }
            
            Long id= Long.parseLong(pathInfo.substring(1));
            
            usuarioService.eliminarUsuario(id);
            
            apiResponse.setSuccess(true);
            apiResponse.setMessage("Usuario eliminado correctamente");
            JsonMapper.mapper.writeValue(response.getWriter(), apiResponse);
            
        } catch(Exception e){
            
        }
        
    }    

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
