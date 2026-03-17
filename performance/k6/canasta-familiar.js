import http from 'k6/http';
import { check, group, sleep } from 'k6';
import { Counter, Rate, Trend } from 'k6/metrics';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:3070';
const TEST_TYPE = (__ENV.TEST_TYPE || 'load').toLowerCase();

const responseTimeTrend = new Trend('app_response_time', true);
const businessFlowTrend = new Trend('business_flow_duration', true);
const errorRate = new Rate('app_error_rate');
const createdBaskets = new Counter('created_baskets');
const addedProducts = new Counter('added_products');
const deletedProducts = new Counter('deleted_products');

const defaultHeaders = {
  headers: {
    Accept: 'application/json, text/html, */*',
  },
};

function buildOptions() {
  const profiles = {
    load: {
      executor: 'ramping-vus',
      startVUs: 1,
      stages: [
        { duration: '1m', target: 10 },
        { duration: '3m', target: 10 },
        { duration: '1m', target: 0 },
      ],
      gracefulRampDown: '20s',
    },
    stress: {
      executor: 'ramping-vus',
      startVUs: 1,
      stages: [
        { duration: '1m', target: 15 },
        { duration: '2m', target: 30 },
        { duration: '2m', target: 50 },
        { duration: '1m', target: 0 },
      ],
      gracefulRampDown: '30s',
    },
    spike: {
      executor: 'ramping-vus',
      startVUs: 1,
      stages: [
        { duration: '30s', target: 5 },
        { duration: '20s', target: 60 },
        { duration: '1m', target: 60 },
        { duration: '30s', target: 5 },
        { duration: '20s', target: 0 },
      ],
      gracefulRampDown: '20s',
    },
  };

  const selectedScenario = profiles[TEST_TYPE] || profiles.load;

  return {
    scenarios: {
      [TEST_TYPE]: selectedScenario,
    },
    thresholds: {
      http_req_failed: ['rate<0.05'],
      http_req_duration: ['p(95)<1500', 'p(99)<3000'],
      app_error_rate: ['rate<0.05'],
      business_flow_duration: ['p(95)<5000'],
    },
    summaryTrendStats: ['avg', 'min', 'med', 'max', 'p(90)', 'p(95)', 'p(99)'],
  };
}

export const options = buildOptions();

function randomProductName() {
  const names = [
    'Arroz',
    'Leche',
    'Huevos',
    'Azucar',
    'Cafe',
    'Panela',
    'Lentejas',
    'Pasta',
    'Tomate',
    'Aceite',
  ];
  return `${names[Math.floor(Math.random() * names.length)]}-${__VU}-${__ITER}`;
}

function randomPrice() {
  return Math.floor(Math.random() * 30000) + 1000;
}

function randomQuantity() {
  return Math.floor(Math.random() * 4) + 1;
}

function trackResponse(response, expectedStatuses, name) {
  responseTimeTrend.add(response.timings.duration, { endpoint: name });

  const ok = check(response, {
    [`${name} responde con estado esperado`]: (r) => expectedStatuses.includes(r.status),
  });

  errorRate.add(!ok);
  return ok;
}

function createBasket() {
  const basketName = `k6-canasta-${TEST_TYPE}-${__VU}-${__ITER}`;
  const response = http.post(
    `${BASE_URL}/api/canasta/canastas`,
    { nombreCanasta: basketName },
    {
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
        Accept: 'application/json',
      },
      tags: { endpoint: 'create_basket' },
      redirects: 0,
      timeout: '30s',
    }
  );

  if (!trackResponse(response, [200], 'POST /api/canasta/canastas')) {
    return null;
  }

  let basket = null;
  try {
    basket = response.json();
  } catch (_) {
    basket = null;
  }

  const validBody = check(basket, {
    'la canasta creada tiene id': (data) => data && Number.isInteger(data.id),
    'la canasta creada tiene nombre': (data) => data && typeof data.nombre === 'string' && data.nombre.length > 0,
  });
  errorRate.add(!validBody);

  if (!validBody) {
    return null;
  }

  createdBaskets.add(1);
  return basket;
}

function addProduct(canastaId) {
  const payload = {
    canastaId: String(canastaId),
    nombre: randomProductName(),
    precio: String(randomPrice()),
    cantidad: String(randomQuantity()),
  };

  const response = http.post(`${BASE_URL}/agregar`, payload, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
    },
    tags: { endpoint: 'add_product' },
    redirects: 0,
    timeout: '30s',
  });

  if (!trackResponse(response, [302], 'POST /agregar')) {
    return null;
  }

  addedProducts.add(1);
  return payload;
}

