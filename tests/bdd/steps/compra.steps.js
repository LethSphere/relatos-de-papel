const { Given, When, Then } = require("@cucumber/cucumber");
const { expect } = require("@playwright/test");

Given("el sistema tiene libros disponibles", async function () {
  const searchTitle = process.env.TEST_PRODUCT_TITLE || "Relatos de Papel Vol. 1";
  const response = await this.apiContext.get(
    `catalogue/books/search?title=${encodeURIComponent(searchTitle)}`
  );

  expect(response.status()).toBe(200);
  const books = await response.json();
  const candidate = books.find((book) => book.visible !== false && book.stock > 0);

  expect(candidate, `No hay stock disponible para ${searchTitle}`).toBeTruthy();
  this.selectedBook = candidate;
});

Given("el usuario ha iniciado sesion con una cuenta cliente de pruebas", async function () {
  await this.page.goto("/login", { waitUntil: "networkidle" });
  await this.page.getByTestId("login-email-input").fill(
    process.env.TEST_USER || "lucia@relatosdepapel.com"
  );
  await this.page.getByTestId("login-password-input").fill(
    process.env.TEST_PASSWORD || "123456"
  );

  await Promise.all([
    this.page.waitForURL(/\/perfil$/),
    this.page.getByTestId("login-submit-button").click(),
  ]);
});

Given("el usuario se encuentra en la pagina principal del catalogo", async function () {
  await this.page.goto("/libros", { waitUntil: "networkidle" });
  await expect(this.page.getByTestId("search-product-input")).toBeVisible();
});

When("el usuario busca el libro de prueba", async function () {
  await this.page.getByTestId("search-product-input").fill(this.selectedBook.title);
  await expect(
    this.page.getByTestId("product-card").filter({ hasText: this.selectedBook.title }).first()
  ).toBeVisible();
});

When("selecciona un libro de los resultados", async function () {
  const productCard = this.page
    .getByTestId("product-card")
    .filter({ hasText: this.selectedBook.title })
    .first();

  await productCard.getByTestId("view-product-detail").click();
  await expect(this.page).toHaveURL(new RegExp(`/libros/${this.selectedBook.id}$`));
});

When("anade el libro al carrito", async function () {
  await this.page.getByTestId("add-to-cart-button").click();
  await expect(this.page).toHaveURL(/\/checkout$/);
});

When("accede al carrito de compras", async function () {
  await expect(this.page.getByTestId("cart-panel")).toBeVisible();
  await expect(this.page.getByTestId("checkout-button")).toBeVisible();
});

When("confirma la compra", async function () {
  await this.page.getByTestId("checkout-button").click();
  await expect(this.page.locator(".swal2-popup")).toBeVisible();
  await expect(this.page.locator(".swal2-title")).toContainText("Pedido realizado");
  await this.page.locator(".swal2-confirm").click();
  await expect(this.page).toHaveURL(/\/perfil$/);
});

Then("el sistema muestra el mensaje de compra realizada correctamente", async function () {
  await expect(this.page.getByTestId("order-success-message")).toBeVisible();
  await expect(this.page.getByTestId("order-success-message")).toContainText("ORD-");
  await expect(
    this.page.getByTestId("order-card").filter({ hasText: this.selectedBook.title }).first()
  ).toBeVisible();
});
