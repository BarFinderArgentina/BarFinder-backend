package com.tallerwebi.presentacion;

import com.tallerwebi.dominio.ServicioAutenticacion;
import com.tallerwebi.dominio.ServicioUsuario;
import com.tallerwebi.dominio.excepcion.UsuarioExistente;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class ControladorRegistro {

    private final ServicioUsuario servicioUsuario;
    private final ServicioAutenticacion servicioAutenticacion;

    @Autowired
    public ControladorRegistro(ServicioUsuario servicioUsuario, ServicioAutenticacion servicioAutenticacion) {
        this.servicioAutenticacion = servicioAutenticacion;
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

    // Muestra la pantalla para ingresar el código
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
            servicioUsuario.procesarReenvioCodigoVerificacion(email);

            // Si funciona, lo mandamos a tu pantalla de verificación de siempre
            return new ModelAndView("redirect:/verificar-cuenta?email=" + email);

        } catch (Exception e) {
            modelo.put("error", "No se pudo reenviar el código. Verificá que el mail sea correcto.");
            return new ModelAndView("solicitar-reenvio", modelo);
        }
    }
}