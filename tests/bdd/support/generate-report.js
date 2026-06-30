const fs = require("fs");
const path = require("path");
const reporter = require("multiple-cucumber-html-reporter");
const { ensureDir } = require("../../support/fs-utils");

const jsonReport = path.resolve("evidencias/bdd/cucumber-report.json");
const htmlReportDir = path.resolve("evidencias/bdd/html");

if (!fs.existsSync(jsonReport)) {
  process.exit(0);
}

ensureDir(htmlReportDir);

reporter.generate({
  jsonDir: path.dirname(jsonReport),
  reportPath: htmlReportDir,
  reportName: "Reporte BDD - Relatos de Papel",
  pageTitle: "Evidencias BDD",
  displayDuration: true,
  metadata: {
    browser: {
      name: "chromium",
      version: "playwright",
    },
    device: "Local test machine",
    platform: {
      name: process.platform,
      version: process.version,
    },
  },
  customData: {
    title: "Actividad 3 - Validacion BDD",
    data: [
      { label: "Aplicacion", value: "Relatos de Papel" },
      { label: "Frontend", value: process.env.WEB_URL || "http://localhost:5173" },
      { label: "API", value: process.env.API_URL || "http://localhost:8080/api" },
    ],
  },
});
