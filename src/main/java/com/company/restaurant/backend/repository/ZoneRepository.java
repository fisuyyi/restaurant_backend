package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.Zone;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
@Repository
public interface ZoneRepository extends JpaRepository<Zone, Long> {
    boolean existsByName(String name);
    Page<Zone> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query("SELECT z FROM Zone z WHERE SIZE(z.tables) > 0")
    Page<Zone> findWithTables(Pageable pageable);

    @Query("SELECT z FROM Zone z WHERE LOWER(z.name) LIKE LOWER(CONCAT('%', :name, '%')) AND SIZE(z.tables) > 0")
    Page<Zone> findWithTablesByName(@Param("name") String name, Pageable pageable);


}
