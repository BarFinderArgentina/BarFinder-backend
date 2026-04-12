package com.tallerwebi.presentacion;

import com.tallerwebi.dominio.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ControladorSucursal {

    private final ServicioSucursal servicioSucursal;
    private final ServicioUsuario servicioUsuario;
    private final ServicioItemSucursal servicioItemSucursal;

    @Autowired
    public ControladorSucursal(ServicioSucursal servicioSucursal, ServicioUsuario servicioUsuario, ServicioItemSucursal servicioItemSucursal) {
        this.servicioUsuario = servicioUsuario;
        this.servicioSucursal = servicioSucursal;
        this.servicioItemSucursal = servicioItemSucursal;
    }

    // Muestra el formulario mandando el DTO vacío en lugar de la entidad
    @RequestMapping(path = "/nueva-sucursal", method = RequestMethod.GET)
    public ModelAndView irANuevaSucursal() {
        ModelMap modelo = new ModelMap();
        modelo.put("sucursal", new SucursalViewModel());
        return new ModelAndView("nueva-sucursal", modelo);
    }

    @GetMapping(path = "/api/sucursal/{id}/menu", produces = "application/json")
    @ResponseBody
    public List<Map<String, Object>> obtenerMenuJSON(@PathVariable("id") Long idSucursal, Authentication authentication) {
        // Reemplazá 'repositorioMenu' por tu 'servicioMenu' si la llamada pasa por la capa de servicio
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String emailDueno = oAuth2User.getAttribute("email");
        List<ItemMenuSucursal> items = servicioItemSucursal.obtenerMenuPorSucursal(idSucursal, emailDueno);
        List<Map<String, Object>> response = new ArrayList<>();

        if (items != null) {
            for (ItemMenuSucursal ims : items) {
                Map<String, Object> dto = new HashMap<>();
                dto.put("nombre", ims.getItem().getNombre());
                dto.put("categoria", ims.getItem().getNombreGeneral().toString());
                dto.put("precio", ims.getPrecio());
                dto.put("activo", ims.isActivo()); // Asumiendo que tenés un atributo booleano 'activo'
                response.add(dto);
            }
        }
        return response;
    }

    // Atrapa el POST recibiendo el ViewModel
    @RequestMapping(path = "/guardar-sucursal", method = RequestMethod.POST)
    public ModelAndView guardarSucursal(@ModelAttribute("sucursal") SucursalViewModel sucursalViewModel,
                                        Authentication authentication) {
        ModelMap modelo = new ModelMap();
        try {
            // 1. Extraemos el dueño de la sesión
            OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
            String emailDueno = oAuth2User.getAttribute("email");

            // 3. Pasamos las entidades armadas y el mail del encargado al servicio intacto
            servicioSucursal.crearSucursal(sucursalViewModel, emailDueno);

            return new ModelAndView("redirect:/home");

        } catch (Exception e) {
            // Devolvemos el ViewModel para que los datos que ya escribió no se borren de la pantalla
            modelo.put("sucursal", sucursalViewModel);
            modelo.put("error", e.getMessage());
            return new ModelAndView("nueva-sucursal", modelo);
        }
    }

    // La API de validación en vivo queda exactamente igual
    @RequestMapping(path = "/api/validar-encargado", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> validarEncargadoApi(@RequestParam("email") String email) {
        Map<String, Object> respuesta = new HashMap<>();

        Usuario usuario = servicioUsuario.buscarPorEmail(email);

        if (usuario != null && usuario.getRol() == RolUsuario.ENCARGADO) {
            respuesta.put("valido", true);
            // Borramos la interpolación de "usuario.getNombre()"
            respuesta.put("mensaje", "El correo es válido y corresponde a una cuenta de Staff.");
        } else if (usuario != null) {
            respuesta.put("valido", false);
            respuesta.put("mensaje", "No se puede asignar a este correo. Por favor, ingrese otro.");
        } else {
            respuesta.put("valido", false);
            respuesta.put("mensaje", "No existe ninguna cuenta registrada con este correo.");
        }

        return respuesta;
    }

    // Muestra la lista de sucursales del dueño
    @RequestMapping(path = "/mis-sucursales", method = RequestMethod.GET)
    public ModelAndView irAMisSucursales(Authentication authentication) {
        ModelMap modelo = new ModelMap();
        try {
            // Extraemos el usuario logueado
            OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
            String emailDueno = oAuth2User.getAttribute("email");

            // Buscamos sus sucursales
            List<SucursalViewModel> sucursales = servicioSucursal.obtenerSucursales(emailDueno);
            modelo.put("sucursales", sucursales);

            return new ModelAndView("mis-sucursales", modelo);

        } catch (Exception e) {
            modelo.put("error", "Error al cargar las sucursales: " + e.getMessage());
            // Si algo falla, lo devolvemos al dashboard
            return new ModelAndView("redirect:/home");
        }
    }

    @RequestMapping(path = "/sucursal/editar", method = RequestMethod.POST)
    public ModelAndView editarSucursal(@ModelAttribute("sucursal") SucursalViewModel sucursalEditada, Authentication authentication) {
        ModelMap modelo = new ModelMap();
        try {
            // 1. Identificamos al usuario logueado
            OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
            String emailDueno = oAuth2User.getAttribute("email");

            // 2. Llamamos al servicio para que aplique los cambios
            servicioSucursal.editarSucursal(sucursalEditada, emailDueno);

            // 3. Si todo sale bien, recargamos la página de mis sucursales
            return new ModelAndView("redirect:/mis-sucursales");

        } catch (Exception e) {
            // Si hay un error (ej: el email del encargado no existe), volvemos a la vista con un mensaje de error
            modelo.put("error", "No se pudo actualizar la sucursal: " + e.getMessage());

            try {
                OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
                String emailDueno = oAuth2User.getAttribute("email");
                modelo.put("sucursales", servicioSucursal.obtenerSucursales(emailDueno));
            } catch (Exception ex) {
                modelo.put("sucursales", null);
            }

            return new ModelAndView("mis-sucursales", modelo);
        }
    }
}