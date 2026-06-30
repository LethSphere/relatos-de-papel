import http from "k6/http";
import { check, sleep } from "k6";

const apiUrl = (__ENV.API_URL || "http://localhost:8080/api").replace(/\/$/, "");
const searchTerm = __ENV.LOAD_SEARCH_TERM || __ENV.TEST_PRODUCT_TITLE || "Relatos de Papel";
const sleepSeconds = Number(__ENV.K6_SLEEP || 1);
const searchPath = __ENV.LOAD_ENDPOINT_PATH || "/catalogue/books/search";
const targetUrl = `${apiUrl}${searchPath}?title=${encodeURIComponent(searchTerm)}`;

export const options = {
  vus: Number(__ENV.K6_VUS || 50),
  duration: __ENV.K6_DURATION || "30s",
  thresholds: {
    http_req_duration: ["avg<2000"],
    http_req_failed: ["rate<0.01"],
  },
};

export default function () {
  const response = http.get(targetUrl, {
    tags: {
      scenario: "buscar-productos",
    },
  });

  check(response, {
    "respuesta HTTP 200": (res) => res.status === 200,
    "tiempo inferior a 2 segundos": (res) => res.timings.duration < 2000,
    "cuerpo JSON no vacio": (res) => {
      try {
        return Array.isArray(res.json());
      } catch {
        return false;
      }
    },
  });

  if (sleepSeconds > 0) {
    sleep(sleepSeconds);
  }
}

export function handleSummary(data) {
  const durationMetric = data.metrics.http_req_duration || {};
  const failedMetric = data.metrics.http_req_failed || {};
  const avg = durationMetric.avg ?? durationMetric.values?.avg ?? 0;
  const p95 =
    durationMetric["p(95)"] ?? durationMetric.values?.["p(95)"] ?? 0;
  const errorRate = failedMetric.rate ?? failedMetric.values?.rate ?? 0;
  const passed = avg < 2000 && errorRate < 0.01;

  const bottlenecks = [];
  if (avg >= 2000) {
    bottlenecks.push(
      "El tiempo promedio excede 2 segundos; revisar latencia de base de datos, gateway y consultas de catalogo."
    );
  }
  if (errorRate >= 0.01) {
    bottlenecks.push(
      "La tasa de error supera 1%; revisar timeouts, saturacion de CPU y limites de conexiones."
    );
  }
  if (bottlenecks.length === 0) {
    bottlenecks.push("No se observaron cuellos de botella criticos en este escenario.");
  }

  const summary = {
    scenario: "Busqueda/listado de libros del catalogo",
    endpoint: targetUrl,
    virtualUsers: Number(__ENV.K6_VUS || 50),
    duration: __ENV.K6_DURATION || "30s",
    averageResponseTimeMs: Number(avg.toFixed(2)),
    p95ResponseTimeMs: Number(p95.toFixed(2)),
    errorRate: Number(errorRate.toFixed(4)),
    result: passed ? "cumple" : "no cumple",
    possibleBottlenecks: bottlenecks,
  };

  const markdown = `# Resumen de carga

| Campo | Valor |
| --- | --- |
| Escenario | ${summary.scenario} |
| Endpoint | ${summary.endpoint} |
| Usuarios virtuales | ${summary.virtualUsers} |
| Duracion | ${summary.duration} |
| Tiempo promedio | ${summary.averageResponseTimeMs} ms |
| Percentil 95 | ${summary.p95ResponseTimeMs} ms |
| Tasa de error | ${summary.errorRate} |
| Resultado | ${summary.result} |

## Posibles cuellos de botella

${summary.possibleBottlenecks.map((item) => `- ${item}`).join("\n")}
`;

  return {
    "evidencias/load/buscar-productos-summary.json": JSON.stringify(summary, null, 2),
    "evidencias/load/buscar-productos-summary.md": markdown,
    stdout: markdown,
  };
}
