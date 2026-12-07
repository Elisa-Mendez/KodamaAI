package com.kodama.ai.repository;

import com.kodama.ai.entity.SchoolInformation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class SchemaAndRepositoryTest {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private SchoolInformationRepository schoolInformationRepository;

    @Autowired
    private FaqRepository faqRepository;

    @Autowired
    private ProgramRepository programRepository;

    @Autowired
    private KnowledgeDocumentRepository knowledgeDocumentRepository;

    @Test
    void flywayMigrationsAndHibernateSchemaValidationShouldSucceed() {
        assertThat(roleRepository.findByName("ROLE_ADMIN")).isPresent();
        assertThat(roleRepository.findByName("ROLE_STAFF")).isPresent();

        List<SchoolInformation> allInfo = schoolInformationRepository.findAllByOrderByDisplayOrderAscIdAsc();
        assertThat(allInfo).hasSizeGreaterThanOrEqualTo(9);

        // Verify sensitive school info is NOT invented by default
        SchoolInformation pricing = schoolInformationRepository.findByInfoKey("PRICING_INFO").orElseThrow();
        assertThat(pricing.isConfigured()).isFalse();
        assertThat(pricing.getContent()).isNull();

        SchoolInformation contact = schoolInformationRepository.findByInfoKey("HUMAN_CONTACT_CHANNEL").orElseThrow();
        assertThat(contact.isConfigured()).isFalse();

        assertThat(faqRepository.findByActiveTrueOrderByPriorityDescIdAsc()).hasSizeGreaterThanOrEqualTo(6);
        assertThat(programRepository.findByActiveTrueOrderByIdAsc()).hasSizeGreaterThanOrEqualTo(2);
        assertThat(knowledgeDocumentRepository.findByActiveTrueOrderByIdAsc()).hasSizeGreaterThanOrEqualTo(3);
    }
}
