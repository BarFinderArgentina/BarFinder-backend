package com.tallerwebi.presentacion;

import com.tallerwebi.dominio.ServicioLocal;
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
public class    ControladorLocal {

    private final ServicioLocal servicioLocal;

    @Autowired
    public ControladorLocal(ServicioLocal servicioLocal) {
        this.servicioLocal = servicioLocal;
    }

    @RequestMapping(path = "/completar-local", method = RequestMethod.GET)
    public ModelAndView irACompletarLocal() {
        ModelMap modelo = new ModelMap();
        modelo.put("local", new LocalViewModel());
        return new ModelAndView("completar-local", modelo);
    }

    @RequestMapping(path = "/guardar-local", method = RequestMethod.POST)
    public ModelAndView guardarLocal(@ModelAttribute("local") LocalViewModel localViewModel, Authentication authentication) {

        // Recuperamos quién es el dueño
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String emailDueno = oAuth2User.getAttribute("email");

        servicioLocal.vincularLocalADueno(localViewModel.getNombre(), emailDueno);

        return new ModelAndView("redirect:/home");
    }
}