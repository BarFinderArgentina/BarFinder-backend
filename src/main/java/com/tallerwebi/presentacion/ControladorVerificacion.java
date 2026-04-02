package com.tallerwebi.presentacion;

import com.tallerwebi.dominio.ServicioAutenticacion;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class ControladorVerificacion {

    private final ServicioAutenticacion servicioAutenticacion;

    public ControladorVerificacion(ServicioAutenticacion servicioAutenticacion) {
        this.servicioAutenticacion = servicioAutenticacion;
    }

    @RequestMapping(path = "/verificar-cuenta", method = RequestMethod.GET)
    public ModelAndView irAVerificarCuenta(@RequestParam("email") String email) {
        ModelMap modelo = new ModelMap();
        // Le pasamos el email a la vista para saber a quién verificar
        modelo.put("email", email);
        return new ModelAndView("verificar-cuenta", modelo);
    }

    // Atrapa el POST cuando el usuario envía el código numérico
    @RequestMapping(path = "/procesar-verificacion", method = RequestMethod.POST)
    public ModelAndView procesarVerificacion(@RequestParam("email") String email,
                                             @RequestParam("codigo") String codigo) {
        ModelMap modelo = new ModelMap();
        try {
            // Llamamos a nuestro servicio de infraestructura
            servicioAutenticacion.confirmarCuenta(email, codigo);

            // Si no salta ninguna excepción, el código era correcto.
            // AHORA SÍ lo mandamos a iniciar sesión.
            return new ModelAndView("redirect:/oauth2/authorization/cognito");

        } catch (Exception e) {
            // Si el código es incorrecto o expiró, lo devolvemos a la misma vista con un error
            modelo.put("error", "Código incorrecto o expirado. Verificá tu bandeja de entrada.");
            modelo.put("email", email);
            return new ModelAndView("verificar-cuenta", modelo);
        }
    }

    // Muestra la vista para pedir el reenvío
    @RequestMapping(path = "/solicitar-reenvio", method = RequestMethod.GET)
    public ModelAndView irASolicitarReenvio() {
        return new ModelAndView("solicitar-reenvio");
    }

    // Procesa el formulario y reenvía el código
    @RequestMapping(path = "/procesar-reenvio", method = RequestMethod.POST)
    public ModelAndView procesarReenvio(@RequestParam("email") String email) {
        ModelMap modelo = new ModelMap();
        try {
            // Le pedimos a AWS que mande el mail de nuevo
            servicioAutenticacion.reenviarCodigoValidacion(email);

            // Si funciona, lo mandamos a tu pantalla de verificación de siempre
            return new ModelAndView("redirect:/verificar-cuenta?email=" + email);

        } catch (Exception e) {
            modelo.put("error", "No se pudo reenviar el código. Verificá que el mail sea correcto.");
            return new ModelAndView("solicitar-reenvio", modelo);
        }
    }
}
