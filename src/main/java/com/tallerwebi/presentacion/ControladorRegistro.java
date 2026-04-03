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

    // Atrapa el POST del formulario de cliente
    @RequestMapping(path = "/registrar-cliente", method = RequestMethod.POST)
    public ModelAndView registrarCliente(@ModelAttribute("datosRegistro") DatosRegistroViewModel datosRegistro) {
        ModelMap modelo = new ModelMap();
        try {
            System.out.println("DEBUG: Entrando al controlador de registro de cliente");

            // Llamamos a la capa de dominio
            servicioUsuario.registrarCliente(datosRegistro);

            System.out.println("DEBUG: Registro exitoso, redirigiendo a verificación...");
            // Si todo sale bien, lo mandamos a la etapa de ingresar el PIN de AWS
            return new ModelAndView("redirect:/verificar-cuenta?email=" + datosRegistro.getEmail());

        } catch (UsuarioExistente e) {
            // Atrapa si el EMAIL ya está registrado
            System.out.println("DEBUG: Error - El email ya existe");
            modelo.put("error", "El correo electrónico ya se encuentra registrado.");
            return new ModelAndView("registro-cliente", modelo);

        } catch (RuntimeException e) {
            // ACÁ ATRAPAMOS LA EXCEPCIÓN DEL USERNAME DUPLICADO
            // (Y cualquier otro error de validación que lancemos desde el Servicio)
            System.out.println("DEBUG: Error de validación - " + e.getMessage());
            modelo.put("error", e.getMessage());
            return new ModelAndView("registro-cliente", modelo);

        } catch (Exception e) {
            // Red de seguridad para errores del servidor o base de datos no previstos
            System.out.println("DEBUG: ERROR CRÍTICO DETECTADO");
            e.printStackTrace();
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
            // Cambiá el retorno exitoso de registrarCliente y registrarBar por este:
            return new ModelAndView("redirect:/verificar-cuenta?email=" + datosRegistro.getEmail());
        } catch (UsuarioExistente e) {
            modelo.put("error", "El correo electrónico ya se encuentra registrado.");
            return new ModelAndView("registro-bar", modelo);
        } catch (Exception e) {
            e.printStackTrace();
            modelo.put("error", "Error técnico: " + e.getMessage());
            return new ModelAndView("registro-bar", modelo);
        }
    }

    // Muestra el formulario vacío para el Encargado
    @RequestMapping(path = "/nuevo-encargado", method = RequestMethod.GET)
    public ModelAndView irARegistroEncargado() {
        ModelMap modelo = new ModelMap();
        modelo.put("datosRegistro", new DatosRegistroViewModel());
        return new ModelAndView("registro-encargado", modelo);
    }

    // Atrapa el POST del formulario del Encargado
    @RequestMapping(path = "/registrar-encargado", method = RequestMethod.POST)
    public ModelAndView registrarEncargado(@ModelAttribute("datosRegistro") DatosRegistroViewModel datosRegistro) {
        ModelMap modelo = new ModelMap();
        try {
            servicioUsuario.registrarEncargado(datosRegistro);
            // Si sale bien, va a la misma verificación de siempre
            return new ModelAndView("redirect:/verificar-cuenta?email=" + datosRegistro.getEmail());

        } catch (UsuarioExistente e) {
            modelo.put("error", "El correo electrónico ya se encuentra registrado.");
            return new ModelAndView("registro-encargado", modelo);

        } catch (RuntimeException e) {
            modelo.put("error", e.getMessage());
            return new ModelAndView("registro-encargado", modelo);

        } catch (Exception e) {
            e.printStackTrace();
            modelo.put("error", "Error técnico: " + e.getMessage());
            return new ModelAndView("registro-encargado", modelo);
        }
    }

}