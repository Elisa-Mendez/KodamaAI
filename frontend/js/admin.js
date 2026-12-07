/**
 * KODAMA AI — Controlador del Panel Administrativo
 */

(() => {
    const state = {
        activeTab: 'dashboard',
        conversations: [],
        leads: [],
        contactRequests: [],
        faqs: [],
        schoolInfo: [],
        programs: [],
        knowledgeDocs: []
    };

    const TAB_TITLES = {
        dashboard: 'Resumen General',
        conversations: 'Historial de Conversaciones',
        leads: 'Prospectos (Leads)',
        contacts: 'Solicitudes de Atención Humana',
        faqs: 'Preguntas Frecuentes (FAQs)',
        school: 'Información Institucional de KODAMA',
        programs: 'Programas y Horarios',
        knowledge: 'Base de Conocimiento IA (RAG)'
    };

    const el = {
        authScreen: document.getElementById('authScreen'),
        adminShell: document.getElementById('adminShell'),
        loginForm: document.getElementById('loginForm'),
        loginAlert: document.getElementById('loginAlert'),
        adminSidebar: document.getElementById('adminSidebar'),
        adminOverlay: document.getElementById('adminOverlay'),
        mobileAdminMenu: document.getElementById('mobileAdminMenu'),
        pageTitle: document.getElementById('adminPageTitle'),
        userFullName: document.getElementById('adminUserFullName'),
        userRoleBadge: document.getElementById('adminUserRole'),
        logoutBtn: document.getElementById('logoutBtn'),
        refreshBtn: document.getElementById('refreshTabBtn'),
        toastContainer: document.getElementById('adminToastContainer'),

        // Modales dinámicos
        formModal: document.getElementById('adminModal'),
        formModalTitle: document.getElementById('adminModalTitle'),
        formModalBody: document.getElementById('adminModalBody')
    };

    async function init() {
        bindEvents();
        const user = await KodamaAuth.checkSession();
        if (user) {
            enterDashboard(user);
        } else {
            showAuthScreen();
        }
    }

    function bindEvents() {
        el.loginForm.addEventListener('submit', handleLogin);
        el.logoutBtn.addEventListener('click', () => {
            KodamaAuth.logout();
            showAuthScreen();
            showToast('Sesión cerrada correctamente.');
        });

        el.refreshBtn.addEventListener('click', () => loadTab(state.activeTab));

        el.mobileAdminMenu.addEventListener('click', () => {
            el.adminSidebar.classList.toggle('open');
            el.adminOverlay.classList.toggle('open');
        });
        el.adminOverlay.addEventListener('click', closeMobileMenu);

        document.querySelectorAll('.nav-item[data-tab]').forEach((btn) => {
            btn.addEventListener('click', () => {
                closeMobileMenu();
                switchTab(btn.getAttribute('data-tab'));
            });
        });

        // Filtros y botones de creación
        document.getElementById('convStatusFilter').addEventListener('change', loadConversations);
        document.getElementById('leadStatusFilter').addEventListener('change', loadLeads);
        document.getElementById('contactStatusFilter').addEventListener('change', loadContacts);

        document.getElementById('newFaqBtn').addEventListener('click', () => openFaqModal());
        document.getElementById('newSchoolInfoBtn').addEventListener('click', () => openSchoolInfoModal());
        document.getElementById('newProgramBtn').addEventListener('click', () => openProgramModal());
        document.getElementById('newKnowledgeBtn').addEventListener('click', () => openKnowledgeModal());

        document.getElementById('closeAdminModal').addEventListener('click', closeModal);
        el.formModal.addEventListener('click', (e) => {
            if (e.target === el.formModal) closeModal();
        });
    }

    function closeMobileMenu() {
        el.adminSidebar.classList.remove('open');
        el.adminOverlay.classList.remove('open');
    }

    function showAuthScreen() {
        el.adminShell.classList.add('hidden');
        el.authScreen.classList.remove('hidden');
    }

    function enterDashboard(user) {
        el.authScreen.classList.add('hidden');
        el.adminShell.classList.remove('hidden');
        el.userFullName.textContent = user.fullName || user.username;
        el.userRoleBadge.textContent = user.role === 'ROLE_ADMIN' ? 'Administrador' : 'Personal (Staff)';

        // Ocultar acciones exclusivas de ADMIN si el usuario es STAFF
        document.querySelectorAll('[data-admin-only]').forEach((node) => {
            node.classList.toggle('hidden', !KodamaAuth.isAdmin());
        });

        switchTab('dashboard');
    }

    async function handleLogin(e) {
        e.preventDefault();
        el.loginAlert.className = 'alert hidden';
        const username = document.getElementById('loginUsername').value.trim();
        const password = document.getElementById('loginPassword').value;
        const btn = el.loginForm.querySelector('button[type="submit"]');
        btn.disabled = true;

        try {
            const user = await KodamaAuth.login(username, password);
            el.loginForm.reset();
            enterDashboard(user);
            showToast(`Bienvenido, ${user.fullName}.`, 'success');
        } catch (err) {
            el.loginAlert.textContent = KodamaApi.formatErrorMessage(err);
            el.loginAlert.className = 'alert alert-error';
        } finally {
            btn.disabled = false;
        }
    }

    function switchTab(tab) {
        state.activeTab = tab;
        el.pageTitle.textContent = TAB_TITLES[tab] || 'Panel Administrativo';

        document.querySelectorAll('.nav-item[data-tab]').forEach((btn) => {
            btn.classList.toggle('active', btn.getAttribute('data-tab') === tab);
        });

        document.querySelectorAll('.tab-section').forEach((sec) => {
            sec.classList.toggle('hidden', sec.id !== `tab-${tab}`);
        });

        loadTab(tab);
    }

    async function loadTab(tab) {
        try {
            if (tab === 'dashboard') await loadDashboard();
            else if (tab === 'conversations') await loadConversations();
            else if (tab === 'leads') await loadLeads();
            else if (tab === 'contacts') await loadContacts();
            else if (tab === 'faqs') await loadFaqs();
            else if (tab === 'school') await loadSchoolInfo();
            else if (tab === 'programs') await loadPrograms();
            else if (tab === 'knowledge') await loadKnowledge();
        } catch (err) {
            if (err.status === 401) {
                KodamaAuth.logout();
                showAuthScreen();
                showToast('Tu sesión ha expirado. Inicia sesión nuevamente.', 'error');
            } else {
                showToast(KodamaApi.formatErrorMessage(err), 'error');
            }
        }
    }

    // ==================== 1. DASHBOARD ====================
    async function loadDashboard() {
        const data = await KodamaApi.getDashboard();
        const kpiGrid = document.getElementById('dashboardKpis');
        kpiGrid.innerHTML = '';

        const kpis = [
            { label: 'Conversaciones', value: data.totalConversations, sub: `${data.activeConversations} activas · ${data.escalatedConversations} escaladas` },
            { label: 'Prospectos (Leads)', value: data.totalLeads, sub: `${data.newLeads} nuevos por contactar` },
            { label: 'Atención Humana', value: data.pendingContactRequests, sub: 'Solicitudes pendientes' },
            { label: 'Preguntas Frecuentes', value: data.activeFaqs, sub: 'Activas en motor RAG' },
            { label: 'Programas Activos', value: data.activePrograms, sub: `${data.activeKnowledgeDocuments} documentos IA` },
            { label: 'Estado Google GenAI', value: data.aiConfigured ? 'Activa' : 'Limitada', sub: data.aiConfigured ? 'API Key configurada' : 'Sin GOOGLE_API_KEY' }
        ];

        kpis.forEach((k) => {
            const card = document.createElement('div');
            card.className = 'kpi-card';
            card.innerHTML = `<span class="kpi-label"></span><span class="kpi-value"></span><span class="kpi-sub"></span>`;
            card.querySelector('.kpi-label').textContent = k.label;
            card.querySelector('.kpi-value').textContent = String(k.value);
            card.querySelector('.kpi-sub').textContent = k.sub;
            kpiGrid.appendChild(card);
        });

        const recentLeadsBody = document.getElementById('dashRecentLeads');
        recentLeadsBody.innerHTML = '';
        if (!data.recentLeads.length) {
            recentLeadsBody.innerHTML = '<tr><td colspan="4" class="empty-state">Aún no hay prospectos registrados.</td></tr>';
        } else {
            data.recentLeads.forEach((lead) => {
                const tr = document.createElement('tr');
                tr.innerHTML = `<td></td><td></td><td></td><td></td>`;
                tr.cells[0].textContent = lead.fullName;
                tr.cells[1].textContent = lead.disciplineInterest;
                tr.cells[2].textContent = lead.phone;
                tr.cells[3].appendChild(createStatusBadge(lead.status));
                recentLeadsBody.appendChild(tr);
            });
        }

        const pendingBody = document.getElementById('dashPendingContacts');
        pendingBody.innerHTML = '';
        if (!data.pendingContacts.length) {
            pendingBody.innerHTML = '<tr><td colspan="3" class="empty-state">Sin solicitudes pendientes de atención humana.</td></tr>';
        } else {
            data.pendingContacts.forEach((req) => {
                const tr = document.createElement('tr');
                tr.innerHTML = `<td></td><td></td><td></td>`;
                tr.cells[0].textContent = req.requesterName || 'Visitante';
                tr.cells[1].textContent = req.contactInfo;
                tr.cells[2].textContent = truncate(req.reason, 65);
                pendingBody.appendChild(tr);
            });
        }
    }

    // ==================== 2. CONVERSACIONES ====================
    async function loadConversations() {
        const status = document.getElementById('convStatusFilter').value;
        state.conversations = await KodamaApi.getAdminConversations(status);
        const tbody = document.getElementById('conversationsTableBody');
        tbody.innerHTML = '';

        if (!state.conversations.length) {
            tbody.innerHTML = '<tr><td colspan="6" class="empty-state">No hay conversaciones registradas.</td></tr>';
            return;
        }

        state.conversations.forEach((conv) => {
            const tr = document.createElement('tr');
            tr.innerHTML = `<td></td><td></td><td></td><td></td><td></td><td></td>`;
            tr.cells[0].textContent = `#${conv.id}`;
            tr.cells[1].textContent = conv.visitorName || 'Visitante anónimo';
            tr.cells[2].textContent = truncate(conv.summary || 'Sin resumen', 70);
            tr.cells[3].appendChild(createStatusBadge(conv.status));
            tr.cells[4].textContent = `${conv.messageCount} msgs · ${formatDate(conv.updatedAt)}`;

            const actions = document.createElement('div');
            actions.className = 'table-actions';
            const viewBtn = createBtn('Ver detalle', 'btn-gold btn-sm', () => openConversationDetail(conv.id));
            actions.appendChild(viewBtn);
            tr.cells[5].appendChild(actions);
            tbody.appendChild(tr);
        });
    }

    async function openConversationDetail(id) {
        const detail = await KodamaApi.getAdminConversationDetail(id);
        const body = document.createElement('div');

        const meta = document.createElement('p');
        meta.className = 'form-hint';
        meta.style.marginBottom = '12px';
        meta.textContent = `Conversación #${detail.id} · Visitante: ${detail.visitorName || 'Anónimo'} · Creada: ${formatDate(detail.createdAt)}`;
        body.appendChild(meta);

        const transcript = document.createElement('div');
        transcript.className = 'transcript-box';
        if (!detail.messages.length) {
            transcript.innerHTML = '<div class="empty-state">Sin mensajes registrados.</div>';
        } else {
            detail.messages.forEach((m) => {
                const msgEl = document.createElement('div');
                msgEl.className = `transcript-msg ${m.sender === 'USER' ? 'user' : 'assistant'}`;
                const hdr = document.createElement('div');
                hdr.className = 'transcript-msg-header';
                hdr.textContent = `${m.sender === 'USER' ? 'Visitante' : 'KODAMA AI'} · ${formatDate(m.createdAt)}${m.aiGenerated ? ' · Google GenAI' : ''}`;
                const txt = document.createElement('div');
                txt.textContent = m.content;
                msgEl.append(hdr, txt);
                transcript.appendChild(msgEl);
            });
        }
        body.appendChild(transcript);

        if (detail.leads?.length) {
            const leadNote = document.createElement('div');
            leadNote.className = 'alert alert-info';
            leadNote.textContent = `Prospecto vinculado: ${detail.leads[0].fullName} (${detail.leads[0].phone}) — ${detail.leads[0].disciplineInterest}`;
            body.appendChild(leadNote);
        }

        const form = document.createElement('form');
        form.innerHTML = `
            <div class="form-row">
                <div class="form-group">
                    <label>Estado de conversación</label>
                    <select name="status" class="form-control">
                        <option value="ACTIVE">ACTIVE</option>
                        <option value="ESCALATED">ESCALATED</option>
                        <option value="CLOSED">CLOSED</option>
                    </select>
                </div>
                <div class="form-group" style="justify-content:center;">
                    <label class="checkbox-inline" style="margin-top:24px;">
                        <input type="checkbox" name="needsHumanAttention"> Requiere atención humana
                    </label>
                </div>
            </div>
            <div class="form-group">
                <label>Resumen</label>
                <input type="text" name="summary" class="form-control" maxlength="500">
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-ghost" id="cancelModalBtn">Cerrar</button>
                <button type="submit" class="btn btn-primary">Guardar estado</button>
            </div>
        `;
        form.status.value = detail.status;
        form.needsHumanAttention.checked = detail.needsHumanAttention;
        form.summary.value = detail.summary || '';
        form.querySelector('#cancelModalBtn').addEventListener('click', closeModal);
        form.addEventListener('submit', async (e) => {
            e.preventDefault();
            try {
                await KodamaApi.updateConversationStatus(id, {
                    status: form.status.value,
                    needsHumanAttention: form.needsHumanAttention.checked,
                    summary: form.summary.value
                });
                closeModal();
                showToast('Estado de conversación actualizado.', 'success');
                loadConversations();
            } catch (err) {
                showToast(KodamaApi.formatErrorMessage(err), 'error');
            }
        });

        body.appendChild(form);
        openModal(`Detalle Conversación #${detail.id}`, body);
    }

    // ==================== 3. PROSPECTOS (LEADS) ====================
    async function loadLeads() {
        const status = document.getElementById('leadStatusFilter').value;
        state.leads = await KodamaApi.getAdminLeads(status);
        const tbody = document.getElementById('leadsTableBody');
        tbody.innerHTML = '';

        if (!state.leads.length) {
            tbody.innerHTML = '<tr><td colspan="7" class="empty-state">No hay prospectos registrados.</td></tr>';
            return;
        }

        state.leads.forEach((lead) => {
            const tr = document.createElement('tr');
            tr.innerHTML = `<td></td><td></td><td></td><td></td><td></td><td></td><td></td>`;
            tr.cells[0].textContent = lead.fullName + (lead.guardianName ? ` (Tutor: ${lead.guardianName})` : '');
            tr.cells[1].textContent = lead.interestedAge ? `${lead.interestedAge} años` : '—';
            tr.cells[2].textContent = lead.phone + (lead.email ? ` / ${lead.email}` : '');
            tr.cells[3].textContent = lead.disciplineInterest;
            tr.cells[4].appendChild(createStatusBadge(lead.status));
            tr.cells[5].textContent = formatDate(lead.createdAt);

            const actions = document.createElement('div');
            actions.className = 'table-actions';
            actions.appendChild(createBtn('Gestionar', 'btn-gold btn-sm', () => openLeadEditModal(lead)));
            if (KodamaAuth.isAdmin()) {
                actions.appendChild(createBtn('Eliminar', 'btn-danger btn-sm', async () => {
                    if (!confirm(`¿Eliminar al prospecto "${lead.fullName}"?`)) return;
                    await KodamaApi.deleteLead(lead.id);
                    showToast('Prospecto eliminado.', 'success');
                    loadLeads();
                }));
            }
            tr.cells[6].appendChild(actions);
            tbody.appendChild(tr);
        });
    }

    function openLeadEditModal(lead) {
        const form = document.createElement('form');
        form.innerHTML = `
            <div class="alert alert-info">
                Consentimiento otorgado: ${lead.consentGiven ? 'Sí' : 'No'} (${formatDate(lead.consentTimestamp)})
                ${lead.previousExperience ? ` · Experiencia: ${escapeHtml(lead.previousExperience)}` : ''}
                ${lead.modalityInterest ? ` · Modalidad: ${escapeHtml(lead.modalityInterest)}` : ''}
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>Estado del prospecto</label>
                    <select name="status" class="form-control">
                        <option value="NEW">NEW (Nuevo)</option>
                        <option value="CONTACTED">CONTACTED (Contactado)</option>
                        <option value="ENROLLED">ENROLLED (Inscrito)</option>
                        <option value="DISCARDED">DISCARDED (Descartado)</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>Teléfono</label>
                    <input type="text" name="phone" class="form-control" required>
                </div>
            </div>
            <div class="form-group">
                <label>Comentarios / Notas de seguimiento</label>
                <textarea name="comments" class="form-control"></textarea>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-ghost" id="cancelModalBtn">Cancelar</button>
                <button type="submit" class="btn btn-primary">Guardar cambios</button>
            </div>
        `;
        form.status.value = lead.status;
        form.phone.value = lead.phone;
        form.comments.value = lead.comments || '';
        form.querySelector('#cancelModalBtn').addEventListener('click', closeModal);
        form.addEventListener('submit', async (e) => {
            e.preventDefault();
            try {
                await KodamaApi.updateLead(lead.id, {
                    status: form.status.value,
                    phone: form.phone.value,
                    comments: form.comments.value
                });
                closeModal();
                showToast('Prospecto actualizado.', 'success');
                loadLeads();
            } catch (err) {
                showToast(KodamaApi.formatErrorMessage(err), 'error');
            }
        });
        openModal(`Prospecto: ${lead.fullName}`, form);
    }

    // ==================== 4. ATENCIÓN HUMANA ====================
    async function loadContacts() {
        const status = document.getElementById('contactStatusFilter').value;
        state.contactRequests = await KodamaApi.getAdminContactRequests(status);
        const tbody = document.getElementById('contactsTableBody');
        tbody.innerHTML = '';

        if (!state.contactRequests.length) {
            tbody.innerHTML = '<tr><td colspan="6" class="empty-state">No hay solicitudes de atención humana.</td></tr>';
            return;
        }

        state.contactRequests.forEach((req) => {
            const tr = document.createElement('tr');
            tr.innerHTML = `<td></td><td></td><td></td><td></td><td></td><td></td>`;
            tr.cells[0].textContent = req.requesterName || 'Visitante';
            tr.cells[1].textContent = `${req.contactInfo} (${req.preferredChannel || 'Cualquiera'})`;
            tr.cells[2].textContent = req.reason;
            tr.cells[3].appendChild(createStatusBadge(req.status));
            tr.cells[4].textContent = formatDate(req.createdAt);

            const actions = document.createElement('div');
            actions.className = 'table-actions';
            actions.appendChild(createBtn('Atender', 'btn-gold btn-sm', () => openContactModal(req)));
            tr.cells[5].appendChild(actions);
            tbody.appendChild(tr);
        });
    }

    function openContactModal(req) {
        const form = document.createElement('form');
        form.innerHTML = `
            <p class="form-hint" style="margin-bottom:12px;">Contacto: <strong>${escapeHtml(req.contactInfo)}</strong></p>
            <div class="form-group">
                <label>Estado</label>
                <select name="status" class="form-control">
                    <option value="PENDING">PENDING</option>
                    <option value="IN_PROGRESS">IN_PROGRESS</option>
                    <option value="RESOLVED">RESOLVED</option>
                </select>
            </div>
            <div class="form-group">
                <label>Notas administrativas</label>
                <textarea name="adminNotes" class="form-control" placeholder="Registra las acciones realizadas..."></textarea>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-ghost" id="cancelModalBtn">Cancelar</button>
                <button type="submit" class="btn btn-primary">Actualizar solicitud</button>
            </div>
        `;
        form.status.value = req.status;
        form.adminNotes.value = req.adminNotes || '';
        form.querySelector('#cancelModalBtn').addEventListener('click', closeModal);
        form.addEventListener('submit', async (e) => {
            e.preventDefault();
            try {
                await KodamaApi.updateContactRequest(req.id, {
                    status: form.status.value,
                    adminNotes: form.adminNotes.value
                });
                closeModal();
                showToast('Solicitud de contacto actualizada.', 'success');
                loadContacts();
            } catch (err) {
                showToast(KodamaApi.formatErrorMessage(err), 'error');
            }
        });
        openModal(`Solicitud #${req.id}`, form);
    }

    // ==================== 5. FAQS ====================
    async function loadFaqs() {
        state.faqs = await KodamaApi.getAdminFaqs();
        const tbody = document.getElementById('faqsTableBody');
        tbody.innerHTML = '';

        if (!state.faqs.length) {
            tbody.innerHTML = '<tr><td colspan="5" class="empty-state">No hay preguntas frecuentes registradas.</td></tr>';
            return;
        }

        state.faqs.forEach((faq) => {
            const tr = document.createElement('tr');
            tr.innerHTML = `<td></td><td></td><td></td><td></td><td></td>`;
            tr.cells[0].textContent = faq.question;
            tr.cells[1].textContent = truncate(faq.answer, 95);
            tr.cells[2].textContent = `${faq.category} (P:${faq.priority})`;
            tr.cells[3].appendChild(createStatusBadge(faq.active ? 'ACTIVA' : 'INACTIVA'));

            const actions = document.createElement('div');
            actions.className = 'table-actions';
            actions.appendChild(createBtn('Editar', 'btn-gold btn-sm', () => openFaqModal(faq)));
            if (KodamaAuth.isAdmin()) {
                actions.appendChild(createBtn('Eliminar', 'btn-danger btn-sm', async () => {
                    if (!confirm('¿Eliminar esta pregunta frecuente?')) return;
                    await KodamaApi.deleteFaq(faq.id);
                    showToast('FAQ eliminada.', 'success');
                    loadFaqs();
                }));
            }
            tr.cells[4].appendChild(actions);
            tbody.appendChild(tr);
        });
    }

    function openFaqModal(faq = null) {
        const form = document.createElement('form');
        form.innerHTML = `
            <div class="form-group">
                <label>Pregunta *</label>
                <input name="question" class="form-control" maxlength="300" required>
            </div>
            <div class="form-group">
                <label>Respuesta oficial *</label>
                <textarea name="answer" class="form-control" rows="4" required></textarea>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>Categoría *</label>
                    <input name="category" class="form-control" required placeholder="GENERAL, DISCIPLINAS, INSCRIPCION">
                </div>
                <div class="form-group">
                    <label>Prioridad (1-100)</label>
                    <input name="priority" type="number" min="1" max="100" class="form-control" value="5">
                </div>
            </div>
            <div class="form-group">
                <label>Palabras clave (separadas por coma)</label>
                <input name="keywords" class="form-control" placeholder="taekwondo, karate, principiante">
            </div>
            <label class="checkbox-inline">
                <input type="checkbox" name="active" checked> Activa para visitantes y motor IA
            </label>
            <div class="modal-footer">
                <button type="button" class="btn btn-ghost" id="cancelModalBtn">Cancelar</button>
                <button type="submit" class="btn btn-primary">${faq ? 'Guardar cambios' : 'Crear FAQ'}</button>
            </div>
        `;
        if (faq) {
            form.question.value = faq.question;
            form.answer.value = faq.answer;
            form.category.value = faq.category;
            form.priority.value = faq.priority;
            form.keywords.value = faq.keywords || '';
            form.active.checked = faq.active;
        }
        form.querySelector('#cancelModalBtn').addEventListener('click', closeModal);
        form.addEventListener('submit', async (e) => {
            e.preventDefault();
            const payload = {
                question: form.question.value,
                answer: form.answer.value,
                category: form.category.value,
                priority: parseInt(form.priority.value, 10) || 1,
                keywords: form.keywords.value,
                active: form.active.checked
            };
            try {
                if (faq) await KodamaApi.updateFaq(faq.id, payload);
                else await KodamaApi.createFaq(payload);
                closeModal();
                showToast('Pregunta frecuente guardada.', 'success');
                loadFaqs();
            } catch (err) {
                showToast(KodamaApi.formatErrorMessage(err), 'error');
            }
        });
        openModal(faq ? 'Editar Pregunta Frecuente' : 'Nueva Pregunta Frecuente', form);
    }

    // ==================== 6. INFORMACIÓN DE LA ESCUELA ====================
    async function loadSchoolInfo() {
        state.schoolInfo = await KodamaApi.getAdminSchoolInfo();
        const tbody = document.getElementById('schoolInfoTableBody');
        tbody.innerHTML = '';

        state.schoolInfo.forEach((item) => {
            const tr = document.createElement('tr');
            tr.innerHTML = `<td></td><td></td><td></td><td></td><td></td>`;
            tr.cells[0].innerHTML = `<strong>${escapeHtml(item.title)}</strong><div class="form-hint">${escapeHtml(item.infoKey)}</div>`;
            tr.cells[1].textContent = item.category;
            tr.cells[2].textContent = item.content ? truncate(item.content, 110) : '(Pendiente — la IA solicitará confirmación a la escuela)';
            tr.cells[3].appendChild(createStatusBadge(item.configured ? 'CONFIGURADO' : 'PENDIENTE'));

            const actions = document.createElement('div');
            actions.className = 'table-actions';
            if (KodamaAuth.isAdmin()) {
                actions.appendChild(createBtn('Configurar', 'btn-gold btn-sm', () => openSchoolInfoModal(item)));
            } else {
                actions.textContent = 'Solo lectura';
            }
            tr.cells[4].appendChild(actions);
            tbody.appendChild(tr);
        });
    }

    function openSchoolInfoModal(item = null) {
        const form = document.createElement('form');
        form.innerHTML = `
            <div class="form-row">
                <div class="form-group">
                    <label>Clave interna (infoKey) *</label>
                    <input name="infoKey" class="form-control" required ${item ? 'readonly' : ''} placeholder="EJ. PRICING_INFO">
                </div>
                <div class="form-group">
                    <label>Categoría *</label>
                    <input name="category" class="form-control" required placeholder="GENERAL, CONTACTO, INSCRIPCION">
                </div>
            </div>
            <div class="form-group">
                <label>Título visible *</label>
                <input name="title" class="form-control" required>
            </div>
            <div class="form-group">
                <label>Contenido oficial</label>
                <textarea name="content" class="form-control" rows="4" placeholder="Escribe la información oficial verificada de KODAMA..."></textarea>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>Orden de aparición</label>
                    <input name="displayOrder" type="number" class="form-control" value="10">
                </div>
                <div class="form-group" style="justify-content:center;">
                    <label class="checkbox-inline" style="margin-top:24px;">
                        <input type="checkbox" name="configured"> Marcar como configurado y visible para la IA
                    </label>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-ghost" id="cancelModalBtn">Cancelar</button>
                <button type="submit" class="btn btn-primary">Guardar configuración</button>
            </div>
        `;
        if (item) {
            form.infoKey.value = item.infoKey;
            form.category.value = item.category;
            form.title.value = item.title;
            form.content.value = item.content || '';
            form.displayOrder.value = item.displayOrder ?? 10;
            form.configured.checked = item.configured;
        }
        form.querySelector('#cancelModalBtn').addEventListener('click', closeModal);
        form.addEventListener('submit', async (e) => {
            e.preventDefault();
            try {
                await KodamaApi.upsertSchoolInfo({
                    infoKey: form.infoKey.value,
                    title: form.title.value,
                    content: form.content.value,
                    category: form.category.value,
                    configured: form.configured.checked,
                    displayOrder: parseInt(form.displayOrder.value, 10) || 10
                });
                closeModal();
                showToast('Información de KODAMA actualizada.', 'success');
                loadSchoolInfo();
            } catch (err) {
                showToast(KodamaApi.formatErrorMessage(err), 'error');
            }
        });
        openModal(item ? `Configurar: ${item.title}` : 'Nuevo bloque de información escolar', form);
    }

    // ==================== 7. PROGRAMAS Y HORARIOS ====================
    async function loadPrograms() {
        state.programs = await KodamaApi.getAdminPrograms();
        const container = document.getElementById('programsContainer');
        container.innerHTML = '';

        if (!state.programs.length) {
            container.innerHTML = '<div class="empty-state">No hay programas registrados.</div>';
            return;
        }

        state.programs.forEach((prog) => {
            const card = document.createElement('div');
            card.className = 'program-card';

            const header = document.createElement('div');
            header.className = 'program-header';

            const left = document.createElement('div');
            const title = document.createElement('h4');
            title.textContent = `${prog.name} (${prog.discipline})`;
            const desc = document.createElement('p');
            desc.className = 'form-hint';
            desc.style.marginTop = '4px';
            desc.textContent = prog.description;
            const meta = document.createElement('p');
            meta.className = 'form-hint';
            meta.style.marginTop = '4px';
            meta.textContent = `Público: ${prog.targetAudience || 'Por definir'} · Modalidad: ${prog.modality || 'Por definir'}`;
            left.append(title, desc, meta);

            const right = document.createElement('div');
            right.className = 'table-actions';
            right.appendChild(createStatusBadge(prog.active ? 'ACTIVO' : 'INACTIVO'));
            if (KodamaAuth.isAdmin()) {
                right.appendChild(createBtn('+ Horario', 'btn-primary btn-sm', () => openScheduleModal(prog.id)));
                right.appendChild(createBtn('Editar', 'btn-gold btn-sm', () => openProgramModal(prog)));
                right.appendChild(createBtn('Eliminar', 'btn-danger btn-sm', async () => {
                    if (!confirm(`¿Eliminar el programa "${prog.name}"?`)) return;
                    await KodamaApi.deleteProgram(prog.id);
                    showToast('Programa eliminado.', 'success');
                    loadPrograms();
                }));
            }
            header.append(left, right);
            card.appendChild(header);

            const schedList = document.createElement('div');
            schedList.className = 'schedule-list';
            if (!prog.schedules?.length) {
                const empty = document.createElement('div');
                empty.className = 'form-hint';
                empty.textContent = 'Sin horarios configurados aún (el chatbot indicará que requieren confirmación de la escuela).';
                schedList.appendChild(empty);
            } else {
                prog.schedules.forEach((s) => {
                    const row = document.createElement('div');
                    row.className = 'schedule-row';
                    const txt = document.createElement('span');
                    txt.textContent = `${s.dayOfWeek} · ${s.startTime.slice(0, 5)} a ${s.endTime.slice(0, 5)}`
                        + (s.modality ? ` · ${s.modality}` : '')
                        + (s.notes ? ` (${s.notes})` : '');
                    const rowActions = document.createElement('div');
                    rowActions.className = 'table-actions';
                    if (KodamaAuth.isAdmin()) {
                        rowActions.appendChild(createBtn('Editar', 'btn-ghost btn-sm', () => openScheduleModal(prog.id, s)));
                        rowActions.appendChild(createBtn('Quitar', 'btn-danger btn-sm', async () => {
                            await KodamaApi.deleteSchedule(s.id);
                            showToast('Horario eliminado.', 'success');
                            loadPrograms();
                        }));
                    }
                    row.append(txt, rowActions);
                    schedList.appendChild(row);
                });
            }

            card.appendChild(schedList);
            container.appendChild(card);
        });
    }

    function openProgramModal(prog = null) {
        const form = document.createElement('form');
        form.innerHTML = `
            <div class="form-row">
                <div class="form-group">
                    <label>Nombre del programa *</label>
                    <input name="name" class="form-control" required>
                </div>
                <div class="form-group">
                    <label>Disciplina *</label>
                    <select name="discipline" class="form-control">
                        <option value="TAEKWONDO">TAEKWONDO</option>
                        <option value="KARATE_DO">KARATE_DO</option>
                        <option value="GENERAL">GENERAL</option>
                    </select>
                </div>
            </div>
            <div class="form-group">
                <label>Descripción *</label>
                <textarea name="description" class="form-control" required></textarea>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>Público objetivo</label>
                    <input name="targetAudience" class="form-control" placeholder="Ej. Niños, jóvenes, adultos">
                </div>
                <div class="form-group">
                    <label>Modalidad</label>
                    <input name="modality" class="form-control" placeholder="Ej. Presencial grupal">
                </div>
            </div>
            <div class="form-group">
                <label>Requisitos</label>
                <textarea name="requirements" class="form-control" rows="2"></textarea>
            </div>
            <label class="checkbox-inline">
                <input type="checkbox" name="active" checked> Programa activo
            </label>
            <div class="modal-footer">
                <button type="button" class="btn btn-ghost" id="cancelModalBtn">Cancelar</button>
                <button type="submit" class="btn btn-primary">${prog ? 'Guardar cambios' : 'Crear programa'}</button>
            </div>
        `;
        if (prog) {
            form.name.value = prog.name;
            form.discipline.value = prog.discipline;
            form.description.value = prog.description;
            form.targetAudience.value = prog.targetAudience || '';
            form.modality.value = prog.modality || '';
            form.requirements.value = prog.requirements || '';
            form.active.checked = prog.active;
        }
        form.querySelector('#cancelModalBtn').addEventListener('click', closeModal);
        form.addEventListener('submit', async (e) => {
            e.preventDefault();
            const payload = {
                name: form.name.value,
                discipline: form.discipline.value,
                description: form.description.value,
                targetAudience: form.targetAudience.value,
                modality: form.modality.value,
                requirements: form.requirements.value,
                active: form.active.checked
            };
            try {
                if (prog) await KodamaApi.updateProgram(prog.id, payload);
                else await KodamaApi.createProgram(payload);
                closeModal();
                showToast('Programa guardado.', 'success');
                loadPrograms();
            } catch (err) {
                showToast(KodamaApi.formatErrorMessage(err), 'error');
            }
        });
        openModal(prog ? 'Editar Programa' : 'Nuevo Programa Marcial', form);
    }

    function openScheduleModal(programId, schedule = null) {
        const form = document.createElement('form');
        form.innerHTML = `
            <div class="form-group">
                <label>Día(s) de la semana *</label>
                <input name="dayOfWeek" class="form-control" required placeholder="Ej. Lunes y Miércoles">
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>Hora de inicio *</label>
                    <input name="startTime" type="time" class="form-control" required>
                </div>
                <div class="form-group">
                    <label>Hora de fin *</label>
                    <input name="endTime" type="time" class="form-control" required>
                </div>
            </div>
            <div class="form-group">
                <label>Modalidad</label>
                <input name="modality" class="form-control" placeholder="Ej. Presencial">
            </div>
            <div class="form-group">
                <label>Notas</label>
                <input name="notes" class="form-control" placeholder="Ej. Nivel principiantes">
            </div>
            <label class="checkbox-inline">
                <input type="checkbox" name="active" checked> Horario activo
            </label>
            <div class="modal-footer">
                <button type="button" class="btn btn-ghost" id="cancelModalBtn">Cancelar</button>
                <button type="submit" class="btn btn-primary">${schedule ? 'Guardar horario' : 'Agregar horario'}</button>
            </div>
        `;
        if (schedule) {
            form.dayOfWeek.value = schedule.dayOfWeek;
            form.startTime.value = schedule.startTime.slice(0, 5);
            form.endTime.value = schedule.endTime.slice(0, 5);
            form.modality.value = schedule.modality || '';
            form.notes.value = schedule.notes || '';
            form.active.checked = schedule.active;
        }
        form.querySelector('#cancelModalBtn').addEventListener('click', closeModal);
        form.addEventListener('submit', async (e) => {
            e.preventDefault();
            const payload = {
                dayOfWeek: form.dayOfWeek.value,
                startTime: `${form.startTime.value}:00`,
                endTime: `${form.endTime.value}:00`,
                modality: form.modality.value,
                notes: form.notes.value,
                active: form.active.checked
            };
            try {
                if (schedule) await KodamaApi.updateSchedule(schedule.id, payload);
                else await KodamaApi.createSchedule(programId, payload);
                closeModal();
                showToast('Horario guardado.', 'success');
                loadPrograms();
            } catch (err) {
                showToast(KodamaApi.formatErrorMessage(err), 'error');
            }
        });
        openModal(schedule ? 'Editar Horario' : 'Nuevo Horario', form);
    }

    // ==================== 8. BASE DE CONOCIMIENTO IA (RAG) ====================
    async function loadKnowledge() {
        state.knowledgeDocs = await KodamaApi.getAdminKnowledge();
        const tbody = document.getElementById('knowledgeTableBody');
        tbody.innerHTML = '';

        if (!state.knowledgeDocs.length) {
            tbody.innerHTML = '<tr><td colspan="5" class="empty-state">No hay documentos en la base de conocimiento.</td></tr>';
            return;
        }

        state.knowledgeDocs.forEach((doc) => {
            const tr = document.createElement('tr');
            tr.innerHTML = `<td></td><td></td><td></td><td></td><td></td>`;
            tr.cells[0].textContent = doc.title;
            tr.cells[1].textContent = doc.category;
            tr.cells[2].textContent = truncate(doc.content, 110);
            tr.cells[3].appendChild(createStatusBadge(doc.active ? 'ACTIVO' : 'INACTIVO'));

            const actions = document.createElement('div');
            actions.className = 'table-actions';
            if (KodamaAuth.isAdmin()) {
                actions.appendChild(createBtn('Editar', 'btn-gold btn-sm', () => openKnowledgeModal(doc)));
                actions.appendChild(createBtn('Eliminar', 'btn-danger btn-sm', async () => {
                    if (!confirm(`¿Eliminar el documento "${doc.title}"?`)) return;
                    await KodamaApi.deleteKnowledge(doc.id);
                    showToast('Documento eliminado.', 'success');
                    loadKnowledge();
                }));
            } else {
                actions.textContent = 'Solo lectura';
            }
            tr.cells[4].appendChild(actions);
            tbody.appendChild(tr);
        });
    }

    function openKnowledgeModal(doc = null) {
        const form = document.createElement('form');
        form.innerHTML = `
            <div class="form-row">
                <div class="form-group">
                    <label>Título del documento *</label>
                    <input name="title" class="form-control" required>
                </div>
                <div class="form-group">
                    <label>Categoría *</label>
                    <input name="category" class="form-control" required placeholder="INSTITUCIONAL, ORIENTACION, REGLAMENTO">
                </div>
            </div>
            <div class="form-group">
                <label>Contenido para el motor RAG *</label>
                <textarea name="content" class="form-control" rows="5" required></textarea>
            </div>
            <div class="form-group">
                <label>Etiquetas (separadas por coma)</label>
                <input name="tags" class="form-control" placeholder="valores, uniformes, examenes">
            </div>
            <label class="checkbox-inline">
                <input type="checkbox" name="active" checked> Activo para consultas de la IA
            </label>
            <div class="modal-footer">
                <button type="button" class="btn btn-ghost" id="cancelModalBtn">Cancelar</button>
                <button type="submit" class="btn btn-primary">${doc ? 'Guardar cambios' : 'Crear documento'}</button>
            </div>
        `;
        if (doc) {
            form.title.value = doc.title;
            form.category.value = doc.category;
            form.content.value = doc.content;
            form.tags.value = doc.tags || '';
            form.active.checked = doc.active;
        }
        form.querySelector('#cancelModalBtn').addEventListener('click', closeModal);
        form.addEventListener('submit', async (e) => {
            e.preventDefault();
            const payload = {
                title: form.title.value,
                category: form.category.value,
                content: form.content.value,
                tags: form.tags.value,
                active: form.active.checked
            };
            try {
                if (doc) await KodamaApi.updateKnowledge(doc.id, payload);
                else await KodamaApi.createKnowledge(payload);
                closeModal();
                showToast('Documento de conocimiento guardado.', 'success');
                loadKnowledge();
            } catch (err) {
                showToast(KodamaApi.formatErrorMessage(err), 'error');
            }
        });
        openModal(doc ? 'Editar Documento IA' : 'Nuevo Documento de Conocimiento IA', form);
    }

    // ==================== UTILIDADES UI ====================
    function openModal(title, contentNode) {
        el.formModalTitle.textContent = title;
        el.formModalBody.innerHTML = '';
        el.formModalBody.appendChild(contentNode);
        el.formModal.classList.add('open');
    }

    function closeModal() {
        el.formModal.classList.remove('open');
    }

    function createBtn(label, className, onClick) {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = `btn ${className}`;
        btn.textContent = label;
        btn.addEventListener('click', onClick);
        return btn;
    }

    function createStatusBadge(status) {
        const span = document.createElement('span');
        const upper = String(status || '').toUpperCase();
        let variant = 'badge-neutral';
        if (['ACTIVE', 'ACTIVA', 'ACTIVO', 'CONFIGURADO', 'ENROLLED', 'RESOLVED'].includes(upper)) variant = 'badge-success';
        else if (['NEW', 'PENDING', 'IN_PROGRESS'].includes(upper)) variant = 'badge-warning';
        else if (['ESCALATED', 'DISCARDED'].includes(upper)) variant = 'badge-danger';
        else if (['CONTACTED'].includes(upper)) variant = 'badge-info';
        span.className = `badge ${variant}`;
        span.textContent = upper;
        return span;
    }

    function truncate(text, max) {
        if (!text) return '';
        return text.length > max ? `${text.slice(0, max)}…` : text;
    }

    function formatDate(iso) {
        if (!iso) return '—';
        return new Date(iso).toLocaleString('es-MX', {
            day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit'
        });
    }

    function escapeHtml(str) {
        return String(str || '')
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;');
    }

    function showToast(message, type = 'info') {
        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;
        toast.textContent = message;
        el.toastContainer.appendChild(toast);
        setTimeout(() => toast.remove(), 4000);
    }

    document.addEventListener('DOMContentLoaded', init);
})();