function fetchItems(canastaId) {
  const response = http.get(`${BASE_URL}/api/canasta/items?canastaId=${canastaId}`, {
    tags: { endpoint: 'get_items' },
    timeout: '30s',
    ...defaultHeaders,
  });

  if (!trackResponse(response, [200], 'GET /api/canasta/items')) {
    return [];
  }

  let items = [];
  try {
    items = response.json();
  } catch (_) {
    items = [];
  }

  const validBody = check(items, {
    'items devuelve un arreglo': (data) => Array.isArray(data),
  });
  errorRate.add(!validBody);
  return Array.isArray(items) ? items : [];
}

function fetchSummary(canastaId) {
  const response = http.get(`${BASE_URL}/api/canasta/resumen?canastaId=${canastaId}`, {
    tags: { endpoint: 'get_summary' },
    timeout: '30s',
    ...defaultHeaders,
  });

  if (!trackResponse(response, [200], 'GET /api/canasta/resumen')) {
    return null;
  }

  let summary = null;
  try {
    summary = response.json();
  } catch (_) {
    summary = null;
  }

  const validBody = check(summary, {
    'resumen tiene total': (data) => data && typeof data.total === 'number',
    'resumen tiene cantidadItems': (data) => data && typeof data.cantidadItems === 'number',
  });
  errorRate.add(!validBody);
  return summary;
}

function fetchHistory(canastaId) {
  const response = http.get(`${BASE_URL}/api/canasta/historial?canastaId=${canastaId}`, {
    tags: { endpoint: 'get_history' },
    timeout: '30s',
    ...defaultHeaders,
  });

  if (!trackResponse(response, [200], 'GET /api/canasta/historial')) {
    return [];
  }

  let history = [];
  try {
    history = response.json();
  } catch (_) {
    history = [];
  }

  const validBody = check(history, {
    'historial devuelve un arreglo': (data) => Array.isArray(data),
  });
  errorRate.add(!validBody);
  return Array.isArray(history) ? history : [];
}

function fetchSuggestions() {
  const searchTerm = 'arr';
  const response = http.get(`${BASE_URL}/api/sugerencias?q=${searchTerm}`, {
    tags: { endpoint: 'get_suggestions' },
    timeout: '30s',
    ...defaultHeaders,
  });

  if (!trackResponse(response, [200, 503], 'GET /api/sugerencias')) {
    return null;
  }

  let suggestions = null;
  try {
    suggestions = response.json();
  } catch (_) {
    suggestions = null;
  }

  const validBody = check(suggestions, {
    'sugerencias devuelve lista o mensaje de error controlado': (data) =>
      data && Array.isArray(data.sugerencias),
  });
  errorRate.add(!validBody);
  return suggestions;
}

function downloadPdf(canastaId) {
  const response = http.post(
    `${BASE_URL}/descargar-pdf`,
    { canastaId: String(canastaId) },
    {
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
      },
      tags: { endpoint: 'download_pdf' },
      redirects: 0,
      timeout: '30s',
    }
  );

  const ok = trackResponse(response, [200], 'POST /descargar-pdf');
  const validPdf = check(response, {
    'descargar pdf responde application/pdf': (r) =>
      String(r.headers['Content-Type'] || '').includes('application/pdf'),
  });
  errorRate.add(!(ok && validPdf));
}

function deleteFirstItem(canastaId, items) {
  if (!Array.isArray(items) || items.length === 0) {
    return;
  }

  const itemId = items[0].id;
  const response = http.del(`${BASE_URL}/api/canasta/items/${itemId}?canastaId=${canastaId}`, null, {
    tags: { endpoint: 'delete_item' },
    timeout: '30s',
    ...defaultHeaders,
  });

  if (trackResponse(response, [204], 'DELETE /api/canasta/items/{id}')) {
    deletedProducts.add(1);
  }
}

export default function () {
  const started = Date.now();

  group('Flujo principal de canasta familiar', () => {
    const listResponse = http.get(`${BASE_URL}/api/canasta/canastas`, {
      tags: { endpoint: 'list_baskets' },
      timeout: '30s',
      ...defaultHeaders,
    });
    trackResponse(listResponse, [200], 'GET /api/canasta/canastas');

    const basket = createBasket();
    if (!basket) {
      return;
    }

    sleep(1);

    group('Agregar y consultar productos', () => {
      addProduct(basket.id);
      sleep(1);
      const items = fetchItems(basket.id);
      fetchSummary(basket.id);
      fetchHistory(basket.id);
      deleteFirstItem(basket.id, items);
    });

    sleep(1);

    group('Servicios auxiliares visibles para el usuario', () => {
      fetchSuggestions();
      downloadPdf(basket.id);
    });
  });

  businessFlowTrend.add(Date.now() - started);
  sleep(Math.random() * 2 + 1);
}
