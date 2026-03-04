package com.dingyi.intelligentquery.repository;

import com.dingyi.intelligentquery.entity.Surgery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface SurgeryRepository extends JpaRepository<Surgery, Integer> {
    List<Surgery> findBySurgeryDateBetweenAndStatus(LocalDate start, LocalDate end, String status);
}
