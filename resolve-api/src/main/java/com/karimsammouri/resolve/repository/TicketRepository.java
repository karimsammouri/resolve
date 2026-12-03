package com.karimsammouri.resolve.repository;

import com.karimsammouri.resolve.entity.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Optional<Ticket> findByIdAndOrganization_Id(Long ticketId, Long organizationId);

    @EntityGraph(attributePaths = "assignedAgent")
    Page<Ticket> findByOrganization_Id(Long organizationId, Pageable pageable);

    @EntityGraph(attributePaths = "assignedAgent")
    @Query("""
            SELECT t
            FROM Ticket t
            WHERE t.organization.id = :organizationId
                    AND (LOWER(t.subject) LIKE CONCAT('%', :search, '%') ESCAPE '!'
                         OR LOWER(t.customerName) LIKE CONCAT('%', :search, '%') ESCAPE '!'
                         OR LOWER(t.customerEmail) LIKE CONCAT('%', :search, '%') ESCAPE '!')
           """)
    Page<Ticket> findByOrganization_IdAndSearch(Long organizationId, String search, Pageable pageable);
}
