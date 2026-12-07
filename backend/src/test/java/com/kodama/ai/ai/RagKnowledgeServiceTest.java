package com.kodama.ai.ai;

import com.kodama.ai.entity.DisciplineType;
import com.kodama.ai.entity.Faq;
import com.kodama.ai.entity.KnowledgeDocument;
import com.kodama.ai.entity.Program;
import com.kodama.ai.entity.SchoolInformation;
import com.kodama.ai.repository.FaqRepository;
import com.kodama.ai.repository.KnowledgeDocumentRepository;
import com.kodama.ai.repository.ProgramRepository;
import com.kodama.ai.repository.ScheduleRepository;
import com.kodama.ai.repository.SchoolInformationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RagKnowledgeServiceTest {

    @Mock
    private FaqRepository faqRepository;
    @Mock
    private SchoolInformationRepository schoolInformationRepository;
    @Mock
    private ProgramRepository programRepository;
    @Mock
    private ScheduleRepository scheduleRepository;
    @Mock
    private KnowledgeDocumentRepository knowledgeDocumentRepository;

    private RagKnowledgeService ragService;

    @BeforeEach
    void setUp() {
        ragService = new RagKnowledgeService(
                faqRepository,
                schoolInformationRepository,
                programRepository,
                scheduleRepository,
                knowledgeDocumentRepository
        );
    }

    @Test
    void retrieveContextShouldMarkUnconfiguredSchoolInfoAndMatchPriorityFaq() {
        Faq faq = new Faq();
        faq.setId(1L);
        faq.setQuestion("¿Cuál es la diferencia entre Taekwondo y Karate-Do?");
        faq.setAnswer("Ambas son artes marciales tradicionales de gran valor formativo.");
        faq.setKeywords("diferencia,taekwondo,karate,karate-do");
        faq.setPriority(10);
        faq.setActive(true);

        SchoolInformation unconfiguredPrice = new SchoolInformation();
        unconfiguredPrice.setInfoKey("PRICING_INFO");
        unconfiguredPrice.setTitle("Costos y mensualidades");
        unconfiguredPrice.setConfigured(false);
        unconfiguredPrice.setContent(null);

        Program tkd = new Program();
        tkd.setId(1L);
        tkd.setName("Formación en Taekwondo");
        tkd.setDiscipline(DisciplineType.TAEKWONDO);
        tkd.setDescription("Programa formativo");
        tkd.setActive(true);

        KnowledgeDocument doc = new KnowledgeDocument();
        doc.setTitle("Filosofía KODAMA");
        doc.setCategory("INSTITUCIONAL");
        doc.setContent("Disciplina y respeto.");
        doc.setTags("valores,respeto");
        doc.setActive(true);

        when(faqRepository.findByActiveTrueOrderByPriorityDescIdAsc()).thenReturn(List.of(faq));
        when(schoolInformationRepository.findAllByOrderByDisplayOrderAscIdAsc()).thenReturn(List.of(unconfiguredPrice));
        when(programRepository.findByActiveTrueOrderByIdAsc()).thenReturn(List.of(tkd));
        when(scheduleRepository.findByProgramIdAndActiveTrueOrderByIdAsc(1L)).thenReturn(List.of());
        when(knowledgeDocumentRepository.findByActiveTrueOrderByIdAsc()).thenReturn(List.of(doc));

        RagKnowledgeService.RagContext context = ragService.retrieveContext("diferencia entre taekwondo y karate");

        assertThat(context.strongFaqMatch()).isPresent();
        assertThat(context.formattedContext())
                .contains("FUENTE PRIORITARIA 1")
                .contains("PRICING_INFO")
                .contains("[NO CONFIGURADO — NO INVENTAR")
                .contains("Horarios: [NO CONFIGURADOS");
    }
}
