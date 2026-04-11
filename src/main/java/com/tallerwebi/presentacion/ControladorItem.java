package com.tallerwebi.presentacion;

import com.tallerwebi.dominio.ClasificacionItem;
import com.tallerwebi.dominio.NombreGeneral;
import com.tallerwebi.dominio.ServicioItem;
import com.tallerwebi.dominio.TipoItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
public class ControladorItem {

    private final ServicioItem servicioItem;

    @Autowired
    public ControladorItem(ServicioItem servicioItem) {
        this.servicioItem = servicioItem;
    }

    @RequestMapping(path = "/nuevo-item", method = RequestMethod.GET)
    public ModelAndView irANuevoItem() {
        ModelMap modelo = new ModelMap();

        // Enviamos el DTO vacío
        modelo.put("item", new ItemViewModel());

        // Enviamos los listados de Enums para armar los <select> dinámicos
        modelo.put("tipos", TipoItem.values());
        modelo.put("nombresGenerales", NombreGeneral.values());
        modelo.put("clasificaciones", ClasificacionItem.values());

        return new ModelAndView("nuevo-item", modelo);
    }

    // Atrapa el POST y guarda el ítem
    @RequestMapping(path = "/guardar-item", method = RequestMethod.POST)
    public ModelAndView guardarItem(@ModelAttribute("item") ItemViewModel itemViewModel, Authentication authentication) {
        ModelMap modelo = new ModelMap();
        try {
            // Identificamos al dueño
            OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
            String emailDueno = oAuth2User.getAttribute("email");

            // Le pasamos la pelota al servicio
            servicioItem.crearItem(itemViewModel, emailDueno);

            // Si sale bien, lo mandaremos a la lista de ítems (que crearemos luego)
            return new ModelAndView("redirect:/mis-items");

        } catch (Exception e) {
            // Si hay error, devolvemos el objeto con lo que ya completó y volvemos a cargar los Enums
            modelo.put("item", itemViewModel);
            modelo.put("error", e.getMessage());
            modelo.put("tipos", TipoItem.values());
            modelo.put("nombresGenerales", NombreGeneral.values());
            modelo.put("clasificaciones", ClasificacionItem.values());

            return new ModelAndView("nuevo-item", modelo);
        }
    }

    @RequestMapping(path = "/mis-items", method = RequestMethod.GET)
    public ModelAndView irAMisItems(Authentication authentication) {
        ModelMap modelo = new ModelMap();
        try {
            // Identificamos al dueño
            OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
            String emailDueno = oAuth2User.getAttribute("email");

            // Buscamos sus ítems
            List<ItemViewModel> items = servicioItem.listarItemsPorLocal(emailDueno);
            modelo.put("items", items);
            modelo.put("tipos", TipoItem.values());
            modelo.put("nombresGenerales", NombreGeneral.values());
            modelo.put("clasificaciones", ClasificacionItem.values());

            return new ModelAndView("mis-items", modelo);

        } catch (Exception e) {
            modelo.put("error", "Error al cargar el catálogo: " + e.getMessage());
            return new ModelAndView("redirect:/home");
        }
    }

    @RequestMapping(path = "/item/editar", method = RequestMethod.POST)
    public ModelAndView editarItem(@ModelAttribute("item") ItemViewModel itemEditado, Authentication authentication) {
        ModelMap modelo = new ModelMap();
        try {
            OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
            String emailDueno = oAuth2User.getAttribute("email");

            // Llamamos al servicio pasando los nuevos datos y el email para seguridad
            servicioItem.modificarItem(itemEditado, emailDueno);

            // Si todo sale bien, recargamos la página con la lista actualizada
            return new ModelAndView("redirect:/mis-items");

        } catch (Exception e) {
            // En caso de error, volvemos a cargar la vista con el mensaje de error
            modelo.put("error", "No se pudo actualizar el producto: " + e.getMessage());

            // Como volvemos a la misma vista sin hacer redirect, necesitamos pasarle de nuevo todas las listas
            try {
                OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
                String emailDueno = oAuth2User.getAttribute("email");
                modelo.put("items", servicioItem.listarItemsPorLocal(emailDueno));
            } catch (Exception ex) {
                modelo.put("items", null);
            }

            modelo.put("tipos", TipoItem.values());
            modelo.put("nombresGenerales", NombreGeneral.values());
            modelo.put("clasificaciones", ClasificacionItem.values());

            return new ModelAndView("mis-items", modelo);
        }
    }
}
