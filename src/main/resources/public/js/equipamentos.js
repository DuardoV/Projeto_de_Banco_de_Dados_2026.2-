let equipamentosCache = [];

async function carregarEstudios() {
    const estudios = await apiRequest("/api/estudios");
    document.getElementById("idEstudio").innerHTML = estudios
        .map(e => `<option value="${e.idEstudio}">${e.nome}</option>`)
        .join("");
}

async function carregarEquipamentos() {
    try {
        equipamentosCache = await apiRequest("/api/equipamentos");
        const corStatus = st => st === "Disponível" ? "success" : (st === "Manutenção" ? "danger" : "warning text-dark");
        document.getElementById("tabela-equipamentos").innerHTML = equipamentosCache.map(eq => `
            <tr>
                <td>${eq.idEquipamento}</td>
                <td>${eq.nomeEstudio}</td>
                <td>${eq.nome}</td>
                <td>${eq.marca}</td>
                <td><span class="badge bg-${corStatus(eq.status)}">${eq.status}</span></td>
                <td class="text-end">
                    <button class="btn btn-sm btn-outline-primary me-1" onclick="editarEquipamento(${eq.idEquipamento})">Editar</button>
                    <button class="btn btn-sm btn-outline-danger" onclick="excluirEquipamento(${eq.idEquipamento})">Excluir</button>
                </td>
            </tr>
        `).join("");
    } catch (err) {
        mostrarAlerta(err.message, "danger");
    }
}

document.getElementById("form-equipamento").addEventListener("submit", async (e) => {
    e.preventDefault();
    const id = document.getElementById("equipamento-id").value;
    const payload = {
        idEstudio: Number(document.getElementById("idEstudio").value),
        nome: document.getElementById("nome").value,
        marca: document.getElementById("marca").value,
        status: document.getElementById("status").value
    };

    try {
        await apiRequest(id ? `/api/equipamentos/${id}` : "/api/equipamentos", {
            method: id ? "PUT" : "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        mostrarAlerta(id ? "Equipamento atualizado!" : "Equipamento cadastrado!", "success");
        resetarForm();
        carregarEquipamentos();
    } catch (err) {
        mostrarAlerta(err.message, "danger");
    }
});

function editarEquipamento(id) {
    const eq = equipamentosCache.find(x => x.idEquipamento === id);
    if (!eq) return;
    document.getElementById("equipamento-id").value = eq.idEquipamento;
    document.getElementById("idEstudio").value = eq.idEstudio;
    document.getElementById("nome").value = eq.nome;
    document.getElementById("marca").value = eq.marca;
    document.getElementById("status").value = eq.status;
    document.getElementById("form-titulo").textContent = `Editando Equipamento #${eq.idEquipamento}`;
    document.getElementById("btn-cancelar").classList.remove("d-none");
}

function resetarForm() {
    document.getElementById("form-equipamento").reset();
    document.getElementById("equipamento-id").value = "";
    document.getElementById("form-titulo").textContent = "Cadastrar Equipamento";
    document.getElementById("btn-cancelar").classList.add("d-none");
}

async function excluirEquipamento(id) {
    if (!confirm(`Deseja excluir o equipamento #${id}?`)) return;
    try {
        await apiRequest(`/api/equipamentos/${id}`, { method: "DELETE" });
        mostrarAlerta("Equipamento excluído!", "success");
        carregarEquipamentos();
    } catch (err) {
        mostrarAlerta(err.message, "danger");
    }
}

carregarEstudios().then(carregarEquipamentos);