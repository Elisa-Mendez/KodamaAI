package com.kodama.ai.service;

import com.kodama.ai.dto.request.FaqRequest;
import com.kodama.ai.dto.response.FaqResponse;
import com.kodama.ai.entity.Faq;
import com.kodama.ai.exception.ResourceNotFoundException;
import com.kodama.ai.mapper.KodamaMapper;
import com.kodama.ai.repository.FaqRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FaqService {

    private final FaqRepository faqRepository;
    private final KodamaMapper mapper;

    public FaqService(FaqRepository faqRepository, KodamaMapper mapper) {
        this.faqRepository = faqRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<FaqResponse> getPublicFaqs() {
        return faqRepository.findByActiveTrueOrderByPriorityDescIdAsc()
                .stream()
                .map(mapper::toFaqResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FaqResponse> getAllFaqs() {
        return faqRepository.findAllByOrderByPriorityDescIdAsc()
                .stream()
                .map(mapper::toFaqResponse)
                .toList();
    }

    @Transactional
    public FaqResponse createFaq(FaqRequest request) {
        Faq faq = new Faq();
        applyRequest(faq, request);
        return mapper.toFaqResponse(faqRepository.save(faq));
    }

    @Transactional
    public FaqResponse updateFaq(Long id, FaqRequest request) {
        Faq faq = faqRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pregunta frecuente no encontrada con ID: " + id));
        applyRequest(faq, request);
        return mapper.toFaqResponse(faqRepository.save(faq));
    }

    @Transactional
    public void deleteFaq(Long id) {
        if (!faqRepository.existsById(id)) {
            throw new ResourceNotFoundException("Pregunta frecuente no encontrada con ID: " + id);
        }
        faqRepository.deleteById(id);
    }

    private void applyRequest(Faq faq, FaqRequest request) {
        faq.setQuestion(request.question().trim());
        faq.setAnswer(request.answer().trim());
        faq.setCategory(request.category().trim().toUpperCase());
        faq.setKeywords(request.keywords() != null ? request.keywords().trim() : null);
        faq.setPriority(request.priority() != null ? request.priority() : 1);
        faq.setActive(request.active() == null || request.active());
    }
}
