package com.kodama.ai.repository;

import com.kodama.ai.entity.Faq;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FaqRepository extends JpaRepository<Faq, Long> {
    List<Faq> findByActiveTrueOrderByPriorityDescIdAsc();
    List<Faq> findAllByOrderByPriorityDescIdAsc();
    long countByActiveTrue();
}
