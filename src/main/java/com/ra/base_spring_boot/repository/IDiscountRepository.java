package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.Discount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


@Repository
public interface IDiscountRepository extends JpaRepository<Discount, Long>{
    @Query("SELECT d FROM Discount d WHERE d.isDeleted = false")
    Page<Discount> findAllActive(Pageable pageable);
    Discount findByCodeAndIsDeletedFalse(String code);
}
