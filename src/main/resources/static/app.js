const routes = [
  { label: 'CBD - Rongai', value: 'cbd-rongai' },
  { label: 'CBD - Githurai', value: 'cbd-githurai' },
  { label: 'CBD - Westlands', value: 'cbd-westlands' },
  { label: 'CBD - Kawangware', value: 'cbd-kawangware' },
];

const modes = ['Matatu', 'Boda', 'Bus'];
const times = ['Normal', 'Peak', 'Rain', 'Night'];

const state = {
  route: routes[0].value,
  mode: modes[0],
  time: times[0],
  paid: '',
};

const elements = {
  screenCalculator: document.getElementById('screen-calculator'),
  screenReport: document.getElementById('screen-report'),
  route: document.getElementById('route'),
  reportRoute: document.getElementById('reportRoute'),
  paid: document.getElementById('paid'),
  amountCharged: document.getElementById('amountCharged'),
  vehicleReg: document.getElementById('vehicleReg'),
  whatHappened: document.getElementById('whatHappened'),
  fareRange: document.getElementById('fareRange'),
  fareSummary: document.getElementById('fareSummary'),
  fareVerdict: document.getElementById('fareVerdict'),
  thankYou: document.getElementById('thankYou'),
  feedList: document.getElementById('feedList'),
};

function mountSelect(select) {
  select.innerHTML = routes.map(route => `<option value="${route.value}">${route.label}</option>`).join('');
}

function mountSegmented(containerId, items, selected, onChange) {
  const container = document.getElementById(containerId);
  container.innerHTML = items.map(item => `
    <button type="button" data-value="${item}" class="${item === selected ? 'active' : ''}">${item}</button>
  `).join('');
  container.querySelectorAll('button').forEach(button => {
    button.addEventListener('click', () => {
      container.querySelectorAll('button').forEach(node => node.classList.remove('active'));
      button.classList.add('active');
      onChange(button.dataset.value);
    });
  });
}

function getQuery() {
  return new URLSearchParams({ route: state.route, mode: state.mode, time: state.time, paid: state.paid || '' });
}

async function refreshQuote() {
  const url = `/api/fare?${getQuery().toString()}`;
  const response = await fetch(url);
  const quote = await response.json();
  elements.fareRange.textContent = `KES ${quote.minFare} - ${quote.maxFare}`;
  elements.fareSummary.textContent = `${quote.route} · ${quote.mode} · ${quote.time} · Estimated KES ${quote.estimatedFare}`;
  elements.fareVerdict.textContent = quote.verdict || 'Enter what you paid to get a verdict.';
}

function showScreen(screen) {
  elements.screenCalculator.classList.toggle('active', screen === 'calculator');
  elements.screenReport.classList.toggle('active', screen === 'report');
}

function prefillReport() {
  elements.reportRoute.value = state.route;
  elements.amountCharged.value = state.paid;
}

function routeLabel(value) {
  return routes.find(route => route.value === value)?.label ?? routes[0].label;
}

async function refreshFeed() {
  const response = await fetch('/api/reports');
  const reports = await response.json();
  elements.feedList.innerHTML = reports.map(report => `
    <article class="feed-item">
      <strong>${report.route} · KES ${report.amountCharged}</strong>
      <div>${report.whatHappened}</div>
      <span>${report.caseNumber} · ${report.vehicleReg || 'No reg'} · ${new Date(report.createdAt).toLocaleString()}</span>
    </article>
  `).join('') || '<div class="feed-item">No reports yet.</div>';
}

function syncStateFromCalculator() {
  state.route = elements.route.value;
  state.paid = elements.paid.value;
}

function syncStateFromReport() {
  state.route = elements.reportRoute.value;
  state.paid = elements.amountCharged.value;
}

mountSelect(elements.route);
mountSelect(elements.reportRoute);

mountSegmented('modeToggle', modes, state.mode, value => {
  state.mode = value;
  refreshQuote();
});

mountSegmented('timeToggle', times, state.time, value => {
  state.time = value;
  refreshQuote();
});

mountSegmented('reportModeToggle', modes, state.mode, value => {
  state.mode = value;
  document.querySelectorAll('#modeToggle button').forEach(button => button.classList.toggle('active', button.dataset.value === value));
  refreshQuote();
});

mountSegmented('reportTimeToggle', times, state.time, value => {
  state.time = value;
  document.querySelectorAll('#timeToggle button').forEach(button => button.classList.toggle('active', button.textContent === value));
  refreshQuote();
});

elements.route.addEventListener('change', () => {
  syncStateFromCalculator();
  elements.reportRoute.value = elements.route.value;
  refreshQuote();
});

elements.reportRoute.addEventListener('change', () => {
  syncStateFromReport();
  elements.route.value = elements.reportRoute.value;
  refreshQuote();
});

elements.paid.addEventListener('input', () => {
  syncStateFromCalculator();
  elements.amountCharged.value = elements.paid.value;
  refreshQuote();
});

elements.amountCharged.addEventListener('input', () => {
  syncStateFromReport();
  elements.paid.value = elements.amountCharged.value;
  refreshQuote();
});

document.getElementById('reportButton').addEventListener('click', () => {
  syncStateFromCalculator();
  prefillReport();
  showScreen('report');
  window.scrollTo({ top: 0, behavior: 'smooth' });
});

document.getElementById('backToCalculator').addEventListener('click', () => {
  showScreen('calculator');
  window.scrollTo({ top: 0, behavior: 'smooth' });
});

document.getElementById('submitReport').addEventListener('click', async () => {
  syncStateFromReport();
  const payload = {
    route: routeLabel(elements.reportRoute.value),
    vehicleMode: state.mode,
    timeBand: state.time,
    amountCharged: Number(elements.amountCharged.value),
    vehicleReg: elements.vehicleReg.value.trim(),
    whatHappened: elements.whatHappened.value,
  };

  const response = await fetch('/api/report', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });

  const saved = await response.json();
  elements.thankYou.classList.remove('hidden');
  elements.thankYou.textContent = `Thank you. Case number ${saved.caseNumber} has been saved.`;
  await refreshFeed();
});

elements.route.value = state.route;
elements.reportRoute.value = state.route;
refreshQuote();
refreshFeed();