let todosSlots = [];
let modalPag;

async function inicializar() {
    modalPag = new bootstrap.Modal(document.getElementById("modalPagamento"));
    const hoje = new Date().toISOString().split("T")[0];
    document.getElementById("dataReserva").value = hoje;
    document.getElementById("pag-data").value = hoje;

    const [artistas, secretarios, engenheiros, salas, slots] = await Promise.all([
        apiRequest("/api/artistas"),
        apiRequest("/api/aux/secretarios"),
        apiRequest("/api/aux/engenheiros"),
        apiRequest("/api/aux/salas"),
        apiRequest("/api/aux/slots")
    ]);

    todosSlots = slots;

    document.getElementById("idArtista").innerHTML = artistas
        .map(a => `<option value="${a.idPessoa}">${a.nome}</option>`).join("");

    document.getElementById("idSecretario").innerHTML = secretarios
        .map(s => `<option value="${s.idPessoa}">${s.nome}</option>`).join("");

    document.getElementById("idSala").innerHTML = salas
        .map(s => `<option value="${s.idSala}">Sala ${s.idSala} - ${s.estudio} (cap. ${s.capacidade})</option>`).join("");

    document.getElementById("lista-engenheiros").innerHTML = engenheiros
        .map(e => `
            <div class="form-check">
                <input class="form-check-input eng-check" type="checkbox" value="${e.idPessoa}" id="eng-${e.idPessoa}">
                <label class="form-check-label" for="eng-${e.idPessoa}">${e.nome}</label>
            </div>
        `).join("");

    filtrarSlotsPorSala();
    await carregarTabelas();
}

function filtrarSlotsPorSala() {
    const idSala = Number(document.getElementById("idSala").value);
    const filtrados = todosSlots.filter(sl => sl.idSala === idSala);
    document.getElementById("idSlot").innerHTML = filtrados
        .map(sl => `<option value="${sl.idSlot}">Slot #${sl.idSlot} (${sl.horaInicio} - ${sl.horaFim})</option>`).join("");
}

async function carregarTabelas() {
    const [sessoes, agendamentos] = await Promise.all([
        apiRequest("/api/sessoes/agenda"),
        apiRequest("/api/agendamentos")
    ]);

    document.getElementById("tabela-sessoes").innerHTML = sessoes.map(s => `
        <tr>
            <td>${s.idSessao}</td>
            <td>${formatarDataHora(s.dataHora)}</td>
            <td>${s.estudio} (Sala ${s.idSala})</td>
            <td>${s.horaInicio} - ${s.horaFim}</td>
            <td>${s.artista}</td>
            <td>
                <select class="form-select form-select-sm" onchange="alterarStatusSessao(${s.idSessao}, this.value)">
                    <option value="Agendada"  ${s.status === "Agendada"  ? "selected" : ""}>Agendada</option>
                    <option value="Concluída" ${s.status === "Concluída" ? "selected" : ""}>Concluída</option>
                    <option value="Cancelada" ${s.status === "Cancelada" ? "selected" : ""}>Cancelada</option>
                </select>
            </td>
            <td class="text-end">
                <button class="btn btn-sm btn-outline-danger" onclick="excluirSessao(${s.idSessao})">Excluir</button>
            </td>
        </tr>
    `).join("");

    document.getElementById("tabela-agendamentos").innerHTML = agendamentos.map(a => `
        <tr>
            <td>${a.idAgendamento}</td>
            <td>${a.dataReserva}</td>
            <td>${a.nomeArtista}</td>
            <td>${a.nomeSecretario}</td>
            <td>${formatarMoeda(a.valorTotal)}</td>
            <td>${formatarMoeda(a.totalPago)}</td>
            <td class="text-end">
                <button class="btn btn-sm btn-outline-success me-1" onclick="abrirModalPagamento(${a.idAgendamento})">+ Pagamento</button>
                <button class="btn btn-sm btn-outline-danger" onclick="excluirAgendamento(${a.idAgendamento})">Excluir</button>
            </td>
        </tr>
    `).join("");
}

document.getElementById("form-completo").addEventListener("submit", async (e) => {
    e.preventDefault();
    const engenheirosIds = [...document.querySelectorAll(".eng-check:checked")].map(cb => Number(cb.value));
    const valPag = document.getElementById("valorPagamentoInicial").value;

    const payload = {
        idArtista: Number(document.getElementById("idArtista").value),
        idSecretario: Number(document.getElementById("idSecretario").value),
        dataReserva: document.getElementById("dataReserva").value,
        valorTotal: Number(document.getElementById("valorTotal").value),
        idSala: Number(document.getElementById("idSala").value),
        idSlot: Number(document.getElementById("idSlot").value),
        dataHoraSessao: document.getElementById("dataHoraSessao").value,
        tipoSessao: document.getElementById("tipoSessao").value,
        statusSessao: "Agendada",
        engenheirosIds,
        valorPagamentoInicial: valPag ? Number(valPag) : null,
        metodoPagamento: document.getElementById("metodoPagamento").value
    };

    try {
        const resp = await apiRequest("/api/agendamentos/completo", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        mostrarAlerta(resp.mensagem, "success");
        carregarTabelas();
    } catch (err) {
        mostrarAlerta(err.message, "danger");
    }
});

async function alterarStatusSessao(id, status) {
    try {
        await apiRequest(`/api/sessoes/${id}/status`, {
            method: "PATCH",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ status })
        });
        mostrarAlerta(`Status da sessão #${id} alterado para ${status}.`, "success");
    } catch (err) {
        mostrarAlerta(err.message, "danger");
        carregarTabelas();
    }
}

async function excluirSessao(id) {
    if (!confirm(`Excluir a sessão #${id}?`)) return;
    try {
        await apiRequest(`/api/sessoes/${id}`, { method: "DELETE" });
        mostrarAlerta("Sessão excluída!", "success");
        carregarTabelas();
    } catch (err) {
        mostrarAlerta(err.message, "danger");
    }
}

function abrirModalPagamento(idAgendamento) {
    document.getElementById("pag-id-agendamento").value = idAgendamento;
    document.getElementById("pag-agendamento-label").textContent = idAgendamento;
    document.getElementById("pag-valor").value = "";
    modalPag.show();
}

document.getElementById("form-pagamento").addEventListener("submit", async (e) => {
    e.preventDefault();
    const payload = {
        idAgendamento: Number(document.getElementById("pag-id-agendamento").value),
        data: document.getElementById("pag-data").value,
        valor: Number(document.getElementById("pag-valor").value),
        metodo: document.getElementById("pag-metodo").value
    };
    try {
        await apiRequest("/api/pagamentos", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        modalPag.hide();
        mostrarAlerta("Pagamento registrado!", "success");
        carregarTabelas();
    } catch (err) {
        mostrarAlerta(err.message, "danger");
    }
});

async function excluirAgendamento(id) {
    if (!confirm(`Deseja excluir o agendamento #${id}?`)) return;
    try {
        await apiRequest(`/api/agendamentos/${id}`, { method: "DELETE" });
        mostrarAlerta("Agendamento excluído!", "success");
        carregarTabelas();
    } catch (err) {
        mostrarAlerta(`Bloqueado pela integridade referencial (exclua sessões/pagamentos antes): ${err.message}`, "warning");
    }
}

inicializar().catch(err => mostrarAlerta(err.message, "danger"));