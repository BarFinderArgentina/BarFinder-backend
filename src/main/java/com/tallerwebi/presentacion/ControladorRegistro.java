package com.tallerwebi.presentacion;

import com.tallerwebi.dominio.ServicioUsuario;
import com.tallerwebi.dominio.excepcion.UsuarioExistente;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class ControladorRegistro {

    private final ServicioUsuario servicioUsuario;

    @Autowired
    public ControladorRegistro(ServicioUsuario servicioUsuario) {
        this.servicioUsuario = servicioUsuario;
    }

    // Muestra el formulario vacío
    @RequestMapping(path = "/nuevo-cliente", method = RequestMethod.GET)
    public ModelAndView irARegistroCliente() {
        ModelMap modelo = new ModelMap();
        modelo.put("datosRegistro", new DatosRegistroViewModel());
        return new ModelAndView("registro-cliente", modelo);
    }

    // Atrapa el POST del formulario
    @RequestMapping(path = "/registrar-cliente", method = RequestMethod.POST)
    public ModelAndView registrarCliente(@ModelAttribute("datosRegistro") DatosRegistroViewModel datosRegistro) {
        ModelMap modelo = new ModelMap();
        try {
            System.out.println("DEBUG: Entrando al controlador de registro"); // Log manual
            servicioUsuario.registrarCliente(datosRegistro);
            System.out.println("DEBUG: Registro exitoso, redirigiendo...");
            return new ModelAndView("redirect:/oauth2/authorization/cognito");
        } catch (UsuarioExistente e) {
            System.out.println("DEBUG: Error - El usuario ya existe");
            modelo.put("error", "El correo electrónico ya se encuentra registrado.");
            return new ModelAndView("registro-cliente", modelo);
        } catch (Exception e) {
            System.out.println("DEBUG: ERROR CRÍTICO DETECTADO");
            e.printStackTrace(); // Esto imprimirá el error completo en rojo en IntelliJ
            modelo.put("error", "Error técnico: " + e.getMessage());
            return new ModelAndView("registro-cliente", modelo);
        }
    }

    // Muestra el formulario vacío para el Dueño del Bar
    @RequestMapping(path = "/nuevo-bar", method = RequestMethod.GET)
    public ModelAndView irARegistroBar() {
        ModelMap modelo = new ModelMap();
        modelo.put("datosRegistro", new DatosRegistroViewModel());
        return new ModelAndView("registro-bar", modelo);
    }

    // Atrapa el POST del formulario del Bar
    @RequestMapping(path = "/registrar-bar", method = RequestMethod.POST)
    public ModelAndView registrarBar(@ModelAttribute("datosRegistro") DatosRegistroViewModel datosRegistro) {
        ModelMap modelo = new ModelMap();
        try {
            servicioUsuario.registrarDueno(datosRegistro);
            // Si el registro es exitoso, lo mandamos al login
            return new ModelAndView("redirect:/oauth2/authorization/cognito");
        } catch (UsuarioExistente e) {
            modelo.put("error", "El correo electrónico ya se encuentra registrado.");
            return new ModelAndView("registro-bar", modelo);
        } catch (Exception e) {
            e.printStackTrace();
            modelo.put("error", "Error técnico: " + e.getMessage());
            return new ModelAndView("registro-bar", modelo);
        }
    }
}