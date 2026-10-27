// DJ Crate frontend logic
window.addEventListener('pywebviewready', function() {
  console.log('pywebview is ready');
  if (window.pywebview && window.pywebview.api) {
    if (typeof loadCrates === 'function') {
      loadCrates();
    }
  }
});

document.addEventListener('DOMContentLoaded', function() {
  console.log('DJ Crate DOM loaded');
});
