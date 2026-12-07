package com.example.bookit.booking;

import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking,Long>{
    @Query("""
    Select b from Booking b
        where b.space.id = :spaceId
            and b.bookingStatus =:bookingStatus
            and b.startTime < :to
            and b.endTime >= :from
        Order by b.startTime
    """)
    List<Booking> findOverlapping(@Param("spaceId") Long spaceId,
                                  @Param("bookingStatus") BookingStatus bookingStatus,
                                  @Param("from") Instant from,
                                  @Param("to") Instant to);
    @Query("""
           Select b from Booking b Join fetch b.space
               where b.user.id = :userId
               and b.endTime =:after
               Order by b.startTime
           """)
    List<Booking> findForUserEndingAfter(@Param("userId") Long userId,@Param("after") Instant after);

    @EntityGraph(attributePaths ={"user","space"})
    Page<Booking> findAllByOrderByStartTimeDesc (Pageable pageable);
}
