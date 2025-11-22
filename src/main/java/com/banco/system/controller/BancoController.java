package com.banco.system.controller;

import com.banco.system.entity.Cliente;
import com.banco.system.entity.CuentaBancaria;
import com.banco.system.entity.Transaccion;
import com.banco.system.entity.Usuario;
import com.banco.system.repository.ClienteRepository;
import com.banco.system.repository.CuentaBancariaRepository;
import com.banco.system.repository.TransaccionRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Controller
public class BancoController {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private CuentaBancariaRepository cuentaBancariaRepository;

    @Autowired
    private TransaccionRepository transaccionRepository;

    @GetMapping("/")
    public String home(HttpSession session, Model model) {
        // Verificar si el usuario está logueado
        Usuario user = (Usuario) session.getAttribute("user");
        if (user != null) {
            // Si ya está logueado, redirigir al dashboard
            return "redirect:/banco/dashboard";
        }
        
        // Si no está logueado, mostrar página de inicio
        model.addAttribute("titulo", "Sistema Bancario - Inicio");
        return "banco/index";
    }


    @GetMapping("/banco/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Usuario user = (Usuario) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        try {
            // AGREGAR EL USUARIO AL MODELO
            model.addAttribute("user", user);
            
            Cliente cliente = clienteRepository.findByUsuario(user);
            if (cliente == null) {
                cliente = crearDatosDemo(user);
            }

            CuentaBancaria cuentaPrincipal = cuentaBancariaRepository
                .findFirstByClienteOrderByFechaAperturaDesc(cliente);
                
            List<Transaccion> transacciones = null;
            if (cuentaPrincipal != null) {
                transacciones = transaccionRepository.findTop10ByCuentaOrderByFechaDesc(cuentaPrincipal);
            }

            model.addAttribute("cliente", cliente);
            model.addAttribute("cuentaPrincipal", cuentaPrincipal);
            model.addAttribute("transacciones", transacciones);
            model.addAttribute("titulo", "Dashboard - " + cliente.getNombres());

            return "banco/dashboard";
            
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/auth/login";
        }
    }

    private Cliente crearDatosDemo(Usuario user) {
        Cliente cliente = new Cliente();
        cliente.setCedula(user.getUsername());
        cliente.setNombres("Juan");
        cliente.setApellidos("Pérez");
        cliente.setEmail(user.getEmail());
        cliente.setUsuario(user);
        cliente = clienteRepository.save(cliente);

        CuentaBancaria cuenta = new CuentaBancaria();
        cuenta.setNumeroCuenta("001-123456-" + (System.currentTimeMillis() % 10000));
        cuenta.setTipoCuenta("AHORROS");
        cuenta.setSaldo(new BigDecimal("1500.00"));
        cuenta.setCliente(cliente);
        cuenta = cuentaBancariaRepository.save(cuenta);

        crearTransaccionesDemo(cuenta);
        return cliente;
    }

    private void crearTransaccionesDemo(CuentaBancaria cuenta) {
        String[] tipos = {"DEPOSITO", "RETIRO", "TRANSFERENCIA"};
        String[] descripciones = {
            "Depósito inicial", "Retiro en cajero", "Transferencia recibida",
            "Pago de servicios", "Compra en supermercado"
        };

        for (int i = 0; i < 5; i++) {
            Transaccion transaccion = new Transaccion();
            transaccion.setTipo(tipos[i % tipos.length]);
            transaccion.setMonto(new BigDecimal((i + 1) * 100));
            transaccion.setDescripcion(descripciones[i]);
            transaccion.setCuenta(cuenta);
            transaccionRepository.save(transaccion);
        }
    }
}