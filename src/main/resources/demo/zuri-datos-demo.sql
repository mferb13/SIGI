-- =====================================================
-- DATOS DE DEMOSTRACIÓN PARA EL ASISTENTE ZURI
-- =====================================================
-- No es una migración de Flyway: solo se ejecuta si se arranca SIGI con
--   zuri.datos-demo=true
-- y únicamente cuando todavía no existen casos con consecutivo DEMO-*.
-- Todos los registros usan el prefijo DEMO para identificarlos y borrarlos fácil.
-- Las fechas son relativas a CURRENT_DATE para que los plazos siempre se vean realistas.

-- Catálogo de tipos de novedad (no duplica si ya existen)
INSERT INTO tipo_novedad (codigo, nombre, requiere_epicrisis, dias_minimos_epicrisis) VALUES
    ('ENFERMEDAD_GENERAL', 'Enfermedad general', TRUE, 3),
    ('ACCIDENTE_TRANSITO', 'Accidente de tránsito', TRUE, NULL),
    ('ACCIDENTE_LABORAL', 'Accidente laboral', TRUE, NULL),
    ('LICENCIA_MATERNIDAD', 'Licencia de maternidad', TRUE, NULL),
    ('LICENCIA_PATERNIDAD', 'Licencia de paternidad', TRUE, NULL)
ON CONFLICT (codigo) DO NOTHING;

-- Colaboradores ficticios
INSERT INTO colaborador (nombre_completo, documento, cargo, area, correo, activo) VALUES
    ('Ana María Ríos (demo)', 'DEMO-1001', 'Asesora comercial', 'Comercial', 'ana.demo@intek.test', TRUE),
    ('Carlos Gómez (demo)', 'DEMO-1002', 'Conductor', 'Logística', 'carlos.demo@intek.test', TRUE),
    ('Luisa Fernanda Cano (demo)', 'DEMO-1003', 'Auxiliar contable', 'Contabilidad', 'luisa.demo@intek.test', TRUE),
    ('Jorge Arias (demo)', 'DEMO-1004', 'Analista de sistemas', 'Tecnología', 'jorge.demo@intek.test', TRUE),
    ('Paula Restrepo (demo)', 'DEMO-1005', 'Operaria', 'Producción', 'paula.demo@intek.test', TRUE),
    ('Mario Londoño (demo)', 'DEMO-1006', 'Vendedor', 'Comercial', 'mario.demo@intek.test', TRUE);

-- Casos
-- DEMO-001: incapacidad con epicrisis faltante; el plazo para entregarla vence mañana.
INSERT INTO caso (consecutivo, fecha_recepcion, fecha_registro, canal_recepcion, fecha_inicio, fecha_fin, dias,
                  estado, fecha_limite_transcripcion, registro_tardio, codigo_tipo_novedad, id_colaborador)
SELECT 'DEMO-001', CURRENT_DATE - 2, CURRENT_DATE - 2, 'CORREO', CURRENT_DATE - 3, CURRENT_DATE + 4, 8,
       'PENDIENTE_DOCUMENTACION', NULL, FALSE, 'ENFERMEDAD_GENERAL', id_colaborador
FROM colaborador WHERE documento = 'DEMO-1001';

-- DEMO-002: accidente de tránsito; el plazo de transcripción vence en 2 días.
INSERT INTO caso (consecutivo, fecha_recepcion, fecha_registro, canal_recepcion, fecha_inicio, fecha_fin, dias,
                  estado, fecha_limite_transcripcion, registro_tardio, codigo_tipo_novedad, id_colaborador)
SELECT 'DEMO-002', CURRENT_DATE - 12, CURRENT_DATE - 12, 'RECEPCION', CURRENT_DATE - 13, CURRENT_DATE + 2, 16,
       'VERIFICADA', CURRENT_DATE + 2, FALSE, 'ACCIDENTE_TRANSITO', id_colaborador
FROM colaborador WHERE documento = 'DEMO-1002';

-- DEMO-003: incapacidad prolongada que llega al día 120 en dos días (falta el concepto de rehabilitación).
INSERT INTO caso (consecutivo, fecha_recepcion, fecha_registro, canal_recepcion, fecha_inicio, fecha_fin, dias,
                  estado, fecha_limite_transcripcion, registro_tardio, codigo_tipo_novedad, id_colaborador)
SELECT 'DEMO-003', CURRENT_DATE - 117, CURRENT_DATE - 117, 'OFICINA_PRINCIPAL', CURRENT_DATE - 117, CURRENT_DATE + 30, 148,
       'TRANSCRITA', NULL, FALSE, 'ENFERMEDAD_GENERAL', id_colaborador
FROM colaborador WHERE documento = 'DEMO-1003';

-- DEMO-004: licencia de paternidad; nacimiento hace 25 días (límite de 30 días calendario).
INSERT INTO caso (consecutivo, fecha_recepcion, fecha_registro, canal_recepcion, fecha_inicio, fecha_fin, dias,
                  estado, fecha_limite_transcripcion, registro_tardio, codigo_tipo_novedad, id_colaborador)
SELECT 'DEMO-004', CURRENT_DATE - 20, CURRENT_DATE - 20, 'LIDER_COMERCIAL', CURRENT_DATE - 25, CURRENT_DATE - 12, 14,
       'REGISTRADA', CURRENT_DATE + 5, FALSE, 'LICENCIA_PATERNIDAD', id_colaborador
FROM colaborador WHERE documento = 'DEMO-1004';

-- DEMO-005: accidente laboral rechazado por la entidad.
INSERT INTO caso (consecutivo, fecha_recepcion, fecha_registro, canal_recepcion, fecha_inicio, fecha_fin, dias,
                  estado, fecha_limite_transcripcion, registro_tardio, codigo_tipo_novedad, id_colaborador)
SELECT 'DEMO-005', CURRENT_DATE - 40, CURRENT_DATE - 40, 'RECEPCION', CURRENT_DATE - 41, CURRENT_DATE - 31, 11,
       'RECHAZADA', NULL, FALSE, 'ACCIDENTE_LABORAL', id_colaborador
FROM colaborador WHERE documento = 'DEMO-1005';

-- DEMO-006: incapacidad cobrada hace 4 meses y todavía sin pago.
INSERT INTO caso (consecutivo, fecha_recepcion, fecha_registro, canal_recepcion, fecha_inicio, fecha_fin, dias,
                  estado, fecha_limite_transcripcion, registro_tardio, codigo_tipo_novedad, id_colaborador)
SELECT 'DEMO-006', CURRENT_DATE - 130, CURRENT_DATE - 130, 'CORREO', CURRENT_DATE - 131, CURRENT_DATE - 122, 10,
       'COBRADA', NULL, FALSE, 'ENFERMEDAD_GENERAL', id_colaborador
FROM colaborador WHERE documento = 'DEMO-1006';

-- Aviso de documentos faltantes del caso DEMO-001
INSERT INTO aviso_faltantes (id_caso, numero_llamado, fecha_envio, fecha_limite, documentos_faltantes, citado)
SELECT id_caso, 1, CURRENT_DATE - 2, CURRENT_DATE + 1, 'Epicrisis o documento que soporte la incapacidad', FALSE
FROM caso WHERE consecutivo = 'DEMO-001';

-- Alertas (prioridad: 1 = alta, 2 = media, 3 = baja)
INSERT INTO alerta (id_caso, tipo, generada_el, prioridad, atendida, escalada)
SELECT id_caso, 'DOCUMENTO_FALTANTE', NOW() - INTERVAL '2 days', 1, FALSE, FALSE FROM caso WHERE consecutivo = 'DEMO-001';

INSERT INTO alerta (id_caso, tipo, generada_el, prioridad, atendida, escalada)
SELECT id_caso, 'PLAZO_TRANSCRIPCION', NOW() - INTERVAL '1 day', 1, FALSE, FALSE FROM caso WHERE consecutivo = 'DEMO-002';

INSERT INTO alerta (id_caso, tipo, generada_el, prioridad, atendida, escalada)
SELECT id_caso, 'INCAPACIDAD_PROLONGADA', NOW() - INTERVAL '3 hours', 1, FALSE, FALSE FROM caso WHERE consecutivo = 'DEMO-003';

INSERT INTO alerta (id_caso, tipo, generada_el, prioridad, atendida, escalada)
SELECT id_caso, 'PLAZO_TRANSCRIPCION', NOW() - INTERVAL '5 hours', 2, FALSE, FALSE FROM caso WHERE consecutivo = 'DEMO-004';

INSERT INTO alerta (id_caso, tipo, generada_el, prioridad, atendida, escalada)
SELECT id_caso, 'RECHAZO', NOW() - INTERVAL '6 days', 2, FALSE, TRUE FROM caso WHERE consecutivo = 'DEMO-005';

INSERT INTO alerta (id_caso, tipo, generada_el, prioridad, atendida, escalada)
SELECT id_caso, 'PAGO_PENDIENTE', NOW() - INTERVAL '10 days', 3, FALSE, FALSE FROM caso WHERE consecutivo = 'DEMO-006';

-- Una alerta ya atendida: Zuri NO debe mencionarla
INSERT INTO alerta (id_caso, tipo, generada_el, prioridad, atendida, atendida_el, escalada)
SELECT id_caso, 'DOCUMENTO_FALTANTE', NOW() - INTERVAL '30 days', 1, TRUE, NOW() - INTERVAL '28 days', FALSE
FROM caso WHERE consecutivo = 'DEMO-005';
