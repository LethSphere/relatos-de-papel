const fs = require("fs");
const path = require("path");
const { ensureDir, writeText } = require("../support/fs-utils");

const [, , inputPath, outputPath, scope = "Escaneo ZAP"] = process.argv;

if (!inputPath || !outputPath) {
  process.exit(1);
}

function normalizeAlerts(raw) {
  const sites = Array.isArray(raw.site)
    ? raw.site
    : Array.isArray(raw.sites)
      ? raw.sites
      : [];

  return sites.flatMap((site) => site.alerts || []);
}

function mapRisk(riskCode, riskDesc) {
  const normalizedRisk = String(riskCode ?? "").trim();
  if (normalizedRisk === "3" || /high/i.test(riskDesc || "")) {
    return "Alta";
  }
  if (normalizedRisk === "2" || /medium/i.test(riskDesc || "")) {
    return "Media";
  }
  if (normalizedRisk === "1" || /low/i.test(riskDesc || "")) {
    return "Baja";
  }
  return "Informativa";
}

function extractOwaspReference(alert) {
  const tags = alert.tags && typeof alert.tags === "object" ? Object.keys(alert.tags) : [];
  const owaspTags = tags.filter((tag) => /owasp/i.test(tag));

  if (owaspTags.length > 0) {
    return owaspTags.join(", ");
  }
  if (alert.cweid && Number(alert.cweid) > 0) {
    return `CWE-${alert.cweid}`;
  }
  return "No identificado";
}

function summarizeAlert(alert) {
  const firstInstance = Array.isArray(alert.instances) && alert.instances.length > 0
    ? alert.instances[0]
    : {};

  const evidenceParts = [
    firstInstance.method,
    firstInstance.uri,
    firstInstance.param ? `param=${firstInstance.param}` : null,
    firstInstance.evidence ? `evidence=${firstInstance.evidence}` : null,
  ].filter(Boolean);

  return {
    title: alert.alert || alert.name || "Hallazgo sin titulo",
    description: alert.desc || alert.description || "Sin descripcion entregada por ZAP.",
    evidence: evidenceParts.join(" | ") || "Sin evidencia puntual en el reporte JSON.",
    risk: alert.riskdesc || "Sin clasificacion textual",
    recommendation: alert.solution || "Revisar la configuracion y aplicar mitigacion especifica.",
    owasp: extractOwaspReference(alert),
  };
}

ensureDir(path.dirname(outputPath));

if (!fs.existsSync(inputPath)) {
  writeText(
    outputPath,
    `# Resumen de seguridad\n\nNo se encontro el archivo de entrada ${inputPath}.`
  );
  process.exit(0);
}

const report = JSON.parse(fs.readFileSync(inputPath, "utf8"));
const alerts = normalizeAlerts(report).map(summarizeAlert);
const groups = {
  Alta: [],
  Media: [],
  Baja: [],
  Informativa: [],
};

for (const alert of normalizeAlerts(report)) {
  const normalized = summarizeAlert(alert);
  groups[mapRisk(alert.riskcode, alert.riskdesc)].push(normalized);
}

const totalFindings = alerts.length;
const sections = Object.entries(groups)
  .map(([level, items]) => {
    if (items.length === 0) {
      return `## ${level}\n\nSin hallazgos.\n`;
    }

    const findings = items
      .map(
        (item, index) => `### ${level} ${index + 1}: ${item.title}

- Descripcion: ${item.description}
- Evidencia: ${item.evidence}
- Riesgo asociado: ${item.risk}
- Recomendacion de mitigacion: ${item.recommendation}
- Relacion OWASP Top 10: ${item.owasp}
`
      )
      .join("\n");

    return `## ${level}\n\n${findings}`;
  })
  .join("\n");

const markdown = `# Resumen de seguridad ZAP

- Alcance: ${scope}
- Fecha: ${new Date().toISOString()}
- Hallazgos totales: ${totalFindings}
- Alta: ${groups.Alta.length}
- Media: ${groups.Media.length}
- Baja: ${groups.Baja.length}
- Informativa: ${groups.Informativa.length}

${sections}
`;

writeText(outputPath, markdown);
