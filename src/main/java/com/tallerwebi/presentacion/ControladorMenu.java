package com.tallerwebi.presentacion;

import com.tallerwebi.dominio.ServicioSucursal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class ControladorMenu {

    private final ServicioSucursal servicioSucursal;

    @Autowired
    public ControladorMenu(ServicioSucursal servicioSucursal) {
        this.servicioSucursal = servicioSucursal;
    }

    // Carga la tabla de edición para una sucursal específica
    @RequestMapping(path = "/sucursal/{id}/menu", method = RequestMethod.GET)
    public ModelAndView irAGestionarMenu(@PathVariable("id") Long sucursalId, Authentication authentication) {
        ModelMap modelo = new ModelMap();
        try {
            OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
            String emailDueno = oAuth2User.getAttribute("email");

            // Llamamos al servicio para que arme el Wrapper DTO con todo el catálogo
            EdicionMenuViewModel menuForm = servicioSucursal.obtenerMenuParaEdicion(sucursalId, emailDueno);
            modelo.put("menuForm", menuForm);

            return new ModelAndView("menu-sucursal", modelo);

        } catch (Exception e) {
            modelo.put("error", "Error al cargar el menú: " + e.getMessage());
            return new ModelAndView("redirect:/mis-sucursales");
        }
    }

    // Atrapa el POST de la edición masiva
    @RequestMapping(path = "/sucursal/guardar-menu", method = RequestMethod.POST)
    public ModelAndView guardarMenu(@ModelAttribute("menuForm") EdicionMenuViewModel menuForm, Authentication authentication) {
        ModelMap modelo = new ModelMap();
        try {
            OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
            String emailDueno = oAuth2User.getAttribute("email");

            servicioSucursal.guardarMenuSucursal(menuForm, emailDueno);

            // Si todo sale bien, lo devolvemos a la lista de sucursales
            return new ModelAndView("redirect:/mis-sucursales");

        } catch (Exception e) {
            // Si falla, recargamos la vista con los datos que intentó enviar
            modelo.put("menuForm", menuForm);
            modelo.put("error", "Error al guardar el menú: " + e.getMessage());
            return new ModelAndView("menu-sucursal", modelo);
        }
    }
}