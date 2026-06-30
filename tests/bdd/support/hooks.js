const path = require("path");
const fs = require("fs");
const { Before, After, Status, setDefaultTimeout } = require("@cucumber/cucumber");
const { chromium, request } = require("playwright");
const { ensureDir, slugify } = require("../../support/fs-utils");

setDefaultTimeout(120_000);

const screenshotsDir = path.resolve("evidencias/capturas");
const videosDir = path.resolve("evidencias/videos");

Before(async function () {
  ensureDir(screenshotsDir);
  ensureDir(videosDir);

  this.browser = await chromium.launch({
    headless: process.env.HEADLESS !== "false",
  });

  this.context = await this.browser.newContext({
    baseURL: process.env.WEB_URL || "http://localhost:5173",
    recordVideo: {
      dir: videosDir,
      size: { width: 1440, height: 900 },
    },
    viewport: { width: 1440, height: 900 },
  });

  this.page = await this.context.newPage();
  this.apiContext = await request.newContext({
    baseURL: (process.env.API_URL || "http://localhost:8080/api").replace(/\/?$/, "/"),
    ignoreHTTPSErrors: true,
  });
});

After(async function ({ pickle, result }) {
  const scenarioName = slugify(pickle.name);
  const finalStatus = result?.status === Status.PASSED ? "passed" : "failed";
  const screenshotPath = path.join(
    screenshotsDir,
    `${scenarioName}-${finalStatus}.png`
  );
  const video = this.page ? this.page.video() : null;

  if (this.page) {
    await this.page.screenshot({ path: screenshotPath, fullPage: true });
  }

  if (this.apiContext) {
    await this.apiContext.dispose();
  }

  if (this.context) {
    await this.context.close();
  }

  if (video) {
    const originalVideoPath = await video.path();
    const videoExtension = path.extname(originalVideoPath) || ".webm";
    const finalVideoPath = path.join(
      videosDir,
      `${scenarioName}-${finalStatus}${videoExtension}`
    );

    if (originalVideoPath !== finalVideoPath) {
      fs.copyFileSync(originalVideoPath, finalVideoPath);
    }
  }

  if (this.browser) {
    await this.browser.close();
  }
});
