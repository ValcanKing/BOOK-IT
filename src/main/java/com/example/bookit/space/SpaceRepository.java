package com.example.bookit.space;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpaceRepository extends JpaRepository<Space,Long>{
    boolean existsByNameIgnoreCase(String name);

    List<Space> findByActiveTrueAndCapacityGreaterThanEqualOrderByNameAsc(int minCapacity);

    List<Space> findByActiveTrueAndTypeAndCapacityGreaterThanEqualOrderByNameAsc(SpaceType type ,int minCapacity);

    
}
