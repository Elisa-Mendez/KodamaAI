package com.kodama.ai.ai;

import com.kodama.ai.entity.Faq;
import com.kodama.ai.entity.KnowledgeDocument;
import com.kodama.ai.entity.Program;
import com.kodama.ai.entity.Schedule;
import com.kodama.ai.entity.SchoolInformation;
import com.kodama.ai.repository.FaqRepository;
import com.kodama.ai.repository.KnowledgeDocumentRepository;
import com.kodama.ai.repository.ProgramRepository;
import com.kodama.ai.repository.ScheduleRepository;
import com.kodama.ai.repository.SchoolInformationRepository;
import com.kodama.ai.service.SchoolInfoService;
import com.kodama.ai.util.TextNormalizationUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class RagKnowledgeService {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final FaqRepository faqRepository;
    private final SchoolInformationRepository schoolInformationRepository;
    private final ProgramRepository programRepository;
    private final ScheduleRepository scheduleRepository;
    private final KnowledgeDocumentRepository knowledgeDocumentRepository;

    public RagKnowledgeService(FaqRepository faqRepository,
                               SchoolInformationRepository schoolInformationRepository,
                               ProgramRepository programRepository,
                               ScheduleRepository scheduleRepository,
                               KnowledgeDocumentRepository knowledgeDocumentRepository) {
        this.faqRepository = faqRepository;
        this.schoolInformationRepository = schoolInformationRepository;
        this.programRepository = programRepository;
        this.scheduleRepository = scheduleRepository;
        this.knowledgeDocumentRepository = knowledgeDocumentRepository;
    }

    @Transactional(readOnly = true)
    public RagContext retrieveContext(String userQuery) {
        Set<String> queryTokens = TextNormalizationUtil.tokenizeMeaningful(userQuery);
        String normalizedQuery = TextNormalizationUtil.normalize(userQuery);

        List<Faq> activeFaqs = faqRepository.findByActiveTrueOrderByPriorityDescIdAsc();
        List<ScoredItem<Faq>> rankedFaqs = activeFaqs.stream()
                .map(faq -> new ScoredItem<>(faq, scoreFaq(faq, queryTokens, normalizedQuery)))
                .sorted(Comparator.comparingInt(ScoredItem<Faq>::score).reversed()
                        .thenComparing(item -> item.item().getPriority(), Comparator.reverseOrder()))
                .toList();

        Optional<Faq> strongFaqMatch = rankedFaqs.stream()
                .filter(s -> s.score() >= 4)
                .map(ScoredItem::item)
                .findFirst();

        List<Faq> topFaqs = rankedFaqs.stream()
                .limit(5)
                .map(ScoredItem::item)
                .toList();

        List<SchoolInformation> allSchoolInfo = schoolInformationRepository.findAllByOrderByDisplayOrderAscIdAsc();
        String humanContactChannel = allSchoolInfo.stream()
                .filter(info -> SchoolInfoService.HUMAN_CONTACT_KEY.equals(info.getInfoKey()))
                .filter(SchoolInformation::isConfigured)
                .map(SchoolInformation::getContent)
                .filter(c -> c != null && !c.isBlank())
                .findFirst()
                .orElse(null);

        List<Program> activePrograms = programRepository.findByActiveTrueOrderByIdAsc();

        List<KnowledgeDocument> activeDocs = knowledgeDocumentRepository.findByActiveTrueOrderByIdAsc();
        List<KnowledgeDocument> topDocs = activeDocs.stream()
                .map(doc -> new ScoredItem<>(doc, scoreDocument(doc, queryTokens, normalizedQuery)))
                .sorted(Comparator.comparingInt(ScoredItem<KnowledgeDocument>::score).reversed())
                .limit(4)
                .map(ScoredItem::item)
                .toList();

        StringBuilder sb = new StringBuilder();
        sb.append("=== FUENTE PRIORITARIA 1: PREGUNTAS FRECUENTES OFICIALES DE KODAMA ===\n");
        if (topFaqs.isEmpty()) {
            sb.append("(Sin preguntas frecuentes registradas)\n");
        } else {
            for (Faq faq : topFaqs) {
                sb.append("- P: ").append(faq.getQuestion()).append("\n");
                sb.append("  R: ").append(faq.getAnswer()).append("\n");
            }
        }

        sb.append("\n=== FUENTE 2: INFORMACIÓN INSTITUCIONAL CONFIGURABLE ===\n");
        for (SchoolInformation info : allSchoolInfo) {
            if (info.isConfigured() && info.getContent() != null && !info.getContent().isBlank()) {
                sb.append("- [").append(info.getInfoKey()).append("] ")
                        .append(info.getTitle()).append(": ")
                        .append(info.getContent()).append("\n");
            } else {
                sb.append("- [").append(info.getInfoKey()).append("] ")
                        .append(info.getTitle())
                        .append(": [NO CONFIGURADO — NO INVENTAR; INDICAR QUE REQUIERE CONFIRMACIÓN DE LA ESCUELA]\n");
            }
        }

        sb.append("\n=== FUENTE 3: DISCIPLINAS, PROGRAMAS Y HORARIOS ===\n");
        if (activePrograms.isEmpty()) {
            sb.append("(Sin programas configurados)\n");
        } else {
            for (Program program : activePrograms) {
                sb.append("- Programa: ").append(program.getName())
                        .append(" (Disciplina: ").append(program.getDiscipline()).append(")\n")
                        .append("  Descripción: ").append(program.getDescription()).append("\n");
                if (program.getTargetAudience() != null && !program.getTargetAudience().isBlank()) {
                    sb.append("  Público objetivo: ").append(program.getTargetAudience()).append("\n");
                }
                if (program.getModality() != null && !program.getModality().isBlank()) {
                    sb.append("  Modalidad: ").append(program.getModality()).append("\n");
                }
                if (program.getRequirements() != null && !program.getRequirements().isBlank()) {
                    sb.append("  Requisitos: ").append(program.getRequirements()).append("\n");
                }
                List<Schedule> schedules = scheduleRepository.findByProgramIdAndActiveTrueOrderByIdAsc(program.getId());
                if (schedules.isEmpty()) {
                    sb.append("  Horarios: [NO CONFIGURADOS — REQUIEREN CONFIRMACIÓN DE LA ESCUELA]\n");
                } else {
                    sb.append("  Horarios vigentes:\n");
                    for (Schedule s : schedules) {
                        sb.append("    * ").append(s.getDayOfWeek())
                                .append(" de ").append(s.getStartTime().format(TIME_FMT))
                                .append(" a ").append(s.getEndTime().format(TIME_FMT));
                        if (s.getModality() != null && !s.getModality().isBlank()) {
                            sb.append(" (").append(s.getModality()).append(")");
                        }
                        if (s.getNotes() != null && !s.getNotes().isBlank()) {
                            sb.append(" — ").append(s.getNotes());
                        }
                        sb.append("\n");
                    }
                }
            }
        }

        sb.append("\n=== FUENTE 4: DOCUMENTOS DE CONOCIMIENTO DE KODAMA ===\n");
        if (topDocs.isEmpty()) {
            sb.append("(Sin documentos adicionales)\n");
        } else {
            for (KnowledgeDocument doc : topDocs) {
                sb.append("- [").append(doc.getCategory()).append("] ")
                        .append(doc.getTitle()).append(": ")
                        .append(doc.getContent()).append("\n");
            }
        }

        return new RagContext(sb.toString(), strongFaqMatch, humanContactChannel);
    }

    private int scoreFaq(Faq faq, Set<String> queryTokens, String normalizedQuery) {
        if (queryTokens.isEmpty()) {
            return 0;
        }
        int score = 0;
        String questionNorm = TextNormalizationUtil.normalize(faq.getQuestion());
        String keywordsNorm = TextNormalizationUtil.normalize(faq.getKeywords());
        String answerNorm = TextNormalizationUtil.normalize(faq.getAnswer());

        if (!normalizedQuery.isEmpty() && questionNorm.contains(normalizedQuery)) {
            score += 6;
        }
        for (String token : queryTokens) {
            if (keywordsNorm.contains(token)) {
                score += 3;
            }
            if (questionNorm.contains(token)) {
                score += 2;
            }
            if (answerNorm.contains(token)) {
                score += 1;
            }
        }
        return score;
    }

    private int scoreDocument(KnowledgeDocument doc, Set<String> queryTokens, String normalizedQuery) {
        if (queryTokens.isEmpty()) {
            return 0;
        }
        int score = 0;
        String titleNorm = TextNormalizationUtil.normalize(doc.getTitle());
        String tagsNorm = TextNormalizationUtil.normalize(doc.getTags());
        String contentNorm = TextNormalizationUtil.normalize(doc.getContent());

        if (!normalizedQuery.isEmpty() && titleNorm.contains(normalizedQuery)) {
            score += 4;
        }
        for (String token : queryTokens) {
            if (tagsNorm.contains(token)) {
                score += 3;
            }
            if (titleNorm.contains(token)) {
                score += 2;
            }
            if (contentNorm.contains(token)) {
                score += 1;
            }
        }
        return score;
    }

    private record ScoredItem<T>(T item, int score) {}

    public record RagContext(
            String formattedContext,
            Optional<Faq> strongFaqMatch,
            String humanContactChannel
    ) {}
}
