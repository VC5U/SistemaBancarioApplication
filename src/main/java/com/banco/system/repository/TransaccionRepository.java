package com.banco.system.repository;

import com.banco.system.entity.CuentaBancaria;
import com.banco.system.entity.Transaccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {
    List<Transaccion> findTop10ByCuentaOrderByFechaDesc(CuentaBancaria cuenta);
}