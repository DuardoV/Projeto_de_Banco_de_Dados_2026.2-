let artistasCache = [];

async function carregarArtistas() {
    try {
        artistasCache = await apiRequest("/api/artistas");
        const tbody = document.getElementById("tabela-artistas");
        tbody.innerHTML = artistasCache.map(a => `
            <tr>
                <td>${a.idPessoa}</td>
                <td>
                    ${a.temFoto
                        ? `<img src="/api/artistas/${a.idPessoa}/foto?t=${Date.now()}" class="avatar-thumb" alt="Foto">`
                        : `<span class="badge bg-light text-muted border">Sem foto</span>`}
                </td>
                <td>${a.nome}</td>
                <td>${a.telefone}</td>
                <td>${a.email}</td>
                <td class="text-end">
                    <button class="btn btn-sm btn-outline-primary me-1" onclick="editarArtista(${a.idPessoa})">Editar</button>
                    <button class="btn btn-sm btn-outline-danger" onclick="excluirArtista(${a.idPessoa})">Excluir</button>
                </td>
            </tr>
        `).join("");
    } catch (err) {
        mostrarAlerta(err.message, "danger");
    }
}

document.getElementById("form-artista").addEventListener("submit", async (e) => {
    e.preventDefault();
    const id = document.getElementById("artista-id").value;
    const formData = new FormData();
    formData.append("nome", document.getElementById("nome").value);
    formData.append("telefone", document.getElementById("telefone").value);
    formData.append("email", document.getElementById("email").value);

    const fileInput = document.getElementById("foto");
    if (fileInput.files.length > 0) {
        formData.append("foto", fileInput.files[0]);
    }

    try {
        const url = id ? `/api/artistas/${id}` : "/api/artistas";
        const method = id ? "PUT" : "POST";
        await apiRequest(url, { method, body: formData });
        mostrarAlerta(id ? "Artista atualizado!" : "Artista cadastrado via Procedure!", "success");
        resetarForm();
        carregarArtistas();
    } catch (err) {
        mostrarAlerta(err.message, "danger");
    }
});

function editarArtista(id) {
    const a = artistasCache.find(x => x.idPessoa === id);
    if (!a) return;
    document.getElementById("artista-id").value = a.idPessoa;
    document.getElementById("nome").value = a.nome;
    document.getElementById("telefone").value = a.telefone;
    document.getElementById("email").value = a.email;
    document.getElementById("form-titulo").textContent = `Editando Artista #${a.idPessoa}`;
    document.getElementById("btn-cancelar").classList.remove("d-none");
}

function resetarForm() {
    document.getElementById("form-artista").reset();
    document.getElementById("artista-id").value = "";
    document.getElementById("form-titulo").innerHTML = "Cadastrar Artista (usa <code>sp_cadastrar_artista</code> + <code>BYTEA</code>)";
    document.getElementById("btn-cancelar").classList.add("d-none");
}

async function excluirArtista(id) {
    if (!confirm(`Deseja excluir o artista #${id}?`)) return;
    try {
        await apiRequest(`/api/artistas/${id}`, { method: "DELETE" });
        mostrarAlerta("Artista excluído com sucesso!", "success");
        carregarArtistas();
    } catch (err) {
        mostrarAlerta(`Não foi possível excluir (integridade referencial): ${err.message}`, "danger");
    }
}

carregarArtistas();