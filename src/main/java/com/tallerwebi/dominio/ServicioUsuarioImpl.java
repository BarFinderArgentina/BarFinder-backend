package com.tallerwebi.dominio;

import com.tallerwebi.dominio.excepcion.UsuarioExistente;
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
    public void registrarCliente(DatosRegistroViewModel datos) throws UsuarioExistente {
        System.out.println("PASO 1: Buscando usuario local...");
        if (repositorioUsuario.buscarPorEmail(datos.getEmail()) != null) {
            throw new UsuarioExistente();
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
}