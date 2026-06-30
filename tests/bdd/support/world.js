const { setWorldConstructor } = require("@cucumber/cucumber");

class RelatosWorld {
  constructor() {
    this.browser = null;
    this.context = null;
    this.page = null;
    this.apiContext = null;
    this.selectedBook = null;
  }
}

setWorldConstructor(RelatosWorld);
