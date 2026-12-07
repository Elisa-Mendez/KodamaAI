-- ============================================================================
-- KODAMA AI - Migración V2: Datos Iniciales Base
-- IMPORTANTE: No se inventan precios, horarios reales, teléfonos, direcciones
-- ni condiciones de inscripción. Todos esos campos se registran como pendientes
-- de configuración (is_configured = FALSE) para administrarse desde el panel.
-- ============================================================================

-- 1. Roles iniciales
INSERT INTO roles (name, description) VALUES
('ROLE_ADMIN', 'Administrador con acceso completo a la configuración de KODAMA AI'),
('ROLE_STAFF', 'Personal de la escuela con permisos de seguimiento y atención');

-- 2. Información institucional configurable
INSERT INTO school_information (info_key, title, content, category, is_configured, display_order) VALUES
(
    'ABOUT_KODAMA',
    'Sobre la Escuela de Artes Marciales KODAMA',
    'KODAMA es una escuela de artes marciales dedicada a la enseñanza y formación integral en Taekwondo y Karate-Do. Nuestro enfoque promueve la disciplina, el respeto, la constancia, la confianza y la evolución personal en un ambiente seguro y profesional.',
    'GENERAL',
    TRUE,
    1
),
(
    'DISCIPLINES_OVERVIEW',
    'Disciplinas impartidas',
    'En KODAMA ofrecemos formación marcial en dos disciplinas principales: Taekwondo y Karate-Do. Ambas fomentan el desarrollo físico, el equilibrio mental, el autocontrol y los valores tradicionales de las artes marciales.',
    'DISCIPLINAS',
    TRUE,
    2
),
(
    'ENROLLMENT_PROCESS',
    'Proceso de inscripción',
    'Para iniciar tu proceso de inscripción, puedes dejar tus datos de contacto a través de KODAMA AI o comunicarte directamente con la administración de la escuela para confirmar disponibilidad de grupo, requisitos y pasos vigentes.',
    'INSCRIPCION',
    TRUE,
    3
),
(
    'PRICING_INFO',
    'Costos, mensualidades y promociones',
    NULL,
    'INSCRIPCION',
    FALSE,
    4
),
(
    'SCHEDULES_GENERAL',
    'Horarios generales de clases',
    NULL,
    'HORARIOS',
    FALSE,
    5
),
(
    'LOCATION_ADDRESS',
    'Ubicación y dirección de la escuela',
    NULL,
    'CONTACTO',
    FALSE,
    6
),
(
    'HUMAN_CONTACT_CHANNEL',
    'Canal oficial de atención humana',
    NULL,
    'CONTACTO',
    FALSE,
    7
),
(
    'MINIMUM_AGE_POLICY',
    'Edades mínimas y grupos por edad',
    NULL,
    'INSCRIPCION',
    FALSE,
    8
),
(
    'TRIAL_CLASS_POLICY',
    'Política de clase muestra',
    NULL,
    'INSCRIPCION',
    FALSE,
    9
);

-- 3. Programas base (sin inventar horarios ni precios)
INSERT INTO programs (name, discipline, description, target_audience, modality, requirements, active) VALUES
(
    'Formación en Taekwondo',
    'TAEKWONDO',
    'Programa formativo de Taekwondo enfocado en técnica de pateo dinámico, agilidad, coordinación, formas (poomsae), defensa personal y valores marciales como cortesía, integridad y perseverancia.',
    'Principiantes y practicantes con experiencia (grupos y edades sujetos a configuración de la escuela)',
    'Modalidad por confirmar desde el panel administrativo',
    'Disposición para aprender, ropa deportiva cómoda para comenzar y confirmación de requisitos específicos con administración.',
    TRUE
),
(
    'Formación en Karate-Do',
    'KARATE_DO',
    'Programa formativo de Karate-Do centrado en técnicas de golpeo y bloqueo con precisión, posturas sólidas, kata, control corporal, concentración mental y respeto tradicional.',
    'Principiantes y practicantes con experiencia (grupos y edades sujetos a configuración de la escuela)',
    'Modalidad por confirmar desde el panel administrativo',
    'Disposición para aprender, ropa deportiva cómoda para comenzar y confirmación de requisitos específicos con administración.',
    TRUE
);

