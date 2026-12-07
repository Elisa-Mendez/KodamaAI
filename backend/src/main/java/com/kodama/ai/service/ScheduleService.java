package com.kodama.ai.service;

import com.kodama.ai.dto.request.ScheduleRequest;
import com.kodama.ai.dto.response.ScheduleResponse;
import com.kodama.ai.entity.Program;
import com.kodama.ai.entity.Schedule;
import com.kodama.ai.exception.BusinessException;
import com.kodama.ai.exception.ResourceNotFoundException;
import com.kodama.ai.mapper.KodamaMapper;
import com.kodama.ai.repository.ProgramRepository;
import com.kodama.ai.repository.ScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final ProgramRepository programRepository;
    private final KodamaMapper mapper;

    public ScheduleService(ScheduleRepository scheduleRepository,
                           ProgramRepository programRepository,
                           KodamaMapper mapper) {
        this.scheduleRepository = scheduleRepository;
        this.programRepository = programRepository;
        this.mapper = mapper;
    }

    @Transactional
    public ScheduleResponse createSchedule(Long programId, ScheduleRequest request) {
        validateTimeRange(request);
        Program program = programRepository.findById(programId)
                .orElseThrow(() -> new ResourceNotFoundException("Programa no encontrado con ID: " + programId));
        Schedule schedule = new Schedule();
        schedule.setProgram(program);
        applyRequest(schedule, request);
        return mapper.toScheduleResponse(scheduleRepository.save(schedule));
    }

    @Transactional
    public ScheduleResponse updateSchedule(Long id, ScheduleRequest request) {
        validateTimeRange(request);
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Horario no encontrado con ID: " + id));
        applyRequest(schedule, request);
        return mapper.toScheduleResponse(scheduleRepository.save(schedule));
    }

    @Transactional
    public void deleteSchedule(Long id) {
        if (!scheduleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Horario no encontrado con ID: " + id);
        }
        scheduleRepository.deleteById(id);
    }

    private void validateTimeRange(ScheduleRequest request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new BusinessException("La hora de fin debe ser posterior a la hora de inicio.");
        }
    }

    private void applyRequest(Schedule schedule, ScheduleRequest request) {
        schedule.setDayOfWeek(request.dayOfWeek().trim());
        schedule.setStartTime(request.startTime());
        schedule.setEndTime(request.endTime());
        schedule.setModality(request.modality() != null ? request.modality().trim() : null);
        schedule.setNotes(request.notes() != null ? request.notes().trim() : null);
        schedule.setActive(request.active() == null || request.active());
    }
}
