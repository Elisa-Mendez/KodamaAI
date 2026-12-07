package com.kodama.ai.service;

import com.kodama.ai.dto.request.SchoolInfoUpdateRequest;
import com.kodama.ai.dto.response.SchoolInfoResponse;
import com.kodama.ai.entity.SchoolInformation;
import com.kodama.ai.exception.ResourceNotFoundException;
import com.kodama.ai.mapper.KodamaMapper;
import com.kodama.ai.repository.SchoolInformationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SchoolInfoService {

    public static final String HUMAN_CONTACT_KEY = "HUMAN_CONTACT_CHANNEL";

    private final SchoolInformationRepository schoolInformationRepository;
    private final KodamaMapper mapper;

    public SchoolInfoService(SchoolInformationRepository schoolInformationRepository, KodamaMapper mapper) {
        this.schoolInformationRepository = schoolInformationRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<SchoolInfoResponse> getPublicSchoolInfo() {
        return schoolInformationRepository.findByConfiguredTrueOrderByDisplayOrderAscIdAsc()
                .stream()
                .map(mapper::toSchoolInfoResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SchoolInfoResponse> getAllSchoolInfo() {
        return schoolInformationRepository.findAllByOrderByDisplayOrderAscIdAsc()
                .stream()
                .map(mapper::toSchoolInfoResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<String> getConfiguredHumanContactChannel() {
        return schoolInformationRepository.findByInfoKey(HUMAN_CONTACT_KEY)
                .filter(SchoolInformation::isConfigured)
                .map(SchoolInformation::getContent)
                .filter(content -> content != null && !content.isBlank());
    }

    @Transactional
    public SchoolInfoResponse upsertSchoolInfo(SchoolInfoUpdateRequest request) {
        String normalizedKey = request.infoKey().trim().toUpperCase();
        SchoolInformation info = schoolInformationRepository.findByInfoKey(normalizedKey)
                .orElseGet(SchoolInformation::new);
        info.setInfoKey(normalizedKey);
        applyUpdate(info, request);
        return mapper.toSchoolInfoResponse(schoolInformationRepository.save(info));
    }

    @Transactional
    public SchoolInfoResponse updateById(Long id, SchoolInfoUpdateRequest request) {
        SchoolInformation info = schoolInformationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro de información escolar no encontrado con ID: " + id));
        applyUpdate(info, request);
        return mapper.toSchoolInfoResponse(schoolInformationRepository.save(info));
    }

    private void applyUpdate(SchoolInformation info, SchoolInfoUpdateRequest request) {
        info.setTitle(request.title().trim());
        String cleanContent = request.content() != null && !request.content().isBlank()
                ? request.content().trim()
                : null;
        info.setContent(cleanContent);
        info.setCategory(request.category().trim().toUpperCase());
        // Si no hay contenido, nunca marcar como configurado para evitar respuestas vacías o inconsistentes
        info.setConfigured(request.configured() && cleanContent != null);
        if (request.displayOrder() != null) {
            info.setDisplayOrder(request.displayOrder());
        } else if (info.getDisplayOrder() == null) {
            info.setDisplayOrder(10);
        }
    }
}
