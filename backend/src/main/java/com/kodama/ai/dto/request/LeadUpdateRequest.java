package com.kodama.ai.dto.request;

import com.kodama.ai.entity.LeadStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record LeadUpdateRequest(
        @Size(max = 120)
        String fullName,

        @Min(3)
        @Max(99)
        Integer interestedAge,

        @Size(max = 120)
        String guardianName,

        @Size(min = 7, max = 40)
        String phone,

        @Email
        @Size(max = 120)
        String email,

        @Size(max = 60)
        String disciplineInterest,

        @Size(max = 150)
        String previousExperience,

        @Size(max = 80)
        String modalityInterest,

        @Size(max = 1000)
        String comments,

        LeadStatus status
) {}
