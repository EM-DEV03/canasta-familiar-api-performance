package com.uniremington.canasta_familiar.repository;

import com.uniremington.canasta_familiar.model.ItemCanasta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemCanastaRepository extends JpaRepository<ItemCanasta, Long> {

    List<ItemCanasta> findAllByCanastaIdOrderByIdAsc(Long canastaId);

    List<ItemCanasta> findTop3ByCanastaIdOrderByPrecioDesc(Long canastaId);

    long countByCanastaId(Long canastaId);

    List<ItemCanasta> findAllByCanastaIsNullOrderByIdAsc();

    List<ItemCanasta> findTop3ByCanastaIsNullOrderByPrecioDesc();

    long countByCanastaIsNull();
}
