package com.kodama.ai.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LeadCreateRequest(
        Long conversationId,

        @NotBlank(message = "El nombre completo es obligatorio.")
        @Size(max = 120, message = "El nombre no debe exceder 120 caracteres.")
        String fullName,

        @Min(value = 3, message = "La edad mínima válida es 3 años.")
        @Max(value = 99, message = "La edad máxima válida es 99 años.")
        Integer interestedAge,

        @Size(max = 120, message = "El nombre del padre o tutor no debe exceder 120 caracteres.")
        String guardianName,

        @NotBlank(message = "El teléfono de contacto es obligatorio.")
        @Size(min = 7, max = 40, message = "El teléfono debe tener entre 7 y 40 caracteres.")
        String phone,

        @Email(message = "El correo electrónico no tiene un formato válido.")
        @Size(max = 120, message = "El correo no debe exceder 120 caracteres.")
        String email,

        @NotBlank(message = "La disciplina de interés es obligatoria.")
        @Size(max = 60, message = "La disciplina no debe exceder 60 caracteres.")
        String disciplineInterest,

        @Size(max = 150, message = "La experiencia previa no debe exceder 150 caracteres.")
        String previousExperience,

        @Size(max = 80, message = "La modalidad no debe exceder 80 caracteres.")
        String modalityInterest,

        @Size(max = 1000, message = "Los comentarios no deben exceder 1000 caracteres.")
        String comments,

        @AssertTrue(message = "Es indispensable otorgar tu consentimiento antes de almacenar tus datos personales.")
        boolean consentGiven
) {}
