function mostrarAlerta(msg, tipo = 'success') {
  document.getElementById('alerta').innerHTML = `
    <div class="alert alert-${tipo} alert-dismissible fade show">
      ${msg}
      <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>`;
}

// ===== AGENDA (VIEW + TRIGGER) =====
async function carregarAgenda() {
  const res = await fetch('/api/agenda');
  const dados = await res.json();
  document.getElementById('tbody-agenda').innerHTML = dados.map(s => `
    <tr>
      <td>${s.idSessao}</td>
      <td>${s.dataHora.replace('T', ' ')}</td>
      <td>${s.artista}</td>
      <td>${s.estudio} (Sala ${s.idSala})</td>
      <td>${s.horaInicio} - ${s.horaFim}</td>
      <td>${s.tipo} (${s.status})</td>
      <td>${s.engenheiros}</td>
      <td><button class="btn btn-sm btn-danger" onclick="excluirSessao(${s.idSessao})">Excluir</button></td>
    </tr>
  `).join('');
}

document.getElementById('form-sessao').addEventListener('submit', async (e) => {
  e.preventDefault();
  const fd = new FormData(e.target);
  const idsEng = (fd.get('idsEngenheiros') || '')
    .split(',').map(v => parseInt(v.trim(), 10)).filter(n => !isNaN(n));

  const payload = {
    idAgendamento: Number(fd.get('idAgendamento')),
    idSala: Number(fd.get('idSala')),
    idSlot: Number(fd.get('idSlot')),
    dataHora: fd.get('dataHora') + ':00',
    tipo: fd.get('tipo'),
    status: 'Agendada',
    idsEngenheiros: idsEng
  };

  const res = await fetch('/api/sessoes', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });

  if (res.ok) {
    mostrarAlerta('Sessão agendada com sucesso!');
    carregarAgenda();
  } else {
    const err = await res.json();
    mostrarAlerta(err.erro || 'Erro ao agendar sessão.', 'danger');
  }
});

async function excluirSessao(id) {
  const res = await fetch(`/api/sessoes/${id}`, { method: 'DELETE' });
  if (res.ok) { mostrarAlerta('Sessão removida.'); carregarAgenda(); }
}

// ===== ARTISTAS (PROCEDURE + BINÁRIO + CRUD) =====
async function carregarArtistas() {
  const res = await fetch('/api/artistas');
  const dados = await res.json();
  document.getElementById('tbody-artistas').innerHTML = dados.map(a => `
    <tr>
      <td>${a.temFoto ? `<img src="/api/artistas/${a.idPessoa}/foto?t=${Date.now()}" width="48" height="48" class="rounded object-fit-cover">` : '—'}</td>
      <td>${a.idPessoa}</td>
      <td>${a.nome}</td>
      <td>${a.telefone}</td>
      <td>${a.email}</td>
      <td>
        <button class="btn btn-sm btn-warning" onclick='editarArtista(${JSON.stringify(a)})'>Editar</button>
        <button class="btn btn-sm btn-danger" onclick="excluirArtista(${a.idPessoa})">Excluir</button>
      </td>
    </tr>
  `).join('');
}

function editarArtista(a) {
  const form = document.getElementById('form-artista');
  form.idPessoa.value = a.idPessoa;
  form.nome.value = a.nome;
  form.telefone.value = a.telefone;
  form.email.value = a.email;
  document.getElementById('titulo-artista').textContent = `Editando Artista #${a.idPessoa}`;
}

document.getElementById('btn-cancelar-artista').addEventListener('click', () => {
  const form = document.getElementById('form-artista');
  form.reset();
  form.idPessoa.value = '';
  document.getElementById('titulo-artista').textContent = 'Novo Artista';
});

document.getElementById('form-artista').addEventListener('submit', async (e) => {
  e.preventDefault();
  const form = e.target;
  const id = form.idPessoa.value;
  const fd = new FormData(form);

  const res = await fetch(id ? `/api/artistas/${id}` : '/api/artistas', {
    method: id ? 'PUT' : 'POST',
    body: fd
  });

  if (res.ok) {
    mostrarAlerta(id ? 'Artista atualizado!' : 'Artista cadastrado via Procedure!');
    form.reset();
    form.idPessoa.value = '';
    document.getElementById('titulo-artista').textContent = 'Novo Artista';
    carregarArtistas();
  } else {
    const err = await res.json();
    mostrarAlerta(err.erro || 'Erro ao salvar artista.', 'danger');
  }
});

async function excluirArtista(id) {
  const res = await fetch(`/api/artistas/${id}`, { method: 'DELETE' });
  if (res.ok) {
    mostrarAlerta('Artista excluído.');
    carregarArtistas();
  } else {
    const err = await res.json();
    mostrarAlerta(err.erro || 'Não foi possível excluir.', 'danger');
  }
}

carregarAgenda();
carregarArtistas();