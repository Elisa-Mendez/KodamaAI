package com.kodama.ai.repository;

import com.kodama.ai.entity.SchoolInformation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SchoolInformationRepository extends JpaRepository<SchoolInformation, Long> {
    Optional<SchoolInformation> findByInfoKey(String infoKey);
    List<SchoolInformation> findAllByOrderByDisplayOrderAscIdAsc();
    List<SchoolInformation> findByConfiguredTrueOrderByDisplayOrderAscIdAsc();
}
