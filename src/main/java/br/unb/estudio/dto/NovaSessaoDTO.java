package br.unb.estudio.dto;

import java.time.LocalDateTime;
import java.util.List;

public record NovaSessaoDTO(
        int idAgendamento, int idSala, int idSlot,
        LocalDateTime dataHora, String tipo, String status,
        List<Integer> idsEngenheiros) {
}