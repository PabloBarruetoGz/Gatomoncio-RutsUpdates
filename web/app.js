const form = document.getElementById('search-form');
const qInput = document.getElementById('q');
const limitInput = document.getElementById('limit');
const list = document.getElementById('list');
const countEl = document.getElementById('count');
const copyBtn = document.getElementById('copyBtn');
const downloadBtn = document.getElementById('downloadBtn');

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  await runSearch();
});

copyBtn.addEventListener('click', async () => {
  const ruts = Array.from(list.querySelectorAll('code')).map(c => c.textContent);
  if (!ruts.length) return;
  await navigator.clipboard.writeText(ruts.join('\n'));
  copyBtn.textContent = '¡Copiado!';
  setTimeout(() => (copyBtn.textContent = 'Copiar RUTs'), 1200);
});

async function runSearch() {
  const q = qInput.value.trim();
  const limit = parseInt(limitInput.value, 10) || 50;

  const url = new URL('/api/ruts', window.location.origin);
  if (q) url.searchParams.set('q', q);
  url.searchParams.set('limit', limit);

  list.innerHTML = '';
  countEl.textContent = '0';
  copyBtn.disabled = true;
  downloadBtn.setAttribute('aria-disabled', 'true');
  downloadBtn.removeAttribute('href');

  try {
    const res = await fetch(url.toString(), { method: 'GET' });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();

    const ruts = (data?.ruts ?? []).map(normalizarRutParaMostrar);
    countEl.textContent = String(ruts.length);

    for (const rut of ruts) {
      const li = document.createElement('li');
      const code = document.createElement('code');
      code.className = 'badge';
      code.textContent = rut;
      li.appendChild(code);
      list.appendChild(li);
    }

    if (ruts.length) {
      copyBtn.disabled = false;
      const blob = new Blob([ruts.join('\n')], { type: 'text/plain;charset=utf-8' });
      const href = URL.createObjectURL(blob);
      downloadBtn.href = href;
      downloadBtn.setAttribute('aria-disabled', 'false');
    }
  } catch (err) {
    console.error('Error buscando RUTs:', err);
    alert('No se pudo obtener RUTs. Revisa la consola del servidor.');
  }
}

function normalizarRutParaMostrar(input) {
  const raw = String(input).replace(/\./g, '').toUpperCase();
  if (raw.includes('-')) {
    const [base, dv] = raw.split('-');
    return formatearBaseDv(base, dv);
  }
  const base = raw.replace(/[^0-9]/g, '');
  const dv = calcularDV(base);
  return formatearBaseDv(base, dv);
}

function calcularDV(base) {
  let suma = 0, multiplicador = 2;
  for (let i = base.length - 1; i >= 0; i--) {
    suma += parseInt(base[i], 10) * multiplicador;
    multiplicador = multiplicador === 7 ? 2 : multiplicador + 1;
  }
  const resto = 11 - (suma % 11);
  if (resto === 11) return '0';
  if (resto === 10) return 'K';
  return String(resto);
}

function formatearBaseDv(base, dv) {
  const withDots = base.replace(/\B(?=(\d{3})+(?!\d))/g, '.');
  return `${withDots}-${dv}`;
}
