package com.tallerwebi.dominio;

import com.tallerwebi.dominio.excepcion.MailYaExistenteException;
import com.tallerwebi.dominio.excepcion.UsernameYaExistenteException;
import com.tallerwebi.dominio.excepcion.UsuarioNoCreado;
import com.tallerwebi.presentacion.DatosRegistroViewModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

@Service("servicioUsuario")
@Transactional
public class ServicioUsuarioImpl implements ServicioUsuario {

    private final RepositorioUsuario repositorioUsuario;
    private final ServicioAutenticacion servicioAutenticacion;

    @Autowired
    public ServicioUsuarioImpl(RepositorioUsuario repositorioUsuario, ServicioAutenticacion servicioAutenticacion) {
        this.repositorioUsuario = repositorioUsuario;
        this.servicioAutenticacion = servicioAutenticacion;
    }

    @Override
    public void registrarCliente(DatosRegistroViewModel datos) throws UsuarioNoCreado {
        System.out.println("PASO 1: Buscando usuario local...");
        if (repositorioUsuario.buscarPorEmail(datos.getEmail()) != null) {
            throw new MailYaExistenteException();
        }
        // ... validación de email existente ...

        // NUEVA VALIDACIÓN: Nombres de usuario repetidos
        if (repositorioUsuario.buscarPorUsername(datos.getUsername()) != null) {
            throw new UsernameYaExistenteException();
            // O mejor aún, creá una excepción personalizada como hiciste con UsuarioExistente
        }

        System.out.println("PASO 2: Intentando conectar con AWS Cognito...");
        // Acá es donde sospechamos que se traba
        String cognitoId = servicioAutenticacion.registrarUsuario(datos.getEmail(), datos.getPassword(), "ROLE_CLIENTE");

        System.out.println("PASO 3: AWS respondió con ID: " + cognitoId);

        Usuario nuevoCliente = new Usuario();
        nuevoCliente.setEmail(datos.getEmail());
        nuevoCliente.setNombre(datos.getNombre());   // <--- Crucial para evitar el error de la imagen
        nuevoCliente.setUsername(datos.getUsername()); // <--- También es obligatorio en tu clase Usuario
        nuevoCliente.setRol(RolUsuario.CLIENTE);       // <--- Asignamos el enum correspondiente
        nuevoCliente.setActivo(true);                  // <--- Para que el filtro @Where lo vea
        nuevoCliente.setCognitoId(cognitoId);

        System.out.println("PASO 4: Guardando en MySQL...");
        repositorioUsuario.guardar(nuevoCliente);
        System.out.println("PASO 5: Proceso de dominio terminado.");
    }

    @Override
    public void registrarDueno(DatosRegistroViewModel datos) throws UsuarioNoCreado {
        System.out.println("PASO 1: Buscando dueño local...");
        if (repositorioUsuario.buscarPorEmail(datos.getEmail()) != null) {
            throw new MailYaExistenteException();
        }
        // NUEVA VALIDACIÓN: Nombres de usuario repetidos
        if (repositorioUsuario.buscarPorUsername(datos.getUsername()) != null) {
            throw new UsernameYaExistenteException();
        }

        System.out.println("PASO 2: Registrando Dueño en AWS Cognito...");
        // ATENCIÓN ACÁ: Lo mandamos al grupo ROLE_BAR
        String cognitoId = servicioAutenticacion.registrarUsuario(datos.getEmail(), datos.getPassword(), "ROLE_BAR");

        System.out.println("PASO 3: Creando entidad UsuarioDueno...");
        UsuarioDueno nuevoDueno = new UsuarioDueno();
        nuevoDueno.setEmail(datos.getEmail());
        nuevoDueno.setCognitoId(cognitoId);
        nuevoDueno.setNombre(datos.getNombre());
        nuevoDueno.setUsername(datos.getUsername());
        // Asumo que tenés DUEÑO, BAR o algo similar en tu Enum RolUsuario.
        // Cambialo por el valor exacto de tu Enum.
        nuevoDueno.setRol(RolUsuario.DUENIO);
        nuevoDueno.setActivo(true);
        // Su local queda en null por ahora (Etapa 2)

        System.out.println("PASO 4: Guardando Dueño en MySQL...");
        repositorioUsuario.guardar(nuevoDueno);
        System.out.println("PASO 5: Registro de Dueño exitoso.");
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        return repositorioUsuario.buscarPorEmail(email);
    }

    @Override
    public void registrarEncargado(DatosRegistroViewModel datos) throws UsuarioNoCreado {
        System.out.println("PASO 1: Buscando encargado local...");
        if (repositorioUsuario.buscarPorEmail(datos.getEmail()) != null) {
            throw new MailYaExistenteException();
        }

        if (repositorioUsuario.buscarPorUsername(datos.getUsername()) != null) {
            throw new UsernameYaExistenteException();
        }

        System.out.println("PASO 2: Registrando Encargado en AWS Cognito...");
        // Lo mandamos a un grupo específico (asegurate de crearlo en AWS Cognito si usás grupos para roles)
        String cognitoId = servicioAutenticacion.registrarUsuario(datos.getEmail(), datos.getPassword(), "ROLE_ENCARGADO");

        System.out.println("PASO 3: Creando entidad UsuarioEncargado...");
        UsuarioEncargado nuevoEncargado = new UsuarioEncargado();
        nuevoEncargado.setEmail(datos.getEmail());
        nuevoEncargado.setCognitoId(cognitoId);
        nuevoEncargado.setNombre(datos.getNombre());
        nuevoEncargado.setUsername(datos.getUsername());
        nuevoEncargado.setRol(RolUsuario.ENCARGADO); // Asumo que tenés "ENCARGADO" en tu enum
        nuevoEncargado.setActivo(true);
        // Su sucursal queda en null por defecto hasta que el Dueño lo invite

        System.out.println("PASO 4: Guardando Encargado en MySQL...");
        repositorioUsuario.guardar(nuevoEncargado);
    }

}