package com.kodama.ai.repository;

import com.kodama.ai.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByProgramIdAndActiveTrueOrderByIdAsc(Long programId);
    List<Schedule> findByProgramIdOrderByIdAsc(Long programId);
}
