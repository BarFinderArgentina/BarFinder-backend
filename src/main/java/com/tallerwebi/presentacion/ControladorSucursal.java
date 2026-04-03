package com.tallerwebi.presentacion;

import com.tallerwebi.dominio.DireccionSucursal;
import com.tallerwebi.dominio.ServicioSucursal;
import com.tallerwebi.dominio.Sucursal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class ControladorSucursal {

    private final ServicioSucursal servicioSucursal;

    @Autowired
    public ControladorSucursal(ServicioSucursal servicioSucursal) {
        this.servicioSucursal = servicioSucursal;
    }

    // Muestra el formulario para crear una nueva sucursal
    @RequestMapping(path = "/nueva-sucursal", method = RequestMethod.GET)
    public ModelAndView irANuevaSucursal() {
        ModelMap modelo = new ModelMap();
        Sucursal sucursal = new Sucursal();
        sucursal.setDireccion(new DireccionSucursal());
        modelo.put("sucursal", sucursal);
        return new ModelAndView("nueva-sucursal", modelo);
    }

    // Atrapa el POST cuando el dueño hace clic en Guardar
    @RequestMapping(path = "/guardar-sucursal", method = RequestMethod.POST)
    public ModelAndView guardarSucursal(@ModelAttribute("sucursal") Sucursal sucursal, Authentication authentication) {
        ModelMap modelo = new ModelMap();
        try {
            // Extraemos quién es el usuario autenticado
            OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
            String emailDueno = oAuth2User.getAttribute("email");

            // Le pasamos la pelota al servicio
            servicioSucursal.crearSucursal(sucursal, emailDueno);

            // Si todo sale bien, lo volvemos a mandar a su panel de control
            return new ModelAndView("redirect:/home");

        } catch (Exception e) {
            modelo.put("error", "Hubo un error al crear la sucursal: " + e.getMessage());
            return new ModelAndView("nueva-sucursal", modelo);
        }
    }
}