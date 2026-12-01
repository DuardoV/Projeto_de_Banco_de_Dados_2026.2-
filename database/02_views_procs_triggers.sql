-- VIEW: Agenda consolidada das sessões
CREATE OR REPLACE VIEW vw_agenda_sessoes AS
SELECT
  s.id_sessao,
  s.id_agendamento,
  s.data_hora,
  s.tipo,
  s.status,
  p.nome AS artista,
  e.nome AS estudio,
  sa.id_sala,
  hs.hora_inicio,
  hs.hora_fim,
  a.valor_total,
  COALESCE(STRING_AGG(pe.nome, ', ' ORDER BY pe.nome), 'Sem engenheiro') AS engenheiros
FROM SESSAO s
JOIN AGENDAMENTO a ON a.id_agendamento = s.id_agendamento
JOIN ARTISTA ar ON ar.id_pessoa = a.id_artista
JOIN PESSOA p ON p.id_pessoa = ar.id_pessoa
JOIN SALA sa ON sa.id_sala = s.id_sala
JOIN ESTUDIO e ON e.id_estudio = sa.id_estudio
JOIN HORARIO_SLOT hs ON hs.id_slot = s.id_slot
LEFT JOIN SESSAO_ENGENHEIRO se ON se.id_sessao = s.id_sessao
LEFT JOIN PESSOA pe ON pe.id_pessoa = se.id_engenheiro
GROUP BY
  s.id_sessao, s.id_agendamento, s.data_hora, s.tipo, s.status,
  p.nome, e.nome, sa.id_sala, hs.hora_inicio, hs.hora_fim, a.valor_total;

-- PROCEDURE: Cadastro transacional de Artista (PESSOA + ARTISTA + foto binária)
CREATE OR REPLACE PROCEDURE sp_cadastrar_artista(
  p_nome VARCHAR(100),
  p_telefone VARCHAR(20),
  p_email VARCHAR(100),
  p_foto BYTEA DEFAULT NULL,
  p_foto_tipo VARCHAR(50) DEFAULT NULL
)
LANGUAGE plpgsql
AS $$
DECLARE
  v_id_pessoa INTEGER;
BEGIN
  INSERT INTO PESSOA (nome, telefone, email, foto, foto_tipo)
  VALUES (p_nome, p_telefone, p_email, p_foto, p_foto_tipo)
  RETURNING id_pessoa INTO v_id_pessoa;

  INSERT INTO ARTISTA (id_pessoa) VALUES (v_id_pessoa);
END;
$$;

-- TRIGGER: Bloqueio de conflito de sala + slot + data em sessões ativas
CREATE OR REPLACE FUNCTION fn_validar_conflito_sessao()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
  IF NEW.status <> 'Cancelada' AND EXISTS (
    SELECT 1
    FROM SESSAO s
    WHERE s.id_sala = NEW.id_sala
      AND s.id_slot = NEW.id_slot
      AND DATE(s.data_hora) = DATE(NEW.data_hora)
      AND s.status <> 'Cancelada'
      AND (TG_OP = 'INSERT' OR s.id_sessao <> NEW.id_sessao)
  ) THEN
    RAISE EXCEPTION 'Conflito de horário: a sala % já está reservada neste slot na data %.',
      NEW.id_sala, TO_CHAR(NEW.data_hora, 'DD/MM/YYYY');
  END IF;
  RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_validar_conflito_sessao ON SESSAO;

CREATE TRIGGER trg_validar_conflito_sessao
BEFORE INSERT OR UPDATE ON SESSAO
FOR EACH ROW
EXECUTE FUNCTION fn_validar_conflito_sessao();