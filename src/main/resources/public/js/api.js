async function apiRequest(url, options = {}) {
    const res = await fetch(url, options);
    if (res.status === 204) return null;

    const text = await res.text();
    let data = {};
    try { data = text ? JSON.parse(text) : {}; } catch { data = { erro: text }; }

    if (!res.ok) {
        throw new Error(data.erro || `Erro HTTP ${res.status}`);
    }
    return data;
}

function mostrarAlerta(mensagem, tipo = "success") {
    const container = document.getElementById("alert-container");
    if (!container) return alert(mensagem);
    container.innerHTML = `
        <div class="alert alert-${tipo} alert-dismissible fade show" role="alert">
            ${mensagem}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    `;
    window.scrollTo({ top: 0, behavior: "smooth" });
}

function formatarMoeda(valor) {
    return Number(valor || 0).toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
}

function formatarDataHora(iso) {
    if (!iso) return "-";
    return iso.replace("T", " ").substring(0, 16);
}