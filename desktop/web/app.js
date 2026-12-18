// DJ Crate - Frontend Logic

(function() {
  'use strict';

  let currentCrateId = null;
  let cratesList = [];
  let currentCrateData = null;
  let isOpeningBatch = false;

  const btnImport = document.getElementById('btn-import');
  const cratesListEl = document.getElementById('crates-list');
  const crateEmptyEl = document.getElementById('crate-empty');
  const crateContentEl = document.getElementById('crate-content');
  const crateTitleEl = document.getElementById('crate-title');
  const crateSummaryEl = document.getElementById('crate-summary');
  const btnOpenAll = document.getElementById('btn-open-all');
  const btnDeleteCrate = document.getElementById('btn-delete-crate');
  const progressBarContainer = document.getElementById('progress-bar-container');
  const progressTextEl = document.getElementById('progress-text');
  const progressFillEl = document.getElementById('progress-fill');
  const btnStopOpen = document.getElementById('btn-stop-open');
  const tracksContainerEl = document.getElementById('tracks-container');

  const hubNavEl = document.getElementById('hub-nav');
  const hubNavMetaEl = document.getElementById('hub-nav-meta');
  const hubContentEl = document.getElementById('hub-content');
  const hubSummaryEl = document.getElementById('hub-summary');
  const hubGridEl = document.getElementById('hub-grid');
  const btnHubRefresh = document.getElementById('btn-hub-refresh');
  let hubLoading = false;
  let startupDone = false;

  function init() {
    hubNavEl.addEventListener('click', showHub);
    hubNavEl.addEventListener('keydown', function(e) {
      if (e.key === 'Enter' || e.key === ' ') {
        e.preventDefault();
        showHub();
      }
    });
    btnHubRefresh.addEventListener('click', loadHub);
    btnImport.addEventListener('click', handleImport);
    btnOpenAll.addEventListener('click', handleOpenAll);
    btnStopOpen.addEventListener('click', handleStopOpen);
    btnDeleteCrate.addEventListener('click', handleDeleteCrate);

    // Keyboard shortcut Ctrl+O
    window.addEventListener('keydown', function(e) {
      if ((e.ctrlKey || e.metaKey) && (e.key === 'o' || e.key === 'O')) {
        e.preventDefault();
        handleImport();
      }
    });

    window.addEventListener('dragover', function(e) {
      e.preventDefault();
      e.stopPropagation();
    });

    window.addEventListener('drop', function(e) {
      e.preventDefault();
      e.stopPropagation();
      handleFileDrop(e);
    });

    // Load initial crates and version when pywebview is ready
    if (window.pywebview && window.pywebview.api) {
      loadVersion();
      refreshCrates();
    } else {
      window.addEventListener('pywebviewready', function() {
        loadVersion();
        refreshCrates();
      });
    }
  }

  function getApi() {
    return window.pywebview ? window.pywebview.api : null;
  }

  async function loadVersion() {
    const api = getApi();
    if (!api || !api.get_version) return;
    try {
      const ver = await api.get_version();
      const verEl = document.getElementById('app-version');
      if (verEl && ver) {
        verEl.textContent = 'v' + ver;
      }
    } catch (e) {
      console.debug('Failed to load version:', e);
    }
  }

  async function handleImport() {
    const api = getApi();
    if (!api) return;

    try {
      const selectedPath = await api.pick_file();
      if (selectedPath) {
        await importPath(selectedPath);
      }
    } catch (err) {
      showError('Failed to open file picker: ' + err);
    }
  }

  async function importPath(filePath) {
    const api = getApi();
    if (!api) return;

    try {
      const res = await api.import_file(filePath);
      if (res && res.success) {
        await refreshCrates(res.crateId);
      } else {
        showError(res ? res.error : 'Import failed');
      }
    } catch (err) {
      showError('Import failed: ' + err);
    }
  }

  async function handleFileDrop(e) {
    const dt = e.dataTransfer;
    if (!dt || !dt.files || dt.files.length === 0) return;

    const file = dt.files[0];
    const api = getApi();
    if (!api) return;

    // In desktop WebView2, file.path is usually populated
    if (file.path) {
      await importPath(file.path);
    } else {
      // Fallback: read text and call import_content
      try {
        const text = await file.text();
        const res = await api.import_content(text);
        if (res && res.success) {
          await refreshCrates(res.crateId);
        } else {
          showError(res ? res.error : 'Import failed');
        }
      } catch (err) {
        showError('Failed to read dropped file: ' + err);
      }
    }
  }

  async function refreshCrates(targetCrateId) {
    if (typeof targetCrateId !== 'string') {
      targetCrateId = null;
    }
    const api = getApi();
    if (!api) return;

    try {
      cratesList = await api.list_crates();
      renderSidebar();

      if (targetCrateId) {
        selectCrate(targetCrateId);
      } else if (currentCrateId && cratesList.some(c => c.id === currentCrateId)) {
        selectCrate(currentCrateId);
      } else if (!startupDone || !hubContentEl.classList.contains('hidden')) {
        // A1: the app opens on the Library Hub; crates stay one click away in the sidebar.
        startupDone = true;
        showHub();
      } else if (cratesList.length > 0) {
        selectCrate(cratesList[0].id);
      } else {
        showEmptyState();
      }
    } catch (err) {
      console.error('Failed to refresh crates:', err);
    }
  }

  function renderSidebar() {
    while (cratesListEl.firstChild) {
      cratesListEl.removeChild(cratesListEl.firstChild);
    }

    cratesList.forEach(function(crate) {
      const item = document.createElement('div');
      item.className = 'crate-item' + (crate.id === currentCrateId ? ' active' : '');
      item.tabIndex = 0;
      item.setAttribute('role', 'button');
      item.setAttribute('aria-label', crate.name + ', ' + crate.trackCount + ' tracks');

      const nameEl = document.createElement('div');
      nameEl.className = 'crate-item-name';
      nameEl.textContent = crate.name;

      const metaEl = document.createElement('div');
      metaEl.className = 'crate-item-meta';

      const tracksCountEl = document.createElement('span');
      tracksCountEl.textContent = crate.trackCount + (crate.trackCount === 1 ? ' track' : ' tracks');

      const progressEl = document.createElement('span');
      progressEl.id = 'crate-progress-' + crate.id;
      progressEl.textContent = crate.openedCount + '/' + crate.trackCount + ' opened';

      metaEl.appendChild(tracksCountEl);
      metaEl.appendChild(progressEl);

      item.appendChild(nameEl);
      item.appendChild(metaEl);

      item.addEventListener('click', function() {
        selectCrate(crate.id);
      });

      item.addEventListener('keydown', function(e) {
        if (e.key === 'Enter' || e.key === ' ') {
          e.preventDefault();
          selectCrate(crate.id);
        }
      });

      cratesListEl.appendChild(item);
    });
  }

  async function selectCrate(crateId) {
    currentCrateId = crateId;
    const api = getApi();
    if (!api) return;

    renderSidebar();

    try {
      const crate = await api.get_crate(crateId);
      if (!crate) {
        showEmptyState();
        return;
      }
      currentCrateData = crate;
      renderCrateDetail(crate);
    } catch (err) {
      showError('Failed to load crate: ' + err);
    }
  }

  function showEmptyState() {
    hideHub();
    currentCrateId = null;
    currentCrateData = null;
    crateEmptyEl.classList.remove('hidden');
    crateContentEl.classList.add('hidden');
    progressBarContainer.classList.add('hidden');
  }

  function formatDate(isoString) {
    if (!isoString) return '';
    try {
      const d = new Date(isoString);
      if (isNaN(d.getTime())) return isoString;
      const day = d.getDate();
      const monthNames = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];
      const month = monthNames[d.getMonth()];
      const year = d.getFullYear();
      return day + ' ' + month + ' ' + year;
    } catch (e) {
      return isoString;
    }
  }

  function renderCrateDetail(crate) {
    hideHub();
    crateEmptyEl.classList.add('hidden');
    crateContentEl.classList.remove('hidden');
    crateContentEl.classList.remove('entering');
    void crateContentEl.offsetWidth;
    crateContentEl.classList.add('entering');

    const crateInfo = crate.crate || {};
    crateTitleEl.textContent = crateInfo.name || 'Untitled Crate';

    const tracks = crate.tracks || [];
    const totalTracks = tracks.length;
    let linksCount = 0;
    let openedCount = 0;

    tracks.forEach(function(t) {
      if (t.link && t.link.url) linksCount++;
      if (t.isOpened) openedCount++;
    });

    const noLinksCount = totalTracks - linksCount;
    const dateFormatted = formatDate(crateInfo.exportedAt || crateInfo.createdAt);

    let summaryParts = [
      totalTracks + (totalTracks === 1 ? ' track' : ' tracks'),
      linksCount + (linksCount === 1 ? ' link' : ' links')
    ];
    if (noLinksCount > 0) {
      summaryParts.push(noLinksCount + ' without link');
    }
    if (dateFormatted) {
      summaryParts.push('exported ' + dateFormatted);
    }
    crateSummaryEl.textContent = summaryParts.join(' · ');

    // Update Open All button label
    updateOpenAllButton(openedCount, linksCount);

    // Render tracks
    renderTracksList(tracks);
  }

  function updateOpenAllButton(openedCount, linksCount) {
    const remaining = linksCount - openedCount;
    if (linksCount === 0) {
      btnOpenAll.textContent = 'Open all links';
      btnOpenAll.disabled = true;
    } else if (remaining <= 0) {
      btnOpenAll.textContent = 'All links opened';
      btnOpenAll.disabled = true;
    } else if (openedCount > 0) {
      btnOpenAll.textContent = 'Open remaining (' + remaining + ')';
      btnOpenAll.disabled = false;
    } else {
      btnOpenAll.textContent = 'Open all links';
      btnOpenAll.disabled = false;
    }
  }

  function renderTracksList(tracks) {
    while (tracksContainerEl.firstChild) {
      tracksContainerEl.removeChild(tracksContainerEl.firstChild);
    }

    tracks.forEach(function(track) {
      const row = document.createElement('div');
      row.className = 'track-row';
      row.id = 'track-row-' + track.scTrackId;
      row.tabIndex = 0;
      row.setAttribute('role', 'listitem');
      row.setAttribute('aria-label', (track.title || '') + ' by ' + (track.artist || ''));

      // Artwork slot
      const artworkSlot = document.createElement('div');
      artworkSlot.className = 'track-artwork-slot';

      const rawArtwork = track.artworkUrl ? String(track.artworkUrl).trim() : '';
      if (/^https?:\/\//i.test(rawArtwork)) {
        const img = document.createElement('img');
        img.className = 'track-artwork-img';
        img.src = rawArtwork;
        img.alt = '';
        img.onerror = function() {
          artworkSlot.removeChild(img);
          const ph = createArtworkPlaceholder();
          artworkSlot.appendChild(ph);
        };
        artworkSlot.appendChild(img);
      } else {
        artworkSlot.appendChild(createArtworkPlaceholder());
      }
      row.appendChild(artworkSlot);

      const infoEl = document.createElement('div');
      infoEl.className = 'track-info';

      const titleRow = document.createElement('div');
      titleRow.className = 'track-title-row';

      const titleEl = document.createElement('span');
      titleEl.className = 'track-title';
      titleEl.textContent = track.title || 'Unknown Title';
      titleRow.appendChild(titleEl);

      const checkEl = document.createElement('span');
      checkEl.className = 'track-opened-check';
      checkEl.id = 'check-' + track.scTrackId;
      checkEl.dataset.trackId = String(track.scTrackId);
      if (track.isOpened) {
        checkEl.textContent = '✓';
      }
      titleRow.appendChild(checkEl);

      const artistEl = document.createElement('span');
      artistEl.className = 'track-artist';
      artistEl.textContent = track.artist || 'Unknown Artist';

      infoEl.appendChild(titleRow);
      infoEl.appendChild(artistEl);
      row.appendChild(infoEl);

      // Chip tag: GENRE · ENERGY · VOCAL · STATUS (skip nulls, textual marker on status != Untested)
      const chipsEl = document.createElement('div');
      chipsEl.className = 'track-chips';

      const tags = track.tags || {};
      const genre = tags.genre && tags.genre.trim();
      const energy = tags.energy && tags.energy.trim();
      const vocal = tags.vocal && tags.vocal.trim();
      const rawStatus = (tags.status && tags.status.trim()) || 'Untested';

      const tagParts = [];
      if (genre) tagParts.push({ text: genre, cls: 'tag-part' });
      if (energy) tagParts.push({ text: energy, cls: 'tag-part' });
      if (vocal) tagParts.push({ text: vocal, cls: 'tag-part' });

      // STATUS besides Untested gets a textual indicator
      const stLower = rawStatus.toLowerCase();
      let statusText = rawStatus;
      let statusClass = 'tag-status-untested';
      if (stLower === 'proven') {
        statusText = '★ ' + rawStatus;
        statusClass = 'tag-status-proven';
      } else if (stLower === 'flopped') {
        statusText = '✕ ' + rawStatus;
        statusClass = 'tag-status-flopped';
      } else if (stLower !== 'untested') {
        statusText = '• ' + rawStatus;
        statusClass = 'tag-status-custom';
      }
      tagParts.push({ text: statusText, cls: statusClass });

      const chipTag = document.createElement('div');
      chipTag.className = 'tag-chip';
      chipTag.title = tagParts.map(function(p) { return p.text; }).join(' · ');

      tagParts.forEach(function(item, idx) {
        if (idx > 0) {
          const sep = document.createElement('span');
          sep.className = 'tag-dot';
          sep.textContent = '·';
          chipTag.appendChild(sep);
        }
        const span = document.createElement('span');
        span.className = item.cls;
        span.textContent = item.text;
        chipTag.appendChild(span);
      });

      chipsEl.appendChild(chipTag);
      row.appendChild(chipsEl);

      // Link host with status dot
      const linkMetaEl = document.createElement('div');
      linkMetaEl.className = 'track-link-meta';

      if (track.link && track.link.url) {
        const dot = document.createElement('span');
        dot.className = 'status-dot' + (track.link.status === 'alive' ? ' alive' : '');
        dot.setAttribute('aria-hidden', 'true');

        const hostEl = document.createElement('span');
        hostEl.className = 'link-host-text';
        hostEl.textContent = track.link.host || 'link';

        linkMetaEl.appendChild(dot);
        linkMetaEl.appendChild(hostEl);
      } else {
        const noLinkText = document.createElement('span');
        noLinkText.className = 'link-host-text';
        noLinkText.style.opacity = '0.5';
        noLinkText.textContent = 'No link';
        linkMetaEl.appendChild(noLinkText);
      }
      row.appendChild(linkMetaEl);

      const actionsEl = document.createElement('div');
      actionsEl.className = 'track-actions';

      const btnOpen = document.createElement('button');
      btnOpen.className = 'btn btn-sm btn-secondary';
      btnOpen.textContent = 'Open';
      btnOpen.setAttribute('aria-label', 'Open download link for ' + (track.title || ''));
      if (!track.link || !track.link.url) {
        btnOpen.disabled = true;
      } else {
        btnOpen.addEventListener('click', function(e) {
          e.stopPropagation();
          handleOpenSingleLink(track.scTrackId);
        });
      }

      const btnCopyTags = document.createElement('button');
      btnCopyTags.className = 'btn btn-sm btn-secondary';
      btnCopyTags.textContent = 'Copy tags';
      btnCopyTags.setAttribute('aria-label', 'Copy tags for ' + (track.title || ''));
      btnCopyTags.addEventListener('click', function(e) {
        e.stopPropagation();
        handleCopyTags(track, btnCopyTags);
      });

      actionsEl.appendChild(btnOpen);
      actionsEl.appendChild(btnCopyTags);
      row.appendChild(actionsEl);

      // Enter or Space key on row activates link (ignoring inner button presses)
      row.addEventListener('keydown', function(e) {
        if (e.target === row && (e.key === 'Enter' || e.key === ' ')) {
          e.preventDefault();
          if (track.link && track.link.url) {
            handleOpenSingleLink(track.scTrackId);
          }
        }
      });

      tracksContainerEl.appendChild(row);
    });
  }

  function createArtworkPlaceholder() {
    const ph = document.createElement('div');
    ph.className = 'track-artwork-placeholder';
    ph.textContent = '♪';
    ph.setAttribute('aria-hidden', 'true');
    return ph;
  }

  async function handleOpenSingleLink(scTrackId) {
    if (!currentCrateId) return;
    const api = getApi();
    if (!api) return;

    try {
      const res = await api.open_link(currentCrateId, scTrackId);
      if (res && res.success) {
        markTrackAsOpened(scTrackId);
      } else {
        showError(res ? res.error : 'Failed to open link');
      }
    } catch (err) {
      showError('Failed to open link: ' + err);
    }
  }

  function formatCopyTags(tags) {
    tags = tags || {};
    const genre = (tags.genre && tags.genre.trim()) || '-';
    const energy = (tags.energy && tags.energy.trim()) || '-';
    const vocal = (tags.vocal && tags.vocal.trim()) || '-';
    const status = (tags.status && tags.status.trim()) || 'Untested';
    return 'GENRE: ' + genre + ' | ENERGY: ' + energy + ' | VOCAL: ' + vocal + ' | STATUS: ' + status;
  }

  async function handleCopyTags(track, buttonEl) {
    const text = formatCopyTags(track.tags);

    let copied = false;
    const api = getApi();
    if (api && api.copy_text) {
      try {
        const res = await api.copy_text(text);
        if (res && res.success) copied = true;
      } catch (e) {
        console.warn('api.copy_text failed, trying clipboard API:', e);
      }
    }

    if (!copied && navigator.clipboard && navigator.clipboard.writeText) {
      try {
        await navigator.clipboard.writeText(text);
        copied = true;
      } catch (e) {
        console.warn('navigator.clipboard failed:', e);
      }
    }

    if (buttonEl) {
      if (!buttonEl.dataset.origText) {
        buttonEl.dataset.origText = buttonEl.textContent;
      }
      if (buttonEl._copyTimer) {
        clearTimeout(buttonEl._copyTimer);
      }
      if (copied) {
        buttonEl.textContent = '✓ Copied';
        buttonEl.classList.remove('btn-copied');
        void buttonEl.offsetWidth;
        buttonEl.classList.add('btn-copied');
      } else {
        buttonEl.classList.remove('btn-copied');
        buttonEl.textContent = 'Copy failed';
      }
      buttonEl._copyTimer = setTimeout(function() {
        buttonEl.classList.remove('btn-copied');
        if (buttonEl.dataset.origText) {
          buttonEl.textContent = buttonEl.dataset.origText;
          delete buttonEl.dataset.origText;
        }
        buttonEl._copyTimer = null;
      }, 1200);
    }
  }

  async function handleOpenAll() {
    if (!currentCrateData || !currentCrateId || isOpeningBatch) return;

    const api = getApi();
    if (!api) return;

    const tracks = currentCrateData.tracks || [];
    let unopenedCount = 0;
    tracks.forEach(function(t) {
      if (t.link && t.link.url && !t.isOpened) {
        unopenedCount++;
      }
    });

    if (unopenedCount === 0) return;

    if (unopenedCount > 25) {
      const ok = confirm('Open ' + unopenedCount + ' tabs?');
      if (!ok) return;
    }

    isOpeningBatch = true;
    progressBarContainer.classList.remove('hidden');
    progressTextEl.textContent = 'Opening links (0/' + unopenedCount + ')...';
    progressFillEl.style.width = '0%';
    btnStopOpen.disabled = false;
    btnOpenAll.disabled = true;

    try {
      const res = await api.open_all(currentCrateId);
      if (!res || !res.started) {
        isOpeningBatch = false;
        progressBarContainer.classList.add('hidden');
        btnOpenAll.disabled = false;
        if (res && res.error) showError(res.error);
      }
    } catch (err) {
      isOpeningBatch = false;
      progressBarContainer.classList.add('hidden');
      btnOpenAll.disabled = false;
      showError('Failed to start open all: ' + err);
    }
  }

  async function handleStopOpen() {
    btnStopOpen.disabled = true;
    progressTextEl.textContent = 'Stopping...';
    const api = getApi();
    if (api && api.stop_open) {
      await api.stop_open();
    }
  }

  async function handleDeleteCrate() {
    if (!currentCrateId || !currentCrateData) return;
    const crateName = currentCrateData.crate ? currentCrateData.crate.name : 'this crate';
    const ok = confirm('Delete "' + crateName + '"?');
    if (!ok) return;

    const api = getApi();
    if (!api) return;

    try {
      const res = await api.delete_crate(currentCrateId);
      if (res && res.success) {
        await refreshCrates();
      } else {
        showError(res ? res.error : 'Failed to delete crate');
      }
    } catch (err) {
      showError('Failed to delete crate: ' + err);
    }
  }

  function updateSidebarProgress(crateId, openedCount, totalCount) {
    const el = document.getElementById('crate-progress-' + crateId);
    if (el) {
      el.textContent = openedCount + '/' + totalCount + ' opened';
    }
  }

  function clearOpeningRowHighlights() {
    const activeRows = document.querySelectorAll('.track-row.opening');
    for (let i = 0; i < activeRows.length; i++) {
      activeRows[i].classList.remove('opening');
    }
  }

  function highlightOpeningRow(scTrackId) {
    clearOpeningRowHighlights();
    const row = document.getElementById('track-row-' + scTrackId);
    if (row) {
      row.classList.add('opening');
    }
  }

  function markTrackAsOpened(scTrackId) {
    const targetId = String(scTrackId);
    const checks = document.querySelectorAll('.track-opened-check');
    for (let i = 0; i < checks.length; i++) {
      if (checks[i].dataset.trackId === targetId) {
        checks[i].textContent = '✓';
        checks[i].classList.remove('pop');
        void checks[i].offsetWidth;
        checks[i].classList.add('pop');
        break;
      }
    }

    if (currentCrateData && currentCrateData.tracks) {
      for (let t of currentCrateData.tracks) {
        if (String(t.scTrackId) === String(scTrackId)) {
          t.isOpened = true;
          break;
        }
      }

      // Update sidebar counter in place without full list rebuild
      const crateInList = cratesList.find(c => c.id === currentCrateId);
      if (crateInList) {
        let openedCount = 0;
        let linksCount = 0;
        currentCrateData.tracks.forEach(function(t) {
          if (t.isOpened) openedCount++;
          if (t.link && t.link.url) linksCount++;
        });
        crateInList.openedCount = openedCount;
        updateSidebarProgress(currentCrateId, openedCount, crateInList.trackCount);
        updateOpenAllButton(openedCount, linksCount);
      }
    }
  }

  function showError(msg) {
    console.error('DJ Crate Error:', msg);
    alert(msg);
  }

  // Window callbacks called from Python
  window.onLinkOpened = function(crateId, scTrackId, openedCount, totalCount) {
    if (crateId === currentCrateId) {
      highlightOpeningRow(scTrackId);
      markTrackAsOpened(scTrackId);
      progressTextEl.textContent = 'Opened ' + openedCount + '/' + totalCount;
      const pct = Math.round((openedCount / totalCount) * 100);
      progressFillEl.style.width = pct + '%';
    }
  };

  window.onOpenAllFinished = function(crateId, stopped, remainingCount, failedCount) {
    isOpeningBatch = false;
    btnStopOpen.disabled = true;
    clearOpeningRowHighlights();

    if (crateId === currentCrateId) {
      const openedCount = currentCrateData ? currentCrateData.tracks.filter(t => t.isOpened).length : 0;
      const linksCount = currentCrateData ? currentCrateData.tracks.filter(t => t.link && t.link.url).length : 0;
      const remaining = linksCount - openedCount;

      updateOpenAllButton(openedCount, linksCount);

      if (stopped) {
        progressTextEl.textContent = 'Stopped. ' + remaining + ' remaining.';
      } else if (remaining > 0 || (failedCount && failedCount > 0)) {
        progressTextEl.textContent = 'Finished with ' + remaining + ' unopened links.';
      } else {
        progressTextEl.textContent = 'All links opened.';
        progressFillEl.style.width = '100%';
        setTimeout(function() {
          progressBarContainer.classList.add('hidden');
        }, 2000);
      }
    }
  };

  // ---- Library Hub control center (P7 dashboard + A1 setup check, services, actions) ----
  const HUB_REFRESH_MS = 30000;
  let hubTimer = null;
  let hubDeviceNames = {};

  const EVENT_LABELS = {
    'track.added': 'Song added',
    'track.moved': 'Song moved',
    'track.tagged': 'Tag set',
    'track.removed': 'Song removed',
    'source.linked': 'SoundCloud link',
    'download.requested': 'Soulseek request',
    'download.done': 'Download finished',
    'download.failed': 'Download failed',
    'crate.set': 'Crate updated',
    'dup.suspected': 'Possible duplicate'
  };

  function hideHub() {
    hubContentEl.classList.add('hidden');
    hubNavEl.classList.remove('active');
    if (hubTimer) { clearInterval(hubTimer); hubTimer = null; }
  }

  function showHub() {
    currentCrateId = null;
    currentCrateData = null;
    renderSidebar();
    crateEmptyEl.classList.add('hidden');
    crateContentEl.classList.add('hidden');
    hubContentEl.classList.remove('hidden');
    hubNavEl.classList.add('active');
    loadHub();
    if (!hubTimer) {
      hubTimer = setInterval(function() {
        if (!hubContentEl.classList.contains('hidden') && !document.hidden) loadHub(true);
      }, HUB_REFRESH_MS);
    }
  }

  function el(tag, cls, text) {
    const node = document.createElement(tag);
    if (cls) node.className = cls;
    if (text !== undefined && text !== null) node.textContent = String(text);
    return node;
  }

  // Two-column layout (main + side), rebuilt on every render.
  let hubMain = null;
  let hubSide = null;

  function card(title, value, tone, extraCls, parent) {
    const c = el('section', 'hub-card' + (extraCls ? ' ' + extraCls : ''));
    const head = el('div', 'hub-card-head');
    head.appendChild(el('h3', 'hub-card-title', title));
    if (value !== null && value !== undefined) {
      const st = el('span', 'hub-card-status' + (tone ? ' hub-tone-' + tone : ''));
      if (tone) st.appendChild(el('span', 'status-dot hub-dot hub-dot-' + tone));
      st.appendChild(el('span', null, value));
      head.appendChild(st);
    }
    c.appendChild(head);
    (parent || hubGridEl).appendChild(c);
    return c;
  }

  function stat(parent, label, value, sub, tone) {
    const t = el('div', 'hub-stat');
    const top = el('div', 'hub-stat-label');
    if (tone) top.appendChild(el('span', 'status-dot hub-dot hub-dot-' + tone));
    top.appendChild(el('span', null, label));
    t.appendChild(top);
    t.appendChild(el('div', 'hub-stat-value', value));
    if (sub) {
      const sb = el('div', 'hub-stat-sub', sub);
      sb.title = sub;
      t.appendChild(sb);
    }
    parent.appendChild(t);
  }

  function kv(parent, key, value, title) {
    const row = el('div', 'hub-setting');
    row.appendChild(el('span', 'hub-setting-key', key));
    const v = el('span', 'hub-setting-val', value);
    v.title = title || value;
    row.appendChild(v);
    parent.appendChild(row);
    return row;
  }

  function actionTile(parent, title, desc, onClick) {
    const b = el('button', 'hub-action');
    b.type = 'button';
    b.appendChild(el('span', 'hub-action-title', title));
    b.appendChild(el('span', 'hub-action-desc', desc));
    b.addEventListener('click', onClick);
    parent.appendChild(b);
    return b;
  }

  function line(parent, text) {
    parent.appendChild(el('div', 'hub-card-line', text));
  }

  function button(label, cls, onClick, aria) {
    const b = el('button', 'btn btn-sm ' + (cls || 'btn-secondary'), label);
    b.type = 'button';
    if (aria) b.setAttribute('aria-label', aria);
    b.addEventListener('click', onClick);
    return b;
  }

  function shortTime(iso) {
    if (!iso) return 'never';
    const d = new Date(iso);
    if (isNaN(d.getTime())) return iso;
    const mins = Math.round((Date.now() - d.getTime()) / 60000);
    if (mins < 1) return 'just now';
    if (mins < 60) return mins + ' min ago';
    if (mins < 1440) return Math.round(mins / 60) + ' h ago';
    return formatDate(iso);
  }

  function baseName(p) {
    if (!p) return '';
    const parts = String(p).split(/[\\/]/);
    return parts[parts.length - 1];
  }

  let hubToastTimer = null;
  function hubToast(msg, tone) {
    let t = document.getElementById('hub-toast');
    if (!t) {
      t = el('div', 'hub-toast');
      t.id = 'hub-toast';
      t.setAttribute('role', 'status');
      t.setAttribute('aria-live', 'polite');
      document.body.appendChild(t);
    }
    t.textContent = msg;
    t.className = 'hub-toast show' + (tone === 'bad' ? ' hub-toast-bad' : '');
    if (hubToastTimer) clearTimeout(hubToastTimer);
    hubToastTimer = setTimeout(function() { t.className = 'hub-toast'; }, 3500);
  }

  async function hubCall(fnName, args, busyBtn, okMsg) {
    const api = getApi();
    if (!api || !api[fnName]) return null;
    if (busyBtn) busyBtn.disabled = true;
    try {
      const res = await api[fnName].apply(api, args || []);
      if (res && res.success) {
        if (okMsg) hubToast(typeof okMsg === 'function' ? okMsg(res) : okMsg);
      } else if (res && !res.cancelled) {
        hubToast((res && res.error) || 'Something went wrong', 'bad');
      }
      return res;
    } catch (e) {
      hubToast('Something went wrong', 'bad');
      return null;
    } finally {
      if (busyBtn) busyBtn.disabled = false;
    }
  }

  async function loadHub(silent) {
    const api = getApi();
    if (!api || hubLoading) return;
    const fn = api.get_hub_overview ? 'get_hub_overview' : 'get_hub_dashboard';
    hubLoading = true;
    if (!silent) hubSummaryEl.textContent = 'Checking your setup…';
    btnHubRefresh.disabled = true;
    try {
      const res = await api[fn]();
      renderHub(res);
    } catch (err) {
      renderHub({ success: false, error: 'Could not read the library status.' });
    } finally {
      hubLoading = false;
      btnHubRefresh.disabled = false;
    }
  }

  function setPill(level, text) {
    const pill = document.getElementById('hub-pill');
    if (!pill) return;
    pill.className = 'hub-pill hub-pill-' + (level || 'ok');
    pill.textContent = text;
    pill.classList.remove('hidden');
  }

  let setupShowAll = false;
  function renderSetupCheck(doc) {
    const c = card('Setup check', doc.summary, doc.overall, 'hub-card-setup', hubMain);
    const list = el('div', 'hub-checks');
    // Problems first, then things to look at, then info. Passed checks stay folded unless asked.
    const order = { bad: 0, warn: 1, info: 2, ok: 3 };
    const all = (doc.checks || []).slice().sort(function(a, b) { return order[a.level] - order[b.level]; });
    const passed = all.filter(function(x) { return x.level === 'ok'; }).length;
    all.filter(function(x) { return setupShowAll || x.level !== 'ok'; }).forEach(function(chk) {
      const row = el('div', 'hub-check hub-check-' + chk.level);
      row.appendChild(el('span', 'status-dot hub-dot hub-dot-' + chk.level));
      const txt = el('div', 'hub-check-text');
      const head = el('div', 'hub-check-head');
      head.appendChild(el('span', 'hub-check-label', chk.label));
      const det = el('span', 'hub-check-detail', chk.detail);
      det.title = chk.detail || '';
      head.appendChild(det);
      txt.appendChild(head);
      if (chk.fix && chk.level !== 'ok') txt.appendChild(el('div', 'hub-check-fix', chk.fix));
      row.appendChild(txt);
      list.appendChild(row);
    });
    c.appendChild(list);
    if (passed) {
      const t = button(setupShowAll ? 'Hide passed checks' : 'Show ' + passed + ' passed checks', 'btn-secondary', function() {
        setupShowAll = !setupShowAll;
        loadHub(true);
      });
      t.classList.add('hub-check-toggle');
      c.appendChild(t);
    }
  }

  function renderServices(services) {
    const down = services.filter(function(s) { return !s.running; }).length;
    const c = card('Background services', down ? down + ' stopped' : 'All running', down ? 'bad' : 'ok', null, hubSide);
    services.forEach(function(s) {
      const row = el('div', 'hub-svc');
      row.appendChild(el('span', 'status-dot hub-dot hub-dot-' + (s.running ? 'ok' : 'bad')));
      const txt = el('div', 'hub-svc-text');
      txt.appendChild(el('div', 'hub-svc-name', s.label));
      txt.appendChild(el('div', 'hub-card-line', s.detail));
      row.appendChild(txt);
      if (!s.running && s.can_start) {
        const b = button('Start', 'btn-accent', async function() {
          const res = await hubCall('hub_start_service', [s.id], b, function(r) {
            return r.already_running ? s.label + ' is already running' : 'Starting ' + s.label + '…';
          });
          if (res && res.success) setTimeout(function() { loadHub(true); }, 6000);
        }, 'Start ' + s.label);
        row.appendChild(b);
      }
      c.appendChild(row);
    });
    line(c, 'These start by themselves when you sign in to Windows.');
  }

  function renderActions() {
    const c = card('Quick actions', null, null, null, hubMain);
    const grid = el('div', 'hub-action-grid');
    actionTile(grid, 'Open library', 'All songs in Explorer', function(e) { hubCall('hub_open', ['library'], e.currentTarget); });
    actionTile(grid, 'Open drop folder', 'Copy songs here to add them', function(e) { hubCall('hub_open', ['drop'], e.currentTarget); });
    actionTile(grid, 'Open new songs', 'Songs added lately (_BARU)', function(e) { hubCall('hub_open', ['new'], e.currentTarget); });
    actionTile(grid, 'Export crates for VirtualDJ', 'Writes crate lists to _CRATES', function(e) {
      hubCall('hub_export_crates', [], e.currentTarget, function(r) {
        return r.crates + ' crate(s) written to _CRATES' + (r.stems_to_prepare ? ' · ' + r.stems_to_prepare + ' song(s) need stems' : '');
      });
    });
    actionTile(grid, 'Run weekly check', 'Opens a new window, 5–15 min', function(e) {
      hubCall('hub_run_weekly_check', [], e.currentTarget, 'Weekly check started in a new window (5–15 min)');
    });
    actionTile(grid, 'Open last report', 'Result of the last weekly check', function(e) { hubCall('hub_open', ['report'], e.currentTarget); });
    c.appendChild(grid);
    c.appendChild(el('div', 'hub-card-note', 'Songs you copy into the drop folder are named and filed into FILE LAGU\\_BARU within 30 seconds, then sync to the phone.'));
  }

  function renderPhone(phone) {
    const urls = (phone && phone.host_urls) || [];
    const c = card('Connect your phone', urls.length ? 'Ready' : 'No network address', urls.length ? 'ok' : 'warn', null, hubSide);
    if (urls.length) c.appendChild(el('div', 'hub-address', urls[0]));
    if (urls.length) {
      const row = el('div', 'hub-actions');
      row.appendChild(button('Copy address', 'btn-primary', async function(e) {
        const btn = e.currentTarget;
        const res = await hubCall('copy_text', [urls[0]], btn);
        if (res && res.success) {
          btn.textContent = 'Copied';
          btn.classList.add('btn-copied');
          setTimeout(function() { btn.textContent = 'Copy address'; btn.classList.remove('btn-copied'); }, 1500);
        }
      }));
      const keyBox = el('div', 'hub-key hidden');
      row.appendChild(button('Show API key', 'btn-primary', async function(e) {
        const btn = e.currentTarget;
        if (!keyBox.classList.contains('hidden')) {
          keyBox.textContent = '';
          keyBox.classList.add('hidden');
          btn.textContent = 'Show API key';
          return;
        }
        const res = await hubCall('hub_reveal_slskd_key', [], btn);
        if (res && res.success) {
          keyBox.textContent = res.key;
          keyBox.classList.remove('hidden');
          btn.textContent = 'Hide API key';
          // Hide again after a minute so it does not stay on screen.
          setTimeout(function() { keyBox.textContent = ''; keyBox.classList.add('hidden'); btn.textContent = 'Show API key'; }, 60000);
        }
      }));
      c.appendChild(row);
      c.appendChild(keyBox);
    }
    c.appendChild(el('div', 'hub-card-note', (phone && phone.hint) || ''));
    line(c, 'Phone and PC must be on the same Wi-Fi.');
  }

  function renderSettings() {
    const c = card('Settings', null, null, null, hubSide);
    const body = el('div', 'hub-settings');
    c.appendChild(body);
    const api = getApi();
    if (!api || !api.get_hub_settings) return;
    api.get_hub_settings().then(function(res) {
      if (!res || !res.success) return;
      const s = res.data;
      [['Library', s.library_root || 'Not found'], ['Backup', s.backup_dir], ['Weekly reports', s.report_dir]].forEach(function(pair) {
        kv(body, pair[0], pair[1] || '-');
      });
      const acts = el('div', 'hub-actions');
      acts.appendChild(button('Change library folder…', 'btn-primary', async function(e) {
        const r = await hubCall('hub_choose_library', [], e.currentTarget, function(x) { return 'Library set to ' + x.library_root; });
        if (r && r.success) loadHub();
      }));
      body.appendChild(acts);
    }).catch(function() {});
  }

  // Sound-based duplicate scan (fpcalc). Kept between auto-refreshes; report only.
  let hubDupes = null;
  let hubDupesBusy = false;
  function renderSoundDupes(c) {
    const box = el('div', 'hub-dupes');
    if (hubDupes) {
      const g = hubDupes.groups || [];
      box.appendChild(el('div', 'hub-card-line', g.length
        ? g.length + ' song(s) found more than once by sound (of ' + hubDupes.scanned + ')'
        : 'No duplicates by sound in ' + hubDupes.scanned + ' songs'));
      g.slice(0, 8).forEach(function(grp) {
        const item = el('div', 'hub-dupe');
        grp.files.forEach(function(f) {
          const row = el('div', 'hub-dupe-row');
          const keep = f.path === grp.keep;
          const label = baseName(f.path) + ' · ' + (f.ext || '').replace('.', '').toUpperCase() + (f.kbps ? ' ' + f.kbps + ' kbps' : '');
          const t = el('span', 'hub-dupe-name' + (keep ? ' hub-dupe-keep' : ''), (keep ? 'Best: ' : '') + label);
          t.title = f.path;
          row.appendChild(t);
          row.appendChild(button('Show', 'btn-secondary', function(e) { hubCall('hub_reveal_file', [f.path], e.currentTarget); }, 'Show ' + baseName(f.path) + ' in Explorer'));
          item.appendChild(row);
        });
        box.appendChild(item);
      });
      if (g.length) box.appendChild(el('div', 'hub-card-note', 'Nothing was moved. Delete the extra copy yourself if you want, or keep both.'));
    }
    const b = button(hubDupesBusy ? 'Listening to your songs…' : (hubDupes ? 'Scan again' : 'Find duplicates by sound'), 'btn-primary', async function() {
      hubDupesBusy = true;
      b.textContent = 'Listening to your songs…';
      hubToast('Scanning by sound. The first scan takes a minute or two.');
      const r = await hubCall('hub_find_duplicates', [], b);
      hubDupesBusy = false;
      if (r && r.success) hubDupes = r;
      loadHub(true);
    });
    b.disabled = hubDupesBusy;
    box.appendChild(b);
    c.appendChild(box);
  }

  // Club-ready check against CDJ limits (read only). Result kept between auto-refreshes.
  let hubClub = null;
  let hubClubBusy = false;
  let hubClubTarget = 'cdj3000';
  function renderClubCheck() {
    const tone = hubClub ? (hubClub.ready ? 'ok' : 'bad') : null;
    const c = card('Club ready (CDJ)', hubClub ? (hubClub.ready ? 'Ready' : 'Fix first') : null, tone, null, hubMain);
    c.appendChild(el('div', 'hub-card-line', 'Checks your songs before you export them to a USB for club CDJs: file type, sample rate, bit depth, missing files.'));
    if (hubClub) {
      const bad = hubClub.problems.filter(function(p) { return p.bad; }).length;
      line(c, hubClub.songs + ' songs checked for ' + hubClub.target + ' · ' + (bad ? bad + ' will not play' : 'all will play'));
      const box = el('div', 'hub-dupes');
      hubClub.problems.slice(0, 12).forEach(function(p) {
        const row = el('div', 'hub-dupe-row');
        const t = el('span', 'hub-dupe-name', baseName(p.path) + ' · ' + p.issues.join('; '));
        t.title = p.path;
        row.appendChild(t);
        row.appendChild(button('Show', 'btn-secondary', function(e) { hubCall('hub_reveal_file', [p.path], e.currentTarget); }, 'Show ' + baseName(p.path) + ' in Explorer'));
        box.appendChild(row);
      });
      if (hubClub.problems.length > 12 || hubClub.more) box.appendChild(el('div', 'hub-card-note', 'More in: dj-hub club-check --all-songs'));
      if (hubClub.problems.length) box.appendChild(el('div', 'hub-card-note', 'Nothing was changed. Convert these songs to 16 or 24 bit WAV/AIFF, or MP3 320, before the gig.'));
      c.appendChild(box);
    }
    const acts = el('div', 'hub-actions');
    const sel = el('select', 'hub-select');
    sel.setAttribute('aria-label', 'Club player');
    [['cdj3000', 'CDJ-3000 / 3000X'], ['nxs2', 'CDJ-2000NXS2'], ['old', 'CDJ-2000NXS or older']].forEach(function(o) {
      const op = el('option', null, o[1]);
      op.value = o[0];
      if (o[0] === hubClubTarget) op.selected = true;
      sel.appendChild(op);
    });
    sel.addEventListener('change', function() { hubClubTarget = sel.value; });
    acts.appendChild(sel);
    const b = button(hubClubBusy ? 'Checking…' : (hubClub ? 'Check again' : 'Check for club'), 'btn-primary', async function() {
      hubClubBusy = true;
      b.textContent = 'Checking…';
      const r = await hubCall('hub_club_check', [hubClubTarget], b);
      hubClubBusy = false;
      if (r && r.success) hubClub = r;
      loadHub(true);
    });
    b.disabled = hubClubBusy;
    acts.appendChild(b);
    c.appendChild(acts);
  }

  // djay hot cues -> song files (VirtualDJ reads them). The Hub watcher does this on its own; the button runs it now.
  let hubCues = null;
  let hubCuesBusy = false;
  function renderDjayCues() {
    const tone = hubCues ? (hubCues.errors ? 'warn' : 'ok') : null;
    const c = card('djay hot cues', hubCues ? (hubCues.errors ? 'Try again' : 'Done') : null, tone, null, hubMain);
    c.appendChild(el('div', 'hub-card-line', 'Analyze songs in djay Pro. Their hot cues are added to the song files so VirtualDJ shows them. This runs on its own while the Hub watcher is on.'));
    if (hubCues) {
      line(c, hubCues.written + ' songs got cues · ' + hubCues.up_to_date + ' already had them'
        + (hubCues.kept ? ' · ' + hubCues.kept + ' kept their old Serato cues' : '')
        + (hubCues.skipped_format ? ' · ' + hubCues.skipped_format + ' FLAC/M4A skipped' : '')
        + (hubCues.errors ? ' · ' + hubCues.errors + ' in use, try again later' : ''));
    }
    const acts = el('div', 'hub-actions');
    const b = button(hubCuesBusy ? 'Adding…' : 'Add djay cues now', 'btn-primary', async function() {
      hubCuesBusy = true;
      b.textContent = 'Adding…';
      const r = await hubCall('hub_djay_cues', [], b);
      hubCuesBusy = false;
      if (r && r.success) hubCues = r;
      loadHub(true);
    });
    b.disabled = hubCuesBusy;
    acts.appendChild(b);
    c.appendChild(acts);
  }

  function renderHub(res) {
    while (hubGridEl.firstChild) hubGridEl.removeChild(hubGridEl.firstChild);
    const stats = el('div', 'hub-stats');
    const cols = el('div', 'hub-cols');
    hubMain = el('div', 'hub-col hub-col-main');
    hubSide = el('div', 'hub-col hub-col-side');
    cols.appendChild(hubMain);
    cols.appendChild(hubSide);
    hubGridEl.appendChild(stats);
    hubGridEl.appendChild(cols);

    const doc = res && res.doctor;
    if (doc) {
      setPill(doc.overall, doc.overall === 'ok' ? 'All good' : (doc.overall === 'warn' ? 'Check' : 'Needs fixing'));
      renderSetupCheck(doc);
    }
    if (!res || !res.success) {
      hubSummaryEl.textContent = (res && res.error) || 'Library not available';
      hubNavMetaEl.textContent = 'Library not found';
      if (!doc) setPill('bad', 'Offline');
      stat(stats, 'Library', 'Not found', 'Connect the library drive, then Refresh', 'bad');
      if (doc && doc.services) renderServices(doc.services);
      renderSettings();
      return;
    }
    const d = res.data;
    const lib = d.library || {};
    hubDeviceNames = {};
    (d.devices || []).forEach(function(x) { hubDeviceNames[x.device_id] = x.name; });

    const files = typeof lib.audio_files === 'number' ? lib.audio_files : null;
    const songCount = files !== null ? files : lib.tracks_active;
    hubSummaryEl.textContent = songCount + ' songs · checked ' + shortTime(d.generated_at);

    // At-a-glance strip: the four things checked every day.
    stat(stats, 'Songs', String(songCount),
      files !== null && lib.tracks_active > 0 && files > lib.tracks_active ? lib.tracks_active + ' tracked by the Hub' : 'In your library');

    const s = d.sync || {};
    if (!s.ok) {
      stat(stats, 'Phone sync', 'Unavailable', s.message || '', 'bad');
    } else {
      const peer = (s.peers || [])[0];
      stat(stats, 'Phone sync', s.in_sync ? 'Up to date' : s.need_files + ' files left',
        peer ? peer.name + (peer.connected ? ' · connected' : ' · offline, seen ' + shortTime(peer.last_seen)) : 'No phone paired',
        s.in_sync ? 'ok' : 'warn');
    }

    const q = d.queue || {};
    const qBusy = (q.masuk_files || 0) + (q.soulseek_pending || 0);
    const bs = q.by_source || {};
    stat(stats, 'Incoming', qBusy ? qBusy + ' waiting' : 'Nothing waiting',
      'Browser ' + (bs.browser || 0) + ' · Soulseek ' + (bs.soulseek || 0) + ' · Drop ' + (bs.manual || 0), qBusy ? 'warn' : 'ok');

    const dk = d.disk || {};
    if (!dk.ok) {
      stat(stats, 'Library drive', 'Not reachable', dk.message || '', 'bad');
    } else {
      stat(stats, 'Library drive', dk.free_gb + ' GB free',
        dk.drive + ' · ' + (dk.health || 'unknown') + ' · ' + dk.free_pct + '% free', dk.warning ? 'warn' : 'ok');
    }

    renderActions();
    renderClubCheck();
    renderDjayCues();
    if (doc && doc.services) renderServices(doc.services);
    renderPhone(doc && doc.phone);

    // Details that matter now and then, grouped in one card instead of five.
    const k = d.quarantine || {};
    const dups = k.duplicates || [];
    const st = d.stems || {};
    const det = card('Library details', null, null, null, hubSide);
    kv(det, 'Set aside', (k.karantina_total || 0) + ' in _KARANTINA');
    kv(det, 'Exact duplicates', String(dups.length));
    dups.slice(0, 3).forEach(function(x) { line(det, (x.paths || []).map(baseName).join('  ↔  ')); });
    kv(det, 'Stems ready', st.total ? st.ready + ' of ' + st.total : 'No crate songs yet');
    if (st.total && st.ready < st.total) line(det, 'Export crates, then load "Siapkan Stems" in VirtualDJ.');
    kv(det, 'SoundCloud links', (lib.soundcloud_linked_to_track || 0) + ' of ' + (lib.soundcloud_links || 0) + ' matched');
    (d.devices || []).forEach(function(x) {
      kv(det, x.name, x.last_event ? 'active ' + shortTime(x.last_event) : 'no activity yet');
    });
    det.appendChild(el('div', 'hub-card-note', 'Nothing is ever deleted. Set-aside songs wait in _KARANTINA.'));
    renderSoundDupes(det);
    if (dk.ok && dk.advice) det.appendChild(el('div', 'hub-card-note', dk.advice));

    renderSettings();

    const ev = card('Recent activity', null, null, 'hub-card-activity', hubMain);
    if (!(d.recent_events || []).length) ev.appendChild(el('div', 'hub-card-line', 'No activity yet.'));
    (d.recent_events || []).forEach(function(x) {
      const row = el('div', 'hub-event');
      row.appendChild(el('span', 'hub-event-time', shortTime(x.time)));
      row.appendChild(el('span', 'hub-event-type', EVENT_LABELS[x.type] || x.type));
      row.appendChild(el('span', 'hub-event-dev', hubDeviceNames[x.dev] || x.dev));
      const sum = el('span', 'hub-event-summary', /^(track\.|download\.done)/.test(x.type) ? baseName(x.summary) : x.summary);
      sum.title = x.summary || '';
      row.appendChild(sum);
      ev.appendChild(row);
    });

    const healthy = doc ? doc.overall !== 'bad' : (s.ok && s.in_sync && !dk.warning);
    hubNavMetaEl.textContent = (healthy ? 'All good' : 'Needs attention') + ' · ' + songCount + ' songs';
  }

  document.addEventListener('DOMContentLoaded', init);
})();
