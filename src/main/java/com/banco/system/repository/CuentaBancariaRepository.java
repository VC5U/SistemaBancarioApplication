package com.banco.system.repository;

import com.banco.system.entity.Cliente;
import com.banco.system.entity.CuentaBancaria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CuentaBancariaRepository extends JpaRepository<CuentaBancaria, Long> {
    CuentaBancaria findFirstByClienteOrderByFechaAperturaDesc(Cliente cliente);
}