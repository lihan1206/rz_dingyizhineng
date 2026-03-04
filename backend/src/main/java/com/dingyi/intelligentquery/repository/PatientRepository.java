package com.dingyi.intelligentquery.repository;

import com.dingyi.intelligentquery.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Integer> {
    List<Patient> findByNameContainingOrIdCardContaining(String name, String idCard);
}
