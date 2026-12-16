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

  function init() {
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

  document.addEventListener('DOMContentLoaded', init);
})();
