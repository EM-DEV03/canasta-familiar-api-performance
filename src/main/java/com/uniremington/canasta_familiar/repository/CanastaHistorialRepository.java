package com.uniremington.canasta_familiar.repository;

import com.uniremington.canasta_familiar.model.CanastaHistorial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CanastaHistorialRepository extends JpaRepository<CanastaHistorial, Long> {

    List<CanastaHistorial> findAllByOrderByFechaEventoDescIdDesc();

    List<CanastaHistorial> findAllByCanastaIdOrderByFechaEventoDescIdDesc(Long canastaId);

    List<CanastaHistorial> findAllByCanastaIdIsNullOrderByIdAsc();
}