-- 4. Preguntas frecuentes iniciales (fuente prioritaria para el chatbot)
INSERT INTO faqs (question, answer, category, keywords, priority, active) VALUES
(
    '¿Qué es la Escuela de Artes Marciales KODAMA?',
    'KODAMA es una escuela de artes marciales enfocada en la formación integral a través del Taekwondo y el Karate-Do. Buscamos acompañar a cada alumno en el desarrollo de la disciplina, el respeto, la confianza y el crecimiento personal.',
    'GENERAL',
    'kodama,escuela,quienes somos,que es kodama,artes marciales',
    10,
    TRUE
),
(
    '¿Qué disciplinas se imparten en KODAMA?',
    'En KODAMA impartimos Taekwondo y Karate-Do. Ambas disciplinas ofrecen formación técnica, física y valórica; con gusto podemos orientarte para elegir la opción que mejor se adapte a tus objetivos.',
    'DISCIPLINAS',
    'disciplinas,taekwondo,karate,karate-do,clases,estilos',
    10,
    TRUE
),
(
    '¿Cuál es la diferencia entre Taekwondo y Karate-Do?',
    'Ambas son artes marciales tradicionales de gran valor formativo y ninguna es mejor que la otra. El Taekwondo, de origen coreano, destaca por el dinamismo de sus técnicas de pierna, desplazamientos ágiles y formas (poomsae). El Karate-Do, de origen okinawense/japonés, enfatiza la precisión de bloqueos y golpes de mano y pie, posturas firmes, kata y control corporal. La elección ideal depende de tus intereses y metas personales.',
    'DISCIPLINAS',
    'diferencia,taekwondo vs karate,comparar,cual elegir,karate-do',
    9,
    TRUE
),
(
    '¿Necesito experiencia previa o buena condición física para empezar?',
    'No necesitas experiencia previa ni una condición física específica para comenzar. La formación marcial es progresiva y se adapta gradualmente al ritmo de cada persona, priorizando el aprendizaje correcto, el respeto y la constancia.',
    'PRINCIPIANTES',
    'experiencia,principiante,empezar,nunca he practicado,condicion fisica,requisitos',
    9,
    TRUE
),
(
    '¿Qué beneficios ofrecen las artes marciales para niños y adultos?',
    'La práctica constante de artes marciales favorece el desarrollo de la disciplina, la coordinación motriz, el equilibrio, la concentración, la confianza personal, el manejo del estrés y el respeto hacia los demás. Cada persona avanza a su propio ritmo.',
    'BENEFICIOS',
    'beneficios,ninos,adultos,disciplina,confianza,coordinacion,salud',
    8,
    TRUE
),
(
    '¿Cuál es el proceso para inscribirme o recibir más información?',
    'Puedes compartir tus datos de interés (con tu consentimiento) a través de este asistente para que el equipo de KODAMA se ponga en contacto contigo y te confirme disponibilidad, horarios, costos y requisitos vigentes.',
    'INSCRIPCION',
    'inscripcion,inscribirme,registro,como empezar,requisitos',
    8,
    TRUE
);

-- 5. Documentos iniciales de conocimiento para el motor RAG (claramente identificables y editables)
INSERT INTO knowledge_documents (title, category, content, tags, active) VALUES
(
    'Filosofía y Valores de KODAMA',
    'INSTITUCIONAL',
    'La formación en KODAMA se sostiene en valores fundamentales: respeto hacia instructores y compañeros, disciplina diaria, paciencia en el aprendizaje, autocontrol y evolución personal continua. El entrenamiento marcial no busca promover violencia, sino fortalecer el carácter y la serenidad.',
    'filosofia,valores,respeto,disciplina,caracter,kodama',
    TRUE
),
(
    'Guía de Orientación para Padres y Tutores',
    'ORIENTACION',
    'Cuando un padre o tutor consulta por un menor, el enfoque de KODAMA es informativo y respetuoso: explicar cómo el Taekwondo y el Karate-Do fortalecen la coordinación, atención, respeto y confianza. Para edades mínimas específicas, grupos disponibles, horarios y requisitos de inscripción, la administración de KODAMA confirmará los detalles vigentes. Al registrar un prospecto para un menor, solo se recopilan los datos mínimos necesarios con autorización del padre o tutor.',
    'padres,hijos,menores,ninos,tutor,seguridad,orientacion',
    TRUE
),
(
    'Guía de Orientación para Adultos Principiantes',
    'ORIENTACION',
    'Nunca es tarde para iniciar un camino marcial. Adultos sin experiencia previa pueden integrarse de manera progresiva, trabajando movilidad, coordinación, técnica base y enfoque mental. Los horarios específicos, costos y modalidades vigentes deben ser confirmados por la administración de KODAMA cuando no estén publicados en el sistema.',
    'adultos,principiantes,iniciar,entrenar,modalidades',
    TRUE
);
