package com.banco.system.config;

import com.banco.system.entity.*;
import com.banco.system.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SecurityQuestionRepository securityQuestionRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private CuentaBancariaRepository cuentaBancariaRepository;

    @Autowired
    private TransaccionRepository transaccionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        crearUsuarioDemo();
    }

    private void crearUsuarioDemo() {
        if (userRepository.findByUsername("1801256347").isEmpty()) {
            // Crear usuario
            Usuario user = new Usuario();
            user.setUsername("1801256347");
            user.setEmail("cliente@banco.com");
            user.setPassword(passwordEncoder.encode("12345678"));
            user.setSelectedIcon("🐶");
            user.setRole("CLIENTE");
            
            Usuario savedUser = userRepository.save(user);

            // Crear preguntas de seguridad DESPUÉS de guardar el usuario
            SecurityQuestion q1 = new SecurityQuestion(savedUser, 
                "¿Cuál es el nombre de tu primera mascota?", 
                passwordEncoder.encode("max"), 1);
            
            SecurityQuestion q2 = new SecurityQuestion(savedUser, 
                "¿En qué ciudad naciste?", 
                passwordEncoder.encode("lima"), 2);
            
            SecurityQuestion q3 = new SecurityQuestion(savedUser, 
                "¿Cuál es tu color favorito?", 
                passwordEncoder.encode("azul"), 3);
            
            SecurityQuestion q4 = new SecurityQuestion(savedUser, 
                "¿Cómo se llamaba tu mejor amigo/a de la infancia?", 
                passwordEncoder.encode("carlos"), 4);

            securityQuestionRepository.saveAll(Arrays.asList(q1, q2, q3, q4));

            // Crear cliente DESPUÉS de guardar el usuario
            Cliente cliente = new Cliente();
            cliente.setCedula("1801256347");
            cliente.setNombres("Juan");
            cliente.setApellidos("Pérez");
            cliente.setEmail("cliente@banco.com");
            cliente.setTelefono("0991234567");
            cliente.setUsuario(savedUser);
            cliente = clienteRepository.save(cliente);

            // Actualizar el usuario con el cliente
            savedUser.setCliente(cliente);
            userRepository.save(savedUser);

            // Crear cuenta bancaria
            CuentaBancaria cuenta = new CuentaBancaria();
            cuenta.setNumeroCuenta("001-123456-7890");
            cuenta.setTipoCuenta("AHORROS");
            cuenta.setSaldo(new BigDecimal("1500.00"));
            cuenta.setCliente(cliente);
            cuenta = cuentaBancariaRepository.save(cuenta);

            // Crear transacciones demo
            crearTransaccionesDemo(cuenta);
            
            System.out.println("=== USUARIO DEMO CREADO ===");
            System.out.println("Usuario: 1801256347");
            System.out.println("Contraseña: 12345678");
            System.out.println("Respuesta seguridad: carlos");
            System.out.println("===========================");
        }
    }

    private void crearTransaccionesDemo(CuentaBancaria cuenta) {
        Transaccion t1 = new Transaccion();
        t1.setTipo("DEPOSITO");
        t1.setMonto(new BigDecimal("500.00"));
        t1.setDescripcion("Depósito inicial");
        t1.setCuenta(cuenta);

        Transaccion t2 = new Transaccion();
        t2.setTipo("RETIRO");
        t2.setMonto(new BigDecimal("100.00"));
        t2.setDescripcion("Retiro en cajero");
        t2.setCuenta(cuenta);

        Transaccion t3 = new Transaccion();
        t3.setTipo("TRANSFERENCIA");
        t3.setMonto(new BigDecimal("200.00"));
        t3.setDescripcion("Transferencia recibida");
        t3.setCuenta(cuenta);

        transaccionRepository.saveAll(Arrays.asList(t1, t2, t3));
    }
}