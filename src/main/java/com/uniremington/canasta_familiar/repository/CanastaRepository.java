package com.uniremington.canasta_familiar.repository;

import com.uniremington.canasta_familiar.model.Canasta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CanastaRepository extends JpaRepository<Canasta, Long> {

    Optional<Canasta> findByNombreIgnoreCase(String nombre);

    List<Canasta> findAllByOrderByNombreAsc();
}
