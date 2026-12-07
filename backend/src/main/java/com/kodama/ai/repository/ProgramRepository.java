package com.kodama.ai.repository;

import com.kodama.ai.entity.DisciplineType;
import com.kodama.ai.entity.Program;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProgramRepository extends JpaRepository<Program, Long> {
    List<Program> findByActiveTrueOrderByIdAsc();
    List<Program> findAllByOrderByIdAsc();
    List<Program> findByDisciplineAndActiveTrue(DisciplineType discipline);
    long countByActiveTrue();
}
