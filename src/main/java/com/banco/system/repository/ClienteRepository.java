package com.banco.system.repository;

import com.banco.system.entity.Cliente;
import com.banco.system.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Cliente findByUsuario(Usuario usuario);
    Cliente findByCedula(String cedula);
}