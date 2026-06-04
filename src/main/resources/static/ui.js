// UI helpers: mobile sidebar toggle and active nav highlighting
(function(){
  function setActiveLinks(){
    const path = location.pathname.split('/').pop() || 'index.html';
    document.querySelectorAll('.sidebar a').forEach(a=>{
      const href = a.getAttribute('href');
      if (href && href.endsWith(path)) a.classList.add('active');
      else a.classList.remove('active');
    });
  }

  // expose toggle for small screens
  window.toggleSidebar = function(){
    const sb = document.querySelector('.sidebar');
    if (!sb) return;
    if (sb.style.display === 'block') sb.style.display = '';
    else sb.style.display = 'block';
  }

  document.addEventListener('DOMContentLoaded', ()=>{
    setActiveLinks();
    // add burger into topbar if missing on small screens
    const tb = document.querySelector('.topbar');
    if (tb && !tb.querySelector('.burger')){
      const btn = document.createElement('button');
      btn.className = 'btn burger';
      btn.style.border='none'; btn.style.background='transparent'; btn.style.padding='6px';
      btn.innerHTML = '☰';
      btn.onclick = toggleSidebar;
      tb.insertBefore(btn, tb.firstChild);
    }
  });
})();
