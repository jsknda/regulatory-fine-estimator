package com.internship.tool.repository;

import com.internship.tool.entity.RegulatoryFine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RegulatoryFineRepository extends JpaRepository<RegulatoryFine, Long> {
    Page<RegulatoryFine> findByDeletedFalse(Pageable pageable);
    Page<RegulatoryFine> findByDeletedFalseAndStatus(String status, Pageable pageable);

    @Query("""
        select f from RegulatoryFine f
        where f.deleted = false
        and (lower(f.companyName) like lower(concat('%', :q, '%'))
          or lower(f.regulation) like lower(concat('%', :q, '%'))
          or lower(f.violationType) like lower(concat('%', :q, '%')))
        """)
    Page<RegulatoryFine> searchText(@Param("q") String q, Pageable pageable);

    @Query("""
        select f from RegulatoryFine f
        where f.deleted = false
        and f.status = :status
        and (lower(f.companyName) like lower(concat('%', :q, '%'))
          or lower(f.regulation) like lower(concat('%', :q, '%'))
          or lower(f.violationType) like lower(concat('%', :q, '%')))
        """)
    Page<RegulatoryFine> searchTextAndStatus(@Param("q") String q, @Param("status") String status, Pageable pageable);

    long countByDeletedFalse();
    long countByDeletedFalseAndStatus(String status);
}
