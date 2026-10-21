package org.flight.backend.repository;

import org.flight.backend.model.Airport;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AirportRepository extends JpaRepository<Airport, String> {

    @Query("""
            select a from Airport a
            where lower(a.iataCode) = lower(:term)
               or lower(a.city) like lower(concat(:term, '%'))
               or lower(a.name) like lower(concat('%', :term, '%'))
               or lower(a.country) like lower(concat(:term, '%'))
            order by case when lower(a.iataCode) = lower(:term) then 0 else 1 end, a.city
            """)
    List<Airport> search(@Param("term") String term);

    List<Airport> findAllByOrderByCityAsc();
}
