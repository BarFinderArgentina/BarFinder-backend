package com.tallerwebi.presentacion;

import com.tallerwebi.dominio.RolUsuario;
import com.tallerwebi.dominio.ServicioUsuario;
import com.tallerwebi.dominio.Usuario;
import com.tallerwebi.dominio.UsuarioDueno;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class ControladorHome {

    private final ServicioUsuario servicioUsuario;

    @Autowired
    public ControladorHome(ServicioUsuario servicioUsuario) {
        this.servicioUsuario = servicioUsuario;
    }

    @RequestMapping(path = "/home", method = RequestMethod.GET)
    public ModelAndView irAHome(Authentication authentication) {
        // 1. Extraemos el email del token de AWS Cognito
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");

        // 2. Buscamos al usuario en MySQL
        Usuario usuario = servicioUsuario.buscarPorEmail(email);

        // 3. LA LÓGICA DE LA ETAPA 2: Detección de local nulo
        if (usuario != null && usuario.getRol() == RolUsuario.DUENIO) {
            UsuarioDueno dueno = (UsuarioDueno) usuario;
            if (dueno.getLocal() == null) {
                // Si no tiene local asignado, lo forzamos a registrarlo
                return new ModelAndView("redirect:/completar-local");
            }
        }

        // Si es CLIENTE, ENCARGADO, o un DUEÑO con su local ya cargado, va al Home normal
        ModelMap modelo = new ModelMap();
        modelo.put("nombre", usuario != null ? usuario.getNombre() : "Invitado");
        return new ModelAndView("home-usuario", modelo);
    }
}