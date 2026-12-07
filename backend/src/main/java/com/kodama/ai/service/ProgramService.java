package com.kodama.ai.service;

import com.kodama.ai.dto.request.ProgramRequest;
import com.kodama.ai.dto.response.ProgramResponse;
import com.kodama.ai.entity.Program;
import com.kodama.ai.entity.Schedule;
import com.kodama.ai.exception.ResourceNotFoundException;
import com.kodama.ai.mapper.KodamaMapper;
import com.kodama.ai.repository.ProgramRepository;
import com.kodama.ai.repository.ScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProgramService {

    private final ProgramRepository programRepository;
    private final ScheduleRepository scheduleRepository;
    private final KodamaMapper mapper;

    public ProgramService(ProgramRepository programRepository,
                          ScheduleRepository scheduleRepository,
                          KodamaMapper mapper) {
        this.programRepository = programRepository;
        this.scheduleRepository = scheduleRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<ProgramResponse> getPublicPrograms() {
        return programRepository.findByActiveTrueOrderByIdAsc()
                .stream()
                .map(program -> {
                    List<Schedule> schedules = scheduleRepository.findByProgramIdAndActiveTrueOrderByIdAsc(program.getId());
                    return mapper.toProgramResponse(program, schedules);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProgramResponse> getAllPrograms() {
        return programRepository.findAllByOrderByIdAsc()
                .stream()
                .map(program -> {
                    List<Schedule> schedules = scheduleRepository.findByProgramIdOrderByIdAsc(program.getId());
                    return mapper.toProgramResponse(program, schedules);
                })
                .toList();
    }

    @Transactional
    public ProgramResponse createProgram(ProgramRequest request) {
        Program program = new Program();
        applyRequest(program, request);
        Program saved = programRepository.save(program);
        return mapper.toProgramResponse(saved, List.of());
    }

    @Transactional
    public ProgramResponse updateProgram(Long id, ProgramRequest request) {
        Program program = programRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Programa no encontrado con ID: " + id));
        applyRequest(program, request);
        Program saved = programRepository.save(program);
        List<Schedule> schedules = scheduleRepository.findByProgramIdOrderByIdAsc(saved.getId());
        return mapper.toProgramResponse(saved, schedules);
    }

    @Transactional
    public void deleteProgram(Long id) {
        if (!programRepository.existsById(id)) {
            throw new ResourceNotFoundException("Programa no encontrado con ID: " + id);
        }
        programRepository.deleteById(id);
    }

    private void applyRequest(Program program, ProgramRequest request) {
        program.setName(request.name().trim());
        program.setDiscipline(request.discipline());
        program.setDescription(request.description().trim());
        program.setTargetAudience(request.targetAudience() != null ? request.targetAudience().trim() : null);
        program.setModality(request.modality() != null ? request.modality().trim() : null);
        program.setRequirements(request.requirements() != null ? request.requirements().trim() : null);
        program.setActive(request.active() == null || request.active());
    }
}
