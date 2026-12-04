(() => {
  const $ = (selector, root = document) => root.querySelector(selector);
  const state = { user: null, register: false, demo: false, areas: [], songs: [], collections: [], members: [], activeArea: null, sort: 'recentes', openCollection: null };
  const palettes = ['cover-0','cover-1','cover-2','cover-3','cover-4'];
  const demoAreas = [{ id: 1, nome: 'Meu espaço', codigoAcesso: 'SONORA' }];
  const demoSongs = [
    { id:'demo-1', areaDeTrabalhoId:1, nome:'Devagar também é caminho', descricao:'Uma canção sobre recomeços', tom:'G', letra:'', publica:false, cifras:[], versoes:[] },
    { id:'demo-2', areaDeTrabalhoId:1, nome:'Casa de janela aberta', descricao:'', tom:'D', letra:'', publica:false, cifras:[], versoes:[] },
    { id:'demo-3', areaDeTrabalhoId:1, nome:'Quase manhã', descricao:'', tom:'Am', letra:'', publica:false, cifras:[], versoes:[] }
  ];
  const estados = { NAO_INICIADO:'Não iniciado', EM_APRENDIZADO:'Aprendendo', PARCIALMENTE_DOMINADO:'Quase lá', DOMINADO:'Dominado' };
  const localData = () => { try { return JSON.parse(localStorage.getItem('sonora.data') || '{}'); } catch { return {}; } };
  const saveLocal = () => localStorage.setItem('sonora.data', JSON.stringify({ areas:state.areas, songs:state.songs, collections:state.collections }));
  const userId = () => state.user?.id;
  const songId = (song) => song?.id ?? song?._id;
  function escapeHtml(value='') { return String(value).replace(/[&<>"']/g, (char) => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[char])); }
  function toast(message) { const node = $('#toast'); node.textContent = message; node.classList.add('show'); clearTimeout(toast.timer); toast.timer = setTimeout(() => node.classList.remove('show'), 2800); }
  async function api(path, options = {}) {
    const formData = options.body instanceof FormData;
    const response = await fetch(path, { ...options, headers: { ...(!formData && options.body != null ? {'Content-Type':'application/json'} : {}), ...(options.headers || {}) } });
    if (!response.ok) { let message = ''; try { message = await response.text(); } catch {} throw Object.assign(new Error(message || `Falha na solicitação (${response.status})`), { status:response.status }); }
    if (response.status === 204) return null;
    const type = response.headers.get('content-type') || '';
    return type.includes('json') ? response.json() : response.text();
  }
  function saveSession() { if (state.user) localStorage.setItem('sonora.session', JSON.stringify({ id:state.user.id, email:state.user.email, localDemo:state.demo })); }
  function setUser(user, demo = false) {
    state.user = user; state.demo = demo; saveSession();
    $('#authScreen').classList.add('hidden');
    const label = (user.email || 'artista').split('@')[0];
    $('#profileName').textContent = label;
    $('#profileEmail').textContent = user.email || 'Demonstração';
    $('#profileAvatar').textContent = (label[0] || 'A').toUpperCase();
    $('#profileAvatarTop').textContent = (label[0] || 'A').toUpperCase();
    $('#profileDialogAvatar').textContent = (label[0] || 'A').toUpperCase();
    $('#profileDialogName').textContent = label;
    $('#profileDialogEmail').textContent = user.email || 'Demonstração';
    refresh();
  }
  function showAuthError(message) { $('#authError').textContent = message; }
  function setAuthMode(register) {
    state.register = register; $('#authError').textContent = '';
    $('#loginTab').classList.toggle('active', !register); $('#registerTab').classList.toggle('active', register);
    $('#authEyebrow').textContent = register ? 'SUA MÚSICA, SEU ESPAÇO' : 'BEM-VINDA DE VOLTA';
    $('#authTitle').textContent = register ? 'Crie sua conta.' : 'Entre no seu espaço.';
    $('#authSubtitle').textContent = register ? 'Comece a guardar as ideias que viram canção.' : 'Suas ideias já estão com saudade.';
    $('#authSubmit').innerHTML = register ? 'Criar minha conta <span>↗</span>' : 'Entrar no Sonora <span>↗</span>';
    $('#authPassword').autocomplete = register ? 'new-password' : 'current-password';
    $('#demoAccess').hidden = register;
    $('#authDivider').hidden = register;
  }
  async function authenticate(event) {
    event.preventDefault(); showAuthError('');
    const email = $('#authEmail').value.trim().toLowerCase(); const senha = $('#authPassword').value;
    try {
      const endpoint = state.register ? '/usuarios' : '/usuarios/login';
      const user = await api(endpoint, { method:'POST', body:JSON.stringify({ email, senha }) });
      setUser({ id:user.id, email:user.email || email }, false);
    } catch (error) {
      if (error instanceof TypeError) showAuthError('Não consegui conectar ao servidor. Confira se a aplicação está iniciada.');
      else if (error.status === 409 || /cadastrad/i.test(error.message)) showAuthError('Este e-mail já está cadastrado. Tente entrar na sua conta.');
      else if (!state.register && error.status >= 400) showAuthError('E-mail ou senha não conferem. Verifique e tente novamente.');
      else showAuthError('Não foi possível criar a conta agora. Confira os dados e tente de novo.');
    }
  }
  function enterDemo() {
    const stored = localData();
    state.areas = stored.areas?.length ? stored.areas : demoAreas.map((area) => ({...area}));
    state.songs = stored.songs?.length ? stored.songs : demoSongs.map((song) => ({...song}));
    state.collections = stored.collections || [];
    setUser({ id:'demo', email:'artista@sonora.demo' }, true);
  }
  function signOut() {
    closeDialog('profileDialog');
    state.user = null; state.demo = false; state.areas = []; state.songs = []; state.collections = []; state.activeArea = null;
    localStorage.removeItem('sonora.session'); $('#authForm').reset(); setAuthMode(false); $('#authScreen').classList.remove('hidden');
  }
  function openProfile() { $('#profileDialog').showModal(); }
  function renderAreas() {
    const active = state.areas.find((area) => String(area.id) === String(state.activeArea)) || state.areas[0];
    state.activeArea = active?.id ?? null;
    $('.workspace-name').textContent = active?.nome || 'Meu espaço';
    $('#workspaceList').innerHTML = state.areas.map((area) => `<button class="${String(area.id)===String(state.activeArea)?'selected':''}" data-area="${escapeHtml(area.id)}"><span class="space-dot"></span>${escapeHtml(area.nome)}</button>`).join('');
    $('#workspaceList').querySelectorAll('[data-area]').forEach((button) => button.addEventListener('click', () => selectArea(button.dataset.area)));
  }
  async function loadMembers() {
    if (state.demo) { $('#membersList').innerHTML = '<div class="member-row"><span class="avatar">A</span><span><strong>Artista</strong><small>Administrador</small></span></div>'; $('#statMembers').textContent = '1'; return; }
    try {
      state.members = await api(`/areas/${state.activeArea}/membros`); $('#statMembers').textContent = state.members.length;
      $('#membersList').innerHTML = state.members.map((member) => { const id=member.usuario?.id; const email=member.usuario?.email || 'Pessoa da banda'; const role=member.papel || 'INTEGRANTE'; return `<div class="member-row"><span class="avatar">${escapeHtml(email[0]?.toUpperCase()||'A')}</span><span><strong>${escapeHtml(email)}</strong><small>${role==='ADMINISTRADOR'?'Administrador':'Integrante'}</small></span><div class="member-tools"><select data-member-role="${escapeHtml(id)}"><option value="INTEGRANTE" ${role==='INTEGRANTE'?'selected':''}>Integrante</option><option value="ADMINISTRADOR" ${role==='ADMINISTRADOR'?'selected':''}>Administrador</option></select><button data-remove-member="${escapeHtml(id)}" title="Remover pessoa">×</button></div></div>`; }).join('');
      $('#membersList').querySelectorAll('[data-member-role]').forEach((select) => select.addEventListener('change', () => updateMemberRole(select.dataset.memberRole, select.value)));
      $('#membersList').querySelectorAll('[data-remove-member]').forEach((button) => button.addEventListener('click', () => removeMember(button.dataset.removeMember)));
    } catch { $('#statMembers').textContent = '—'; $('#membersList').innerHTML = '<p class="detail-sub">Não foi possível carregar a lista de pessoas.</p>'; }
  }
  async function updateMemberRole(id, role) {
    try { await api(`/areas/${state.activeArea}/membros/${id}/papel?papel=${role}&solicitanteId=${userId()}`, { method:'PUT' }); toast('Permissão atualizada.'); await loadMembers(); }
    catch { toast('Somente um administrador pode alterar permissões.'); await loadMembers(); }
  }
  async function removeMember(id) {
    if (!confirm('Remover esta pessoa do espaço?')) return;
    try { await api(`/areas/${state.activeArea}/membros/${id}?solicitanteId=${userId()}`, { method:'DELETE' }); toast('Pessoa removida do espaço.'); await loadMembers(); }
    catch { toast('Não foi possível remover. Administradores não podem remover a si mesmos.'); }
  }
  function renderSongs() {
    const query = $('#filterInput').value.trim().toLocaleLowerCase('pt-BR');
    const songs = state.songs.filter((song) => String(song.areaDeTrabalhoId) === String(state.activeArea) && `${song.nome||''} ${song.descricao||''}`.toLocaleLowerCase('pt-BR').includes(query));
    const sorted = [...songs].sort((a,b) => state.sort === 'az' ? (a.nome||'').localeCompare(b.nome||'','pt-BR') : 0);
    $('#songCount').textContent = songs.length; $('#sectionSongCount').textContent = `(${songs.length})`; $('#statSongs').textContent = songs.length; $('#statRecent').textContent = songs.length ? 'Hoje' : '—';
    $('#songGrid').innerHTML = sorted.map((song,index) => `<article class="song-card" data-song="${escapeHtml(songId(song))}" tabindex="0" role="button" aria-label="Abrir ${escapeHtml(song.nome)}"><div class="cover ${palettes[(index + 1) % palettes.length]}"><span class="cover-glyph">${index%3===1?'✳':'♫'}</span></div><div class="song-meta"><div><h3>${escapeHtml(song.nome || 'Sem título')}</h3><p>${escapeHtml(song.descricao || (song.tom ? `Tom de ${song.tom}` : 'Ideia em construção'))}</p></div><button class="song-menu" aria-label="Opções da música">···</button></div></article>`).join('');
    $('#emptyState').classList.toggle('visible', songs.length === 0); $('#songGrid').style.display = songs.length ? 'grid' : 'none';
    $('#songGrid').querySelectorAll('[data-song]').forEach((card) => {
      const open = (event) => { if (event.target.closest('.song-menu')) { event.stopPropagation(); showSong(card.dataset.song); return; } showSong(card.dataset.song); };
      card.addEventListener('click', open); card.addEventListener('keydown', (event) => { if (event.key === 'Enter' || event.key === ' ') { event.preventDefault(); showSong(card.dataset.song); } });
    });
  }
  function renderCollections() {
    const grid = $('#collectionGrid');
    $('#collectionCount').textContent = `(${state.collections.length})`;
    $('#collectionEmpty').style.display = state.collections.length ? 'none' : 'flex';
    grid.innerHTML = state.collections.map((collection) => {
      const expanded = String(collection.id) === String(state.openCollection);
      const collectionSongs = (collection.musicaIds || []).map((id) => state.songs.find((song) => String(songId(song)) === String(id))).filter(Boolean);
      const options = state.songs.map((song) => `<option value="${escapeHtml(songId(song))}">${escapeHtml(song.nome)}</option>`).join('');
      return `<article class="collection-card" data-collection="${escapeHtml(collection.id)}"><div class="collection-card-head"><span class="collection-icon">▤</span><button class="song-menu collection-delete" data-delete="${escapeHtml(collection.id)}" title="Excluir coleção">···</button></div><strong>${escapeHtml(collection.titulo)}</strong><p>${collectionSongs.length} ${collectionSongs.length === 1 ? 'música' : 'músicas'}</p><button class="collection-add-shortcut" data-open-add="${escapeHtml(collection.id)}">＋ Adicionar música</button>${expanded ? `<div class="collection-song-list">${collectionSongs.map((song) => `<div class="collection-song-row"><span>${escapeHtml(song.nome)}</span><button data-remove-collection-song="${escapeHtml(songId(song))}" title="Remover da coleção">×</button></div>`).join('') || '<small>Esta coleção ainda está vazia.</small>'}</div><div class="collection-actions"><select aria-label="Selecionar música"><option value="">Escolher música...</option>${options}</select><button data-add-collection-song="${escapeHtml(collection.id)}">Adicionar</button></div><div class="collection-title-input"><input value="${escapeHtml(collection.titulo)}" aria-label="Renomear coleção"><button data-rename-collection="${escapeHtml(collection.id)}">Renomear</button></div>` : ''}</article>`;
    }).join('');
    grid.querySelectorAll('.collection-card').forEach((card) => card.addEventListener('click', (event) => {
      const id = card.dataset.collection;
      if (event.target.closest('.collection-delete')) { event.stopPropagation(); deleteCollection(id); return; }
      if (event.target.closest('[data-open-add]')) { event.stopPropagation(); state.openCollection = id; renderCollections(); const select = $(`[data-collection="${CSS.escape(id)}"] select`); select?.focus(); return; }
      if (event.target.closest('[data-add-collection-song]')) { event.stopPropagation(); addSongToCollection(id, $('select', card).value); return; }
      if (event.target.closest('[data-remove-collection-song]')) { event.stopPropagation(); removeSongFromCollection(id, event.target.closest('[data-remove-collection-song]').dataset.removeCollectionSong); return; }
      if (event.target.closest('[data-rename-collection]')) { event.stopPropagation(); renameCollection(id, $('input[aria-label="Renomear coleção"]', card).value); return; }
      if (event.target.closest('select,input')) return;
      state.openCollection = expanded ? null : id; renderCollections();
    }));
  }
  async function refresh() {
    if (!state.user) return;
    if (state.demo) {
      const stored = localData(); state.areas = stored.areas?.length ? stored.areas : state.areas.length ? state.areas : demoAreas.map((area) => ({...area}));
      state.songs = stored.songs || state.songs; state.collections = stored.collections || state.collections;
      if (!state.areas.some((area) => String(area.id) === String(state.activeArea))) state.activeArea = state.areas[0]?.id;
      renderAreas(); renderSongs(); renderCollections(); return;
    }
    try {
      state.areas = await api(`/areas?usuarioId=${encodeURIComponent(userId())}`);
      if (!state.areas.some((area) => String(area.id) === String(state.activeArea))) state.activeArea = state.areas[0]?.id;
      if (state.activeArea) {
        const [songs, collections] = await Promise.all([
          api(`/areas/${state.activeArea}/musicas?usuarioId=${encodeURIComponent(userId())}`),
          api(`/areas/${state.activeArea}/colecoes`).catch(() => [])
        ]);
        state.songs = Array.isArray(songs) ? songs : []; state.collections = Array.isArray(collections) ? collections : [];
        loadMembers();
      } else { state.songs = []; state.collections = []; }
      renderAreas(); renderSongs(); renderCollections();
    } catch { toast('Não consegui carregar seu espaço. Confira se a API e o banco estão ativos.'); }
  }
  async function selectArea(id) {
    state.activeArea = id; renderAreas();
    if (!state.demo) {
      try { const [songs, collections] = await Promise.all([api(`/areas/${id}/musicas?usuarioId=${userId()}`), api(`/areas/${id}/colecoes`)]); state.songs = songs; state.collections = collections; }
      catch { toast('Não foi possível carregar este espaço.'); }
    } else { const stored = localData(); state.songs = (stored.songs || state.songs).filter((song) => String(song.areaDeTrabalhoId) === String(id)); state.collections = (stored.collections || []).filter((collection) => String(collection.areaDeTrabalhoId) === String(id)); }
    renderSongs(); renderCollections();
  }
  function openDialog(id) { const dialog = document.getElementById(id); if (dialog && !dialog.open) dialog.showModal(); }
  function closeDialog(id) { document.getElementById(id)?.close(); }
  function openSongDialog() {
    if (!state.activeArea) { toast('Crie ou entre em um espaço antes de adicionar uma música.'); return; }
    $('#songForm').reset(); openDialog('songDialog'); setTimeout(() => $('#songName').focus(), 50);
  }
  async function createSong(event) {
    event.preventDefault();
    const song = { nome:$('#songName').value.trim(), descricao:$('#songDescription').value.trim(), tom:$('#songKey').value, letra:'', publica:$('#songPublic').checked, cifras:[], versoes:[] };
    if (!song.nome) return;
    try {
      if (state.demo) throw new Error('local');
      state.songs.unshift(await api(`/areas/${state.activeArea}/musicas?usuarioId=${userId()}`, { method:'POST', body:JSON.stringify(song) }));
    } catch (error) {
      if (!state.demo) { toast('Não foi possível salvar no servidor; a música ficou neste navegador.'); state.demo = true; }
      state.songs.unshift({ ...song, id:`local-${Date.now()}`, areaDeTrabalhoId:state.activeArea }); saveLocal();
    }
    closeDialog('songDialog'); renderSongs(); toast('Música criada. A ideia já tem um lugar.');
  }
  async function createArea(event) {
    event.preventDefault(); const nome = $('#workspaceName').value.trim(); if (!nome) return;
    try { if (state.demo) throw new Error('local'); const area = await api(`/areas?usuarioId=${userId()}`, { method:'POST', body:JSON.stringify({ nome, tema:'claro' }) }); state.areas.push(area); state.activeArea = area.id; state.songs = []; state.collections = []; }
    catch { state.demo = true; const area = { id:`local-${Date.now()}`, nome, codigoAcesso:'SONORA' }; state.areas.push(area); state.activeArea = area.id; state.songs = []; state.collections = []; saveLocal(); }
    closeDialog('workspaceDialog'); renderAreas(); renderSongs(); renderCollections(); toast('Seu novo espaço está pronto.');
  }
  async function joinArea(event) {
    event.preventDefault(); const code = $('#inviteCode').value.trim().toUpperCase();
    try { if (state.demo) throw new Error('local'); await api(`/areas/entrar?codigoAcesso=${encodeURIComponent(code)}&usuarioId=${userId()}`, { method:'POST' }); closeDialog('joinDialog'); await refresh(); toast('Você entrou no espaço!'); }
    catch { toast(state.demo ? 'Para entrar em um espaço compartilhado, entre com uma conta conectada à API.' : 'Não consegui entrar. Confira o código e tente novamente.'); }
  }
  async function showSong(id) {
    let song = state.songs.find((item) => String(songId(item)) === String(id)); if (!song) return;
    if (!state.demo && !String(id).startsWith('local-') && !String(id).startsWith('demo-')) { try { song = await api(`/musicas/${encodeURIComponent(id)}`); state.songs = state.songs.map((item) => String(songId(item)) === String(id) ? song : item); } catch {} }
    song.cifras ||= []; song.versoes ||= [];
    const chordCards = song.cifras.map((chord) => `<div class="chord-card"><div class="chord-card-head"><span>${escapeHtml(chord.instrumento)}</span><button data-delete-chord="${escapeHtml(chord.id)}">Remover</button></div><pre>${escapeHtml(chord.conteudo)}</pre></div>`).join('') || '<p class="detail-sub">Adicione cifras para cada instrumento.</p>';
    const versions = song.versoes.map((version) => `<div class="version-row"><span>♫</span><span>${escapeHtml(version.nomeArquivo)}<small> · ${escapeHtml(version.dataEnvio || 'Áudio enviado')}</small></span><button data-delete-version="${escapeHtml(version.id)}">Remover</button></div><div class="comment-area" data-comments="${escapeHtml(version.id)}">${(version.comentarios||[]).map((comment) => `<div class="comment-row"><span>${escapeHtml(comment.texto)}${comment.momentoEmSegundos!=null?` · ${Math.floor(comment.momentoEmSegundos/60)}:${String(comment.momentoEmSegundos%60).padStart(2,'0')}`:''}</span><button data-edit-comment="${escapeHtml(version.id)}|${escapeHtml(comment.id)}|${escapeHtml(comment.texto)}|${comment.momentoEmSegundos??''}">Editar</button><button data-delete-comment="${escapeHtml(version.id)}|${escapeHtml(comment.id)}">Remover</button></div>`).join('')}<form class="comment-form" data-comment-form="${escapeHtml(version.id)}"><input name="texto" required placeholder="Comente esta versão"><input name="momentoEmSegundos" type="number" min="0" placeholder="seg."><button>Comentar</button></form></div>`).join('') || '<p class="detail-sub">Envie um MP3 para guardar uma versão.</p>';
    $('#songDetail').innerHTML = `<div class="modal-eyebrow">NO SEU ESPAÇO · ${song.publica?'PÚBLICA':'PRIVADA'}</div><div class="song-fields"><div><label for="editSongName">NOME</label><input id="editSongName" value="${escapeHtml(song.nome||'')}" maxlength="90"></div><div><label for="editSongKey">TOM</label><select id="editSongKey"><option value="">—</option>${['C','C#','D','D#','E','F','F#','G','G#','A','A#','B','Am','Bm','Cm','Dm','Em','Fm','Gm'].map((key)=>`<option ${song.tom===key?'selected':''}>${key}</option>`).join('')}</select></div></div><label for="editSongDescription">DESCRIÇÃO</label><input id="editSongDescription" value="${escapeHtml(song.descricao||'')}" maxlength="180"><label class="song-public"><input id="editSongPublic" type="checkbox" ${song.publica?'checked':''}> Tornar música pública</label><div class="detail-tabs"><button class="detail-tab active" data-tab="lyricsPane">Letra</button><button class="detail-tab" data-tab="chordsPane">Cifras (${song.cifras.length})</button><button class="detail-tab" data-tab="versionsPane">Versões (${song.versoes.length})</button><button class="detail-tab" data-tab="progressPane">Progresso</button></div><section class="detail-pane" id="lyricsPane"><label for="lyricsEditor">LETRA E ANOTAÇÕES</label><textarea class="detail-editor" id="lyricsEditor" placeholder="Escreva um verso ou qualquer ideia...">${escapeHtml(song.letra||'')}</textarea></section><section class="detail-pane" id="chordsPane" hidden><div id="chordList">${chordCards}</div><form class="chord-form" id="chordForm"><input name="instrumento" required placeholder="Instrumento"><textarea name="conteudo" required placeholder="Cifras e anotações"></textarea><button>Adicionar</button></form></section><section class="detail-pane" id="versionsPane" hidden><div id="versionList">${versions}</div><form class="version-upload" id="versionForm"><input type="file" name="arquivo" accept=".mp3,audio/mpeg" required><button>Enviar MP3</button></form><p class="detail-sub">MP3 · máximo de 3 versões. O servidor ainda não oferece reprodução ou download do áudio.</p></section><section class="detail-pane" id="progressPane" hidden><label for="progressState">MEU PROGRESSO NESTA MÚSICA</label><select id="progressState" class="progress-select">${Object.entries(estados).map(([value,label])=>`<option value="${value}">${label}</option>`).join('')}</select></section><div class="detail-footer"><button class="button-danger" id="deleteSong">Excluir música</button><div class="detail-actions"><button class="button button-quiet" id="closeSong">Fechar</button><button class="button button-dark" id="saveSong">Salvar <span>↗</span></button></div></div>`;
    openDialog('detailDialog');
    $('#songDetail').querySelectorAll('[data-tab]').forEach((button) => button.addEventListener('click', async () => {
      $('#songDetail').querySelectorAll('[data-tab]').forEach((tab) => tab.classList.toggle('active', tab === button));
      $('#songDetail').querySelectorAll('.detail-pane').forEach((pane) => pane.hidden = pane.id !== button.dataset.tab);
      if (button.dataset.tab === 'progressPane' && !state.demo) { try { const progress = await api(`/musicas/${id}/progresso/usuario?usuarioId=${userId()}`); $('#progressState').value = progress.estado; } catch {} }
    }));
    $('#closeSong').addEventListener('click', () => closeDialog('detailDialog'));
    $('#saveSong').addEventListener('click', () => saveSong(id, song));
    $('#deleteSong').addEventListener('click', () => deleteSong(id));
    $('#chordForm').addEventListener('submit', (event) => addChord(event, id, song));
    $('#chordList').querySelectorAll('[data-delete-chord]').forEach((button) => button.addEventListener('click', () => deleteChord(id, button.dataset.deleteChord, song)));
    $('#versionForm').addEventListener('submit', (event) => uploadVersion(event, id, song));
    $('#versionList').querySelectorAll('[data-delete-version]').forEach((button) => button.addEventListener('click', () => deleteVersion(id, button.dataset.deleteVersion)));
    $('#versionList').querySelectorAll('[data-comment-form]').forEach((form) => form.addEventListener('submit', (event) => addComment(event, id, form.dataset.commentForm)));
    $('#versionList').querySelectorAll('[data-delete-comment]').forEach((button) => button.addEventListener('click', () => deleteComment(id, ...button.dataset.deleteComment.split('|'))));
    $('#versionList').querySelectorAll('[data-edit-comment]').forEach((button) => button.addEventListener('click', () => editComment(id, ...button.dataset.editComment.split('|'))));
  }
  async function saveSong(id, song) {
    const data = { nome:$('#editSongName').value.trim(), descricao:$('#editSongDescription').value.trim(), tom:$('#editSongKey').value };
    if (!data.nome) { toast('Informe o nome da música.'); return; }
    song.nome = data.nome; song.descricao = data.descricao; song.tom = data.tom; song.publica = $('#editSongPublic').checked; song.letra = $('#lyricsEditor').value;
    try {
      if (state.demo || String(id).startsWith('local-') || String(id).startsWith('demo-')) throw new Error('local');
      await api(`/musicas/${encodeURIComponent(id)}`, { method:'PUT', body:JSON.stringify(data) });
      await api(`/musicas/${encodeURIComponent(id)}/letra`, { method:'PUT', body:song.letra, headers:{'Content-Type':'text/plain'} });
      await api(`/musicas/${encodeURIComponent(id)}/privacidade?usuarioId=${userId()}&publica=${song.publica}`, { method:'PUT' });
      const progress = $('#progressState')?.value;
      if ($('#progressPane') && !$('#progressPane').hidden && progress) await api(`/musicas/${encodeURIComponent(id)}/progresso?usuarioId=${userId()}&estado=${progress}`, { method:'PUT' });
    } catch { if (!state.demo) toast('Não foi possível salvar tudo no servidor; alterações mantidas neste navegador.'); state.demo = true; saveLocal(); }
    closeDialog('detailDialog'); renderSongs(); toast('Música atualizada.');
  }
  async function addChord(event, id, song) {
    event.preventDefault(); const data = Object.fromEntries(new FormData(event.currentTarget));
    try { if (state.demo || String(id).startsWith('local-') || String(id).startsWith('demo-')) throw new Error('local'); const updated = await api(`/musicas/${id}/cifras`, { method:'POST', body:JSON.stringify(data) }); Object.assign(song, updated); }
    catch { song.cifras.push({ id:`local-${Date.now()}`, ...data }); state.demo = true; saveLocal(); }
    showSong(id);
  }
  async function deleteChord(id, chordId, song) {
    try { if (state.demo || String(id).startsWith('local-') || String(id).startsWith('demo-')) throw new Error('local'); const updated = await api(`/musicas/${id}/cifras/${chordId}`, { method:'DELETE' }); Object.assign(song, updated); }
    catch { song.cifras = song.cifras.filter((chord) => String(chord.id) !== String(chordId)); state.demo = true; saveLocal(); }
    showSong(id);
  }
  async function uploadVersion(event, id) {
    event.preventDefault(); const file = new FormData(event.currentTarget);
    if (!file.get('arquivo')?.name.toLowerCase().endsWith('.mp3')) { toast('Escolha um arquivo MP3.'); return; }
    try { if (state.demo || String(id).startsWith('local-') || String(id).startsWith('demo-')) throw new Error('local'); const updated = await api(`/musicas/${id}/versoes`, { method:'POST', body:file }); state.songs = state.songs.map((song) => String(songId(song)) === String(id) ? updated : song); showSong(id); toast('Versão enviada.'); }
    catch (error) { toast(error.status === 500 ? 'Não foi possível enviar o MP3. O limite é de três versões.' : 'Envio de MP3 requer a API ativa.'); }
  }
  async function deleteVersion(id, versionId) {
    try { const updated = await api(`/musicas/${id}/versoes/${versionId}`, { method:'DELETE' }); state.songs = state.songs.map((song) => String(songId(song)) === String(id) ? updated : song); showSong(id); }
    catch { toast('Não foi possível remover esta versão.'); }
  }
  async function addComment(event, id, versionId) {
    event.preventDefault(); const form = event.currentTarget; const data = Object.fromEntries(new FormData(form));
    try { const updated = await api(`/musicas/${id}/versoes/${versionId}/comentarios?autorId=${userId()}`, { method:'POST', body:JSON.stringify({ texto:data.texto, momentoEmSegundos:data.momentoEmSegundos ? Number(data.momentoEmSegundos) : null }) }); state.songs = state.songs.map((song) => String(songId(song)) === String(id) ? updated : song); showSong(id); }
    catch { toast('Não foi possível registrar o comentário.'); }
  }
  async function deleteComment(id, versionId, commentId) {
    try { const updated = await api(`/musicas/${id}/versoes/${versionId}/comentarios/${commentId}?autorId=${userId()}`, { method:'DELETE' }); state.songs = state.songs.map((song) => String(songId(song)) === String(id) ? updated : song); showSong(id); }
    catch { toast('Só quem escreveu o comentário pode removê-lo.'); }
  }
  async function editComment(id, versionId, commentId, oldText, oldMoment) {
    const texto = prompt('Editar comentário:', oldText); if (texto == null || !texto.trim()) return;
    const momento = prompt('Momento no áudio em segundos (opcional):', oldMoment); if (momento == null) return;
    try { const updated = await api(`/musicas/${id}/versoes/${versionId}/comentarios/${commentId}?autorId=${userId()}`, { method:'PUT', body:JSON.stringify({ texto:texto.trim(), momentoEmSegundos:momento.trim()?Number(momento):null }) }); state.songs = state.songs.map((song) => String(songId(song)) === String(id) ? updated : song); showSong(id); }
    catch { toast('Só quem escreveu o comentário pode alterá-lo.'); }
  }
  async function deleteSong(id) {
    if (!confirm('Excluir esta música? Essa ação não pode ser desfeita.')) return;
    try { if (state.demo || String(id).startsWith('local-') || String(id).startsWith('demo-')) throw new Error('local'); await api(`/musicas/${id}`, { method:'DELETE' }); }
    catch { if (!state.demo) { toast('Não foi possível remover no servidor.'); return; } }
    state.songs = state.songs.filter((song) => String(songId(song)) !== String(id)); saveLocal(); closeDialog('detailDialog'); renderSongs(); renderCollections(); toast('Música removida.');
  }
  async function createCollection(event) {
    event.preventDefault(); const titulo = $('#collectionTitle').value.trim(); if (!titulo) return;
    try { if (state.demo) throw new Error('local'); state.collections.unshift(await api(`/areas/${state.activeArea}/colecoes`, { method:'POST', body:JSON.stringify({ titulo }) })); }
    catch { state.collections.unshift({ id:`local-${Date.now()}`, areaDeTrabalhoId:state.activeArea, titulo, musicaIds:[] }); state.demo = true; saveLocal(); }
    closeDialog('collectionDialog'); renderCollections(); toast('Coleção criada.');
  }
  async function addSongToCollection(id, musicId) {
    if (!musicId) { toast('Escolha uma música primeiro.'); return; }
    try { if (state.demo) throw new Error('local'); const updated = await api(`/colecoes/${id}/musicas/${musicId}`, { method:'PUT' }); state.collections = state.collections.map((c) => String(c.id) === String(id) ? updated : c); }
    catch { const collection = state.collections.find((c) => String(c.id) === String(id)); collection.musicaIds ||= []; if (!collection.musicaIds.includes(musicId)) collection.musicaIds.push(musicId); state.demo = true; saveLocal(); }
    renderCollections();
  }
  async function removeSongFromCollection(id, musicId) {
    try { if (state.demo) throw new Error('local'); const updated = await api(`/colecoes/${id}/musicas/${musicId}`, { method:'DELETE' }); state.collections = state.collections.map((c) => String(c.id) === String(id) ? updated : c); }
    catch { const collection = state.collections.find((c) => String(c.id) === String(id)); collection.musicaIds = (collection.musicaIds||[]).filter((item) => String(item) !== String(musicId)); state.demo = true; saveLocal(); }
    renderCollections();
  }
  async function renameCollection(id, titulo) {
    if (!titulo.trim()) return;
    try { if (state.demo) throw new Error('local'); const updated = await api(`/colecoes/${id}?titulo=${encodeURIComponent(titulo.trim())}`, { method:'PUT' }); state.collections = state.collections.map((c) => String(c.id) === String(id) ? updated : c); }
    catch { const collection = state.collections.find((c) => String(c.id) === String(id)); collection.titulo = titulo.trim(); state.demo = true; saveLocal(); }
    renderCollections(); toast('Coleção renomeada.');
  }
  async function deleteCollection(id) {
    if (!confirm('Excluir esta coleção? As músicas não serão apagadas.')) return;
    try { if (state.demo) throw new Error('local'); await api(`/colecoes/${id}`, { method:'DELETE' }); }
    catch { state.demo = true; }
    state.collections = state.collections.filter((collection) => String(collection.id) !== String(id)); saveLocal(); renderCollections();
  }
  async function shareCode() {
    const area = state.areas.find((item) => String(item.id) === String(state.activeArea));
    if (!area) { toast('Crie ou entre em um espaço primeiro.'); return; }
    if (!area.codigoAcesso && !state.demo) { try { Object.assign(area, await api(`/areas/${area.id}`)); } catch {} }
    const code = area.codigoAcesso || 'SONORA';
    try { await navigator.clipboard.writeText(code); toast(`Código ${code} copiado. Compartilhe com sua banda.`); }
    catch { prompt('Código de acesso do espaço:', code); }
  }
  async function openWorkspaceSettings() {
    const area = state.areas.find((item) => String(item.id) === String(state.activeArea));
    if (!area) { openDialog('workspaceDialog'); return; }
    if (!state.demo && !area.codigoAcesso) { try { Object.assign(area, await api(`/areas/${area.id}`)); } catch {} }
    $('#editWorkspaceName').value = area.nome || ''; $('#workspaceCode').textContent = area.codigoAcesso || '—';
    openDialog('workspaceSettingsDialog');
  }
  async function saveWorkspace() {
    const area = state.areas.find((item) => String(item.id) === String(state.activeArea)); if (!area) return;
    const nome = $('#editWorkspaceName').value.trim(); if (!nome) { toast('Informe o nome do espaço.'); return; }
    try { if (state.demo) throw new Error('local'); const updated = await api(`/areas/${area.id}?usuarioId=${userId()}`, { method:'PUT', body:JSON.stringify({ nome, tema:area.tema || 'claro' }) }); Object.assign(area,updated); }
    catch { if (!state.demo) { toast('Não foi possível alterar o espaço. Talvez você não seja administradora.'); return; } area.nome=nome; saveLocal(); }
    renderAreas(); closeDialog('workspaceSettingsDialog'); toast('Nome do espaço atualizado.');
  }
  async function regenerateCode() {
    const area = state.areas.find((item) => String(item.id) === String(state.activeArea)); if (!area) return;
    try { if (state.demo) throw new Error('local'); Object.assign(area, await api(`/areas/${area.id}/codigo?usuarioId=${userId()}`, { method:'PUT' })); }
    catch { if (!state.demo) { toast('Somente administradores podem gerar um novo código.'); return; } area.codigoAcesso = Math.random().toString(36).slice(2,10).toUpperCase(); saveLocal(); }
    $('#workspaceCode').textContent = area.codigoAcesso; toast('Código de acesso atualizado.');
  }
  async function copyWorkspaceCode() {
    const code = $('#workspaceCode').textContent.trim();
    if (!code || code === '—') { toast('Ainda não há código de convite neste espaço.'); return; }
    try { await navigator.clipboard.writeText(code); toast('Código copiado. É só enviar para sua banda.'); }
    catch { prompt('Copie o código de convite:', code); }
  }
  async function deleteWorkspace() {
    const area = state.areas.find((item) => String(item.id) === String(state.activeArea)); if (!area) return;
    if (!confirm(`Excluir “${area.nome}” e todas as músicas e coleções deste espaço? Essa ação não pode ser desfeita.`)) return;
    try { if (state.demo) throw new Error('local'); await api(`/areas/${area.id}?usuarioId=${userId()}&confirmado=true`, { method:'DELETE' }); }
    catch { if (!state.demo) { toast('Somente a pessoa proprietária pode excluir este espaço.'); return; } }
    state.areas = state.areas.filter((item) => String(item.id) !== String(area.id)); state.songs = state.songs.filter((song) => String(song.areaDeTrabalhoId) !== String(area.id)); state.collections = state.collections.filter((collection) => String(collection.areaDeTrabalhoId) !== String(area.id)); state.activeArea = state.areas[0]?.id ?? null; saveLocal();
    closeDialog('workspaceSettingsDialog'); renderAreas(); renderSongs(); renderCollections(); toast('Espaço excluído.');
  }
  $('#loginTab').addEventListener('click', () => setAuthMode(false)); $('#registerTab').addEventListener('click', () => setAuthMode(true));
  $('#authForm').addEventListener('submit', authenticate); $('#demoAccess').addEventListener('click', enterDemo); $('#profileLogout').addEventListener('click', signOut);
  ['profileAvatar','profileOpen','profileAvatarTop'].forEach((id) => document.getElementById(id).addEventListener('click', openProfile));
  $('#songForm').addEventListener('submit', createSong); $('#workspaceForm').addEventListener('submit', createArea); $('#joinForm').addEventListener('submit', joinArea); $('#collectionForm').addEventListener('submit', createCollection);
  ['newSongButton','heroCreate','emptyCreate'].forEach((id) => document.getElementById(id).addEventListener('click', openSongDialog));
  $('#addWorkspaceMain').addEventListener('click', () => { $('#workspaceForm').reset(); openDialog('workspaceDialog'); });
  $('#joinWorkspace').addEventListener('click', () => { if (state.demo) { toast('Entre com sua conta para usar códigos de acesso.'); return; } $('#joinForm').reset(); openDialog('joinDialog'); });
  $('#workspaceSelect').addEventListener('click', () => { if (state.areas.length > 1) $('#workspaceList').scrollIntoView({behavior:'smooth',block:'center'}); else openDialog('workspaceDialog'); });
  $('#manageWorkspace').addEventListener('click', openWorkspaceSettings);
  $('#copyWorkspaceCode').addEventListener('click', copyWorkspaceCode);
  $('#manageMembers').addEventListener('click', () => { if (!state.activeArea) { toast('Crie ou entre em um espaço primeiro.'); return; } openDialog('membersDialog'); loadMembers(); });
  $('#saveWorkspace').addEventListener('click', saveWorkspace); $('#regenerateCode').addEventListener('click', regenerateCode); $('#deleteWorkspace').addEventListener('click', deleteWorkspace);
  $('#filterInput').addEventListener('input', renderSongs);
  $('#sortButton').addEventListener('click', () => { state.sort = state.sort === 'recentes' ? 'az' : 'recentes'; $('#sortButton').innerHTML = `${state.sort === 'az' ? 'A a Z' : 'Recentes'} <span>⌄</span>`; renderSongs(); });
  $('#searchButton').addEventListener('click', () => { $('#filterInput').focus(); document.querySelector('#musicas').scrollIntoView({behavior:'smooth'}); });
  $('#inviteButton').addEventListener('click', shareCode); $('#statsInvite').addEventListener('click', shareCode);
  $('#newCollection').addEventListener('click', () => { if (!state.activeArea) { toast('Crie um espaço antes de criar coleções.'); return; } $('#collectionForm').reset(); openDialog('collectionDialog'); });
  document.querySelectorAll('[data-close]').forEach((button) => button.addEventListener('click', () => closeDialog(button.dataset.close)));
  document.querySelectorAll('dialog').forEach((dialog) => dialog.addEventListener('click', (event) => { if (event.target === dialog) dialog.close(); }));
  document.addEventListener('keydown', (event) => { if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === 'k') { event.preventDefault(); $('#searchButton').click(); } });
  const session = (() => { try { return JSON.parse(localStorage.getItem('sonora.session') || 'null'); } catch { return null; } })();
  if (session?.id) setUser({ id:session.id, email:session.email }, Boolean(session.localDemo));
})();
