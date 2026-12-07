package com.kodama.ai.dto.response;

import java.util.List;

public record DashboardResponse(
        long totalConversations,
        long activeConversations,
        long escalatedConversations,
        long totalLeads,
        long newLeads,
        long pendingContactRequests,
        long activeFaqs,
        long activePrograms,
        long activeKnowledgeDocuments,
        boolean aiConfigured,
        List<ConversationSummaryResponse> recentConversations,
        List<LeadResponse> recentLeads,
        List<ContactRequestResponse> pendingContacts
) {}
