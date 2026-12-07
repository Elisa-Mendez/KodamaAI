package com.kodama.ai.mapper;

import com.kodama.ai.dto.response.ContactRequestResponse;
import com.kodama.ai.dto.response.ConversationDetailResponse;
import com.kodama.ai.dto.response.ConversationSummaryResponse;
import com.kodama.ai.dto.response.FaqResponse;
import com.kodama.ai.dto.response.KnowledgeDocumentResponse;
import com.kodama.ai.dto.response.LeadResponse;
import com.kodama.ai.dto.response.MessageResponse;
import com.kodama.ai.dto.response.ProgramResponse;
import com.kodama.ai.dto.response.ScheduleResponse;
import com.kodama.ai.dto.response.SchoolInfoResponse;
import com.kodama.ai.dto.response.UserProfileResponse;
import com.kodama.ai.entity.ContactRequest;
import com.kodama.ai.entity.Conversation;
import com.kodama.ai.entity.Faq;
import com.kodama.ai.entity.KnowledgeDocument;
import com.kodama.ai.entity.Lead;
import com.kodama.ai.entity.Message;
import com.kodama.ai.entity.Program;
import com.kodama.ai.entity.Schedule;
import com.kodama.ai.entity.SchoolInformation;
import com.kodama.ai.security.CustomUserDetails;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class KodamaMapper {

    public UserProfileResponse toUserProfile(CustomUserDetails user) {
        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRoleName()
        );
    }

    public MessageResponse toMessageResponse(Message message) {
        return new MessageResponse(
                message.getId(),
                message.getSender(),
                message.getContent(),
                message.isAiGenerated(),
                message.getTokensUsed(),
                message.getCreatedAt()
        );
    }

    public ConversationSummaryResponse toConversationSummary(Conversation conversation, long messageCount, boolean hasLead) {
        return new ConversationSummaryResponse(
                conversation.getId(),
                conversation.getSessionToken(),
                conversation.getVisitorName(),
                conversation.getStatus(),
                conversation.isNeedsHumanAttention(),
                conversation.getSummary(),
                messageCount,
                hasLead,
                conversation.getCreatedAt(),
                conversation.getUpdatedAt()
        );
    }

    public ConversationDetailResponse toConversationDetail(Conversation conversation,
                                                           List<Message> messages,
                                                           List<Lead> leads,
                                                           List<ContactRequest> contactRequests) {
        return new ConversationDetailResponse(
                conversation.getId(),
                conversation.getSessionToken(),
                conversation.getVisitorName(),
                conversation.getStatus(),
                conversation.isNeedsHumanAttention(),
                conversation.getSummary(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt(),
                messages.stream().map(this::toMessageResponse).toList(),
                leads.stream().map(this::toLeadResponse).toList(),
                contactRequests.stream().map(this::toContactRequestResponse).toList()
        );
    }

    public LeadResponse toLeadResponse(Lead lead) {
        return new LeadResponse(
                lead.getId(),
                lead.getConversation() != null ? lead.getConversation().getId() : null,
                lead.getFullName(),
                lead.getInterestedAge(),
                lead.getGuardianName(),
                lead.getPhone(),
                lead.getEmail(),
                lead.getDisciplineInterest(),
                lead.getPreviousExperience(),
                lead.getModalityInterest(),
                lead.getComments(),
                lead.isConsentGiven(),
                lead.getConsentTimestamp(),
                lead.getStatus(),
                lead.getCreatedAt(),
                lead.getUpdatedAt()
        );
    }

    public FaqResponse toFaqResponse(Faq faq) {
        return new FaqResponse(
                faq.getId(),
                faq.getQuestion(),
                faq.getAnswer(),
                faq.getCategory(),
                faq.getKeywords(),
                faq.getPriority(),
                faq.isActive(),
                faq.getCreatedAt(),
                faq.getUpdatedAt()
        );
    }

    public SchoolInfoResponse toSchoolInfoResponse(SchoolInformation info) {
        return new SchoolInfoResponse(
                info.getId(),
                info.getInfoKey(),
                info.getTitle(),
                info.getContent(),
                info.getCategory(),
                info.isConfigured(),
                info.getDisplayOrder(),
                info.getCreatedAt(),
                info.getUpdatedAt()
        );
    }

    public ScheduleResponse toScheduleResponse(Schedule schedule) {
        return new ScheduleResponse(
                schedule.getId(),
                schedule.getProgram().getId(),
                schedule.getDayOfWeek(),
                schedule.getStartTime(),
                schedule.getEndTime(),
                schedule.getModality(),
                schedule.getNotes(),
                schedule.isActive(),
                schedule.getCreatedAt(),
                schedule.getUpdatedAt()
        );
    }

    public ProgramResponse toProgramResponse(Program program, List<Schedule> schedules) {
        return new ProgramResponse(
                program.getId(),
                program.getName(),
                program.getDiscipline(),
                program.getDescription(),
                program.getTargetAudience(),
                program.getModality(),
                program.getRequirements(),
                program.isActive(),
                schedules.stream().map(this::toScheduleResponse).toList(),
                program.getCreatedAt(),
                program.getUpdatedAt()
        );
    }

    public KnowledgeDocumentResponse toKnowledgeDocumentResponse(KnowledgeDocument doc) {
        return new KnowledgeDocumentResponse(
                doc.getId(),
                doc.getTitle(),
                doc.getCategory(),
                doc.getContent(),
                doc.getTags(),
                doc.isActive(),
                doc.getCreatedAt(),
                doc.getUpdatedAt()
        );
    }

    public ContactRequestResponse toContactRequestResponse(ContactRequest request) {
        return new ContactRequestResponse(
                request.getId(),
                request.getConversation() != null ? request.getConversation().getId() : null,
                request.getRequesterName(),
                request.getContactInfo(),
                request.getReason(),
                request.getPreferredChannel(),
                request.getStatus(),
                request.getAdminNotes(),
                request.getCreatedAt(),
                request.getUpdatedAt()
        );
    }
}
