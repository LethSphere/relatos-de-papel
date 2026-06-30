const { defineConfig } = require("@playwright/test");
const apiBaseUrl = (process.env.API_URL || "http://localhost:8080/api").replace(/\/?$/, "/");

module.exports = defineConfig({
  testDir: "./tests/api",
  timeout: 60_000,
  expect: {
    timeout: 10_000,
  },
  fullyParallel: false,
  workers: 1,
  retries: 0,
  reporter: [
    ["list"],
    [
      "html",
      {
        open: "never",
        outputFolder: "evidencias/api/playwright-report",
      },
    ],
    [
      "json",
      {
        outputFile: "evidencias/api/results/api-report.json",
      },
    ],
  ],
  outputDir: "evidencias/api/results",
  use: {
    baseURL: apiBaseUrl,
    ignoreHTTPSErrors: true,
  },
});
