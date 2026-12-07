/**
 * KODAMA AI — Controlador de la Interfaz del Chatbot
 */

(() => {
    const STORAGE_CONV_ID = 'kodama_conversation_id';
    const STORAGE_SESSION = 'kodama_session_token';

    const DEFAULT_SUGGESTIONS = [
        '¿Qué es la Escuela de Artes Marciales KODAMA?',
        '¿Cuál es la diferencia entre Taekwondo y Karate-Do?',
        'Busco clases para mi hijo, ¿me pueden orientar?',
        'Nunca he practicado artes marciales, ¿puedo empezar?',
        'Quiero información para inscribirme'
    ];

    const WELCOME_MESSAGE =
        '¡Hola! Bienvenido a KODAMA AI, el asistente virtual de la Escuela de Artes Marciales KODAMA.\n\n' +
        'Con gusto puedo orientarte sobre nuestras disciplinas (Taekwondo y Karate-Do), resolver dudas generales para principiantes, padres o alumnos, y ayudarte a conectar con nuestro equipo administrativo.\n\n' +
        '¿En qué puedo acompañarte hoy?';

    const state = {
        conversationId: Number(sessionStorage.getItem(STORAGE_CONV_ID)) || null,
        sessionToken: sessionStorage.getItem(STORAGE_SESSION) || null,
        isSending: false,
        humanContactChannel: null
    };

    const el = {
        sidebar: document.getElementById('dojoSidebar'),
        sidebarOverlay: document.getElementById('sidebarOverlay'),
        mobileMenuBtn: document.getElementById('mobileMenuBtn'),
        statusDot: document.getElementById('connectionDot'),
        statusText: document.getElementById('connectionText'),
        messagesContainer: document.getElementById('chatMessages'),
        suggestedBar: document.getElementById('suggestedBar'),
        contextBanner: document.getElementById('contextBanner'),
        contextBannerText: document.getElementById('contextBannerText'),
        composerForm: document.getElementById('composerForm'),
        messageInput: document.getElementById('messageInput'),
        sendBtn: document.getElementById('sendBtn'),
        charCount: document.getElementById('charCount'),
        newChatBtn: document.getElementById('newChatBtn'),
        schoolInfoList: document.getElementById('sidebarSchoolInfo'),
        programsList: document.getElementById('sidebarPrograms'),
        quickFaqsList: document.getElementById('sidebarFaqs'),
        toastContainer: document.getElementById('toastContainer'),

        // Modales
        leadModal: document.getElementById('leadModal'),
        leadForm: document.getElementById('leadForm'),
        leadAlert: document.getElementById('leadAlert'),
        leadAgeInput: document.getElementById('leadAge'),
        guardianGroup: document.getElementById('guardianGroup'),
        guardianInput: document.getElementById('leadGuardian'),

        contactModal: document.getElementById('contactModal'),
        contactForm: document.getElementById('contactForm'),
        contactAlert: document.getElementById('contactAlert'),
        officialChannelNotice: document.getElementById('officialChannelNotice')
    };

    function init() {
        bindEvents();
        checkHealth();
        setInterval(checkHealth, 30000);
        loadSidebarContent();
        restoreOrStartConversation();
    }

    function bindEvents() {
        // Drawer móvil
        el.mobileMenuBtn.addEventListener('click', toggleSidebar);
        el.sidebarOverlay.addEventListener('click', closeSidebar);

        // Envío de mensajes
        el.composerForm.addEventListener('submit', (e) => {
            e.preventDefault();
            submitUserMessage(el.messageInput.value);
        });

        el.messageInput.addEventListener('input', () => {
            el.charCount.textContent = `${el.messageInput.value.length} / 1000`;
            autoResizeTextarea(el.messageInput);
        });

        el.messageInput.addEventListener('keydown', (e) => {
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                submitUserMessage(el.messageInput.value);
            }
        });

        el.newChatBtn.addEventListener('click', startNewConversation);

        // Botones de modales
        document.querySelectorAll('[data-open-modal]').forEach((btn) => {
            btn.addEventListener('click', () => {
                closeSidebar();
                openModal(btn.getAttribute('data-open-modal'));
            });
        });

        document.querySelectorAll('[data-close-modal]').forEach((btn) => {
            btn.addEventListener('click', () => closeModal(btn.getAttribute('data-close-modal')));
        });

        [el.leadModal, el.contactModal].forEach((modal) => {
            modal.addEventListener('click', (e) => {
                if (e.target === modal) modal.classList.remove('open');
            });
        });

        // Campo tutor dinámico cuando el interesado es menor de edad
        el.leadAgeInput.addEventListener('input', updateGuardianRequirement);

        el.leadForm.addEventListener('submit', handleLeadSubmit);
        el.contactForm.addEventListener('submit', handleContactSubmit);
    }

    function toggleSidebar() {
        el.sidebar.classList.toggle('open');
        el.sidebarOverlay.classList.toggle('open');
    }

    function closeSidebar() {
        el.sidebar.classList.remove('open');
        el.sidebarOverlay.classList.remove('open');
    }

    function openModal(id) {
        const modal = document.getElementById(id);
        if (!modal) return;
        if (id === 'contactModal') {
            renderOfficialChannelNotice();
        }
        modal.classList.add('open');
    }

    function closeModal(id) {
        const modal = document.getElementById(id);
        if (modal) modal.classList.remove('open');
    }

    function updateGuardianRequirement() {
        const ageVal = parseInt(el.leadAgeInput.value, 10);
        const isMinor = !Number.isNaN(ageVal) && ageVal < 18;
        el.guardianInput.required = isMinor;
        const label = el.guardianGroup.querySelector('label');
        label.textContent = isMinor
            ? 'Nombre del padre, madre o tutor * (obligatorio para menores)'
            : 'Nombre del padre o tutor (solo si aplica para un menor)';
    }

    async function checkHealth() {
        try {
            const health = await KodamaApi.getHealth();
            if (health?.status === 'UP') {
                if (health.aiConfigured) {
                    setConnectionStatus('online', 'En línea · Asistente IA activo');
                } else {
                    setConnectionStatus('limited', 'Conectado · Modo guiado (IA pendiente de clave)');
                }
            } else {
                setConnectionStatus('offline', 'Servicio no disponible');
            }
        } catch {
            setConnectionStatus('offline', 'Sin conexión con el servidor');
        }
    }

    function setConnectionStatus(stateClass, text) {
        el.statusDot.className = `status-dot ${stateClass}`;
        el.statusText.textContent = text;
    }

    async function loadSidebarContent() {
        // Información institucional configurada
        try {
            const infoItems = await KodamaApi.getPublicSchoolInfo();
            el.schoolInfoList.innerHTML = '';
            const channelEntry = infoItems.find((i) => i.infoKey === 'HUMAN_CONTACT_CHANNEL');
            if (channelEntry?.content) {
                state.humanContactChannel = channelEntry.content;
            }
            const visibleItems = infoItems.filter((i) => i.infoKey !== 'HUMAN_CONTACT_CHANNEL').slice(0, 3);
            if (visibleItems.length === 0) {
                el.schoolInfoList.innerHTML = '<div class="info-pill-card"><p>Información institucional configurable desde el panel administrativo.</p></div>';
            } else {
                visibleItems.forEach((item) => {
                    const card = document.createElement('div');
                    card.className = 'info-pill-card';
                    const title = document.createElement('h3');
                    title.textContent = item.title;
                    const p = document.createElement('p');
                    p.textContent = item.content;
                    card.append(title, p);
                    el.schoolInfoList.appendChild(card);
                });
            }
        } catch {
            el.schoolInfoList.innerHTML = '<div class="info-pill-card"><p>No se pudo cargar la información escolar.</p></div>';
        }

        // Programas activos
        try {
            const programs = await KodamaApi.getPublicPrograms();
            el.programsList.innerHTML = '';
            if (programs.length === 0) {
                el.programsList.innerHTML = '<div class="info-pill-card"><p>Programas pendientes de configuración.</p></div>';
            } else {
                programs.forEach((prog) => {
                    const card = document.createElement('div');
                    card.className = 'info-pill-card';

                    const tag = document.createElement('span');
                    tag.className = 'discipline-tag';
                    tag.textContent = formatDiscipline(prog.discipline);

                    const h3 = document.createElement('h3');
                    h3.textContent = prog.name;

                    const p = document.createElement('p');
                    p.textContent = prog.description;

                    card.append(tag, h3, p);

                    if (prog.schedules && prog.schedules.length > 0) {
                        const schedP = document.createElement('p');
                        schedP.style.marginTop = '6px';
                        schedP.style.color = 'var(--accent-gold)';
                        schedP.textContent = prog.schedules
                            .map((s) => `${s.dayOfWeek} ${s.startTime.slice(0, 5)}–${s.endTime.slice(0, 5)}`)
                            .join(' · ');
                        card.appendChild(schedP);
                    }
                    el.programsList.appendChild(card);
                });
            }
        } catch {
            el.programsList.innerHTML = '<div class="info-pill-card"><p>No se pudieron cargar las disciplinas.</p></div>';
        }

        // Preguntas frecuentes rápidas
        try {
            const faqs = await KodamaApi.getPublicFaqs();
            el.quickFaqsList.innerHTML = '';
            faqs.slice(0, 5).forEach((faq) => {
                const btn = document.createElement('button');
                btn.type = 'button';
                btn.className = 'quick-faq-btn';
                btn.textContent = faq.question;
                btn.addEventListener('click', () => {
                    closeSidebar();
                    submitUserMessage(faq.question);
                });
                el.quickFaqsList.appendChild(btn);
            });
        } catch {
            el.quickFaqsList.innerHTML = '';
        }
    }

    async function restoreOrStartConversation() {
        el.messagesContainer.innerHTML = '';
        appendMessage('ASSISTANT', WELCOME_MESSAGE, new Date());
        renderSuggestions(DEFAULT_SUGGESTIONS);

        if (state.conversationId) {
            try {
                const messages = await KodamaApi.getConversationMessages(state.conversationId);
                if (messages && messages.length > 0) {
                    messages.forEach((msg) => {
                        appendMessage(msg.sender, msg.content, msg.createdAt);
                    });
                    scrollToBottom();
                }
            } catch {
                clearStoredConversation();
            }
        }
    }

    function startNewConversation() {
        clearStoredConversation();
        el.contextBanner.classList.add('hidden');
        el.messagesContainer.innerHTML = '';
        appendMessage('ASSISTANT', WELCOME_MESSAGE, new Date());
        renderSuggestions(DEFAULT_SUGGESTIONS);
        showToast('Se inició una nueva conversación.', 'info');
    }

    function clearStoredConversation() {
        state.conversationId = null;
        state.sessionToken = null;
        sessionStorage.removeItem(STORAGE_CONV_ID);
        sessionStorage.removeItem(STORAGE_SESSION);
    }

    async function submitUserMessage(rawText) {
        const text = (rawText || '').trim();
        if (!text || state.isSending) return;

        state.isSending = true;
        el.sendBtn.disabled = true;
        el.messageInput.value = '';
        el.charCount.textContent = '0 / 1000';
        autoResizeTextarea(el.messageInput);

        appendMessage('USER', text, new Date());
        const typingEl = appendTypingIndicator();
        scrollToBottom();

        try {
            const response = await KodamaApi.sendChatMessage({
                conversationId: state.conversationId,
                sessionToken: state.sessionToken,
                message: text
            });

            typingEl.remove();

            state.conversationId = response.conversationId;
            state.sessionToken = response.sessionToken;
            sessionStorage.setItem(STORAGE_CONV_ID, String(response.conversationId));
            sessionStorage.setItem(STORAGE_SESSION, response.sessionToken);

            if (response.humanContactChannel) {
                state.humanContactChannel = response.humanContactChannel;
            }

            appendMessage('ASSISTANT', response.assistantMessage.content, response.assistantMessage.createdAt);

            if (response.suggestedQuestions && response.suggestedQuestions.length > 0) {
                renderSuggestions(response.suggestedQuestions);
            }

            if (response.humanHandoffRecommended) {
                showContextBanner(
                    response.humanContactChannel
                        ? `¿Prefieres atención directa? Canal oficial: ${response.humanContactChannel}`
                        : 'Nuestro equipo administrativo puede atender tu consulta de forma personalizada.'
                );
            } else if (response.leadCaptureSuggested) {
                showContextBanner('¿Te gustaría que el equipo de KODAMA se ponga en contacto contigo para orientarte sobre inscripciones?');
            }
        } catch (err) {
            typingEl.remove();
            appendMessage(
                'ASSISTANT',
                `Lo siento, en este momento ocurrió un inconveniente al procesar tu mensaje (${KodamaApi.formatErrorMessage(err)}). ` +
                'Si deseas, puedes registrar una solicitud de atención humana usando el botón "Hablar con una persona".',
                new Date()
            );
            showContextBanner('Puedes dejar una solicitud de contacto para recibir seguimiento del equipo de KODAMA.');
        } finally {
            state.isSending = false;
            el.sendBtn.disabled = false;
            el.messageInput.focus();
            scrollToBottom();
        }
    }

    function appendMessage(sender, content, timestamp) {
        const isUser = sender === 'USER';
        const row = document.createElement('div');
        row.className = `message-row ${isUser ? 'user' : 'assistant'}`;

        if (!isUser) {
            const avatar = document.createElement('img');
            avatar.src = 'assets/icons/kodama-avatar.svg';
            avatar.alt = 'KODAMA AI';
            avatar.className = 'msg-avatar';
            row.appendChild(avatar);
        }

        const contentWrap = document.createElement('div');

        const bubble = document.createElement('div');
        bubble.className = 'msg-bubble';
        bubble.textContent = content;

        const meta = document.createElement('div');
        meta.className = 'msg-meta';
        meta.textContent = `${isUser ? 'Tú' : 'KODAMA AI'} · ${formatTime(timestamp)}`;

        contentWrap.append(bubble, meta);
        row.appendChild(contentWrap);

        el.messagesContainer.appendChild(row);
        return row;
    }

    function appendTypingIndicator() {
        const row = document.createElement('div');
        row.className = 'message-row assistant';
        row.setAttribute('aria-label', 'KODAMA AI está escribiendo');

        const avatar = document.createElement('img');
        avatar.src = 'assets/icons/kodama-avatar.svg';
        avatar.alt = 'KODAMA AI';
        avatar.className = 'msg-avatar';

        const indicator = document.createElement('div');
        indicator.className = 'typing-indicator';
        indicator.innerHTML = '<span class="typing-dot"></span><span class="typing-dot"></span><span class="typing-dot"></span>';

        row.append(avatar, indicator);
        el.messagesContainer.appendChild(row);
        return row;
    }

    function renderSuggestions(list) {
        el.suggestedBar.innerHTML = '';
        list.forEach((question) => {
            const chip = document.createElement('button');
            chip.type = 'button';
            chip.className = 'suggestion-chip';
            chip.textContent = question;
            chip.addEventListener('click', () => submitUserMessage(question));
            el.suggestedBar.appendChild(chip);
        });
    }

    function showContextBanner(text) {
        el.contextBannerText.textContent = text;
        el.contextBanner.classList.remove('hidden');
    }

    function renderOfficialChannelNotice() {
        if (state.humanContactChannel) {
            el.officialChannelNotice.textContent = `Canal oficial configurado por KODAMA: ${state.humanContactChannel}`;
            el.officialChannelNotice.classList.remove('hidden');
        } else {
            el.officialChannelNotice.textContent = 'Deja tus datos de contacto y el motivo de tu consulta; un miembro del equipo de KODAMA se comunicará contigo.';
            el.officialChannelNotice.classList.remove('hidden');
        }
    }

    async function handleLeadSubmit(e) {
        e.preventDefault();
        el.leadAlert.className = 'alert hidden';

        const formData = new FormData(el.leadForm);
        const ageRaw = formData.get('interestedAge');
        const interestedAge = ageRaw ? parseInt(ageRaw, 10) : null;

        const payload = {
            conversationId: state.conversationId,
            fullName: formData.get('fullName'),
            interestedAge,
            guardianName: formData.get('guardianName') || null,
            phone: formData.get('phone'),
            email: formData.get('email') || null,
            disciplineInterest: formData.get('disciplineInterest'),
            previousExperience: formData.get('previousExperience') || null,
            modalityInterest: formData.get('modalityInterest') || null,
            comments: formData.get('comments') || null,
            consentGiven: document.getElementById('leadConsent').checked
        };

        const submitBtn = el.leadForm.querySelector('button[type="submit"]');
        submitBtn.disabled = true;

        try {
            await KodamaApi.createLead(payload);
            el.leadForm.reset();
            updateGuardianRequirement();
            closeModal('leadModal');
            showToast('¡Gracias! Tus datos fueron registrados con tu consentimiento. El equipo de KODAMA te contactará pronto.', 'success');
            appendMessage(
                'ASSISTANT',
                'Hemos registrado tu información de prospecto con tu consentimiento. El equipo de la Escuela de Artes Marciales KODAMA revisará tu solicitud y se pondrá en contacto contigo para confirmar detalles y disponibilidad.',
                new Date()
            );
            scrollToBottom();
        } catch (err) {
            el.leadAlert.textContent = KodamaApi.formatErrorMessage(err);
            el.leadAlert.className = 'alert alert-error';
        } finally {
            submitBtn.disabled = false;
        }
    }

    async function handleContactSubmit(e) {
        e.preventDefault();
        el.contactAlert.className = 'alert hidden';

        const formData = new FormData(el.contactForm);
        const payload = {
            conversationId: state.conversationId,
            requesterName: formData.get('requesterName') || null,
            contactInfo: formData.get('contactInfo'),
            preferredChannel: formData.get('preferredChannel') || 'Cualquiera',
            reason: formData.get('reason')
        };

        const submitBtn = el.contactForm.querySelector('button[type="submit"]');
        submitBtn.disabled = true;

        try {
            await KodamaApi.createContactRequest(payload);
            el.contactForm.reset();
            closeModal('contactModal');
            showToast('Solicitud de atención humana registrada. Un instructor o administrador dará seguimiento.', 'success');
            appendMessage(
                'ASSISTANT',
                'Tu solicitud de atención humana ha sido registrada correctamente y vinculada a esta conversación para que el equipo de KODAMA te brinde seguimiento personal.',
                new Date()
            );
            scrollToBottom();
        } catch (err) {
            el.contactAlert.textContent = KodamaApi.formatErrorMessage(err);
            el.contactAlert.className = 'alert alert-error';
        } finally {
            submitBtn.disabled = false;
        }
    }

    function autoResizeTextarea(textarea) {
        textarea.style.height = 'auto';
        textarea.style.height = `${Math.min(textarea.scrollHeight, 130)}px`;
    }

    function scrollToBottom() {
        el.messagesContainer.scrollTop = el.messagesContainer.scrollHeight;
    }

    function formatTime(value) {
        const d = value ? new Date(value) : new Date();
        return d.toLocaleTimeString('es-MX', { hour: '2-digit', minute: '2-digit' });
    }

    function formatDiscipline(discipline) {
        if (discipline === 'TAEKWONDO') return 'Taekwondo';
        if (discipline === 'KARATE_DO') return 'Karate-Do';
        return 'Formación Marcial';
    }

    function showToast(message, type = 'info') {
        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;
        toast.textContent = message;
        el.toastContainer.appendChild(toast);
        setTimeout(() => toast.remove(), 4500);
    }

    document.addEventListener('DOMContentLoaded', init);
})();
