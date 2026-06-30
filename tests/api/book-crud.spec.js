const path = require("path");
const { test, expect } = require("@playwright/test");
const { buildBookPayload, sku } = require("../data/book-test-data");
const {
  authenticate,
  createBook,
  deleteBook,
  getBook,
  listBooksByIsbn,
  patchBook,
  searchBooks,
} = require("./support/catalogue-client");
const { writeJson, writeText } = require("../support/fs-utils");

const adminEmail = process.env.ADMIN_EMAIL || "admin@relatosdepapel.com";
const adminPassword = process.env.ADMIN_PASSWORD || "123456";

function assertBookShape(book) {
  expect(book).toEqual(
    expect.objectContaining({
      id: expect.any(Number),
      title: expect.any(String),
      author: expect.any(String),
      publicationDate: expect.any(String),
      category: expect.any(String),
      isbn: expect.any(String),
      rating: expect.any(Number),
      visible: expect.any(Boolean),
      stock: expect.any(Number),
      price: expect.any(Number),
      description: expect.any(String),
      imageUrl: expect.any(String),
      createdAt: expect.any(String),
      updatedAt: expect.any(String),
    })
  );
}

function buildMarkdownSummary(summary) {
  return `# Evidencia API CRUD

- Entidad: books
- API base: ${summary.apiBaseUrl}
- Usuario autenticado: ${summary.adminEmail}
- SKU/ISBN de prueba: ${summary.sku}
- Estado inicial: ${summary.initialState}
- Estado final: ${summary.finalState}

## Resultado

- Creacion: HTTP ${summary.createStatus}
- Consulta inicial: HTTP ${summary.fetchStatus}
- Actualizacion: HTTP ${summary.patchStatus}
- Validacion publica tras ocultar: ${summary.publicSearchCount} coincidencia(s)
- Eliminacion: HTTP ${summary.deleteStatus}
- Consulta tras eliminar: HTTP ${summary.finalGetStatus}

## Cambios validados

- Titulo final: ${summary.updatedTitle}
- Stock final: ${summary.updatedStock}
- Visibilidad final antes de eliminar: ${summary.updatedVisibility}
`;
}

test("CRUD completo y repetible sobre libros del catalogo", async ({ request, baseURL }) => {
  const evidenceFile = path.resolve("evidencias/api/results/book-crud-summary.json");
  const markdownFile = path.resolve("evidencias/api/results/book-crud-summary.md");
  const summary = {
    apiBaseUrl: baseURL,
    adminEmail,
    sku,
    initialState: "sin validar",
    finalState: "sin validar",
  };

  const auth = await authenticate(request, adminEmail, adminPassword);
  expect(auth.response.status()).toBe(200);
  expect(auth.body).toEqual(
    expect.objectContaining({
      opaqueToken: expect.any(String),
      expiresAt: expect.any(String),
    })
  );

  const token = auth.body.opaqueToken;
  let createdBookId = null;

  try {
    const initialMatches = await listBooksByIsbn(request, sku);
    expect(initialMatches.visibleResponse.status()).toBe(200);
    expect(initialMatches.hiddenResponse.status()).toBe(200);

    for (const staleBook of initialMatches.books) {
      const cleanupResponse = await deleteBook(request, token, staleBook.id);
      expect(cleanupResponse.response.status()).toBe(204);
    }

    const afterInitialCleanup = await listBooksByIsbn(request, sku);
    expect(afterInitialCleanup.books).toHaveLength(0);
    summary.initialState = "limpio";

    const createPayload = buildBookPayload();
    const created = await createBook(request, token, createPayload);

    summary.createStatus = created.response.status();
    expect(created.response.status()).toBe(201);
    assertBookShape(created.body);
    expect(created.body).toEqual(expect.objectContaining(createPayload));

    createdBookId = created.body.id;

    const fetched = await getBook(request, createdBookId);
    summary.fetchStatus = fetched.response.status();
    expect(fetched.response.status()).toBe(200);
    assertBookShape(fetched.body);
    expect(fetched.body.isbn).toBe(sku);
    expect(fetched.body.title).toBe(createPayload.title);
    expect(fetched.body.visible).toBe(true);

    const patchPayload = {
      title: `${createPayload.title} Actualizado`,
      stock: 5,
      price: 21.49,
      visible: false,
      description: `${createPayload.description} Version actualizada.`,
    };

    const patched = await patchBook(request, token, createdBookId, patchPayload);
    summary.patchStatus = patched.response.status();
    expect(patched.response.status()).toBe(200);
    assertBookShape(patched.body);
    expect(patched.body).toEqual(expect.objectContaining(patchPayload));

    const persisted = await getBook(request, createdBookId);
    expect(persisted.response.status()).toBe(200);
    assertBookShape(persisted.body);
    expect(persisted.body.title).toBe(patchPayload.title);
    expect(persisted.body.stock).toBe(patchPayload.stock);
    expect(persisted.body.visible).toBe(false);

    const publicSearch = await searchBooks(request, { isbn: sku });
    expect(publicSearch.response.status()).toBe(200);
    expect(publicSearch.body).toHaveLength(0);
    summary.publicSearchCount = publicSearch.body.length;

    const hiddenSearch = await searchBooks(request, { isbn: sku, visible: false });
    expect(hiddenSearch.response.status()).toBe(200);
    expect(hiddenSearch.body).toHaveLength(1);
    expect(hiddenSearch.body[0].id).toBe(createdBookId);

    const deleted = await deleteBook(request, token, createdBookId);
    summary.deleteStatus = deleted.response.status();
    expect(deleted.response.status()).toBe(204);
    createdBookId = null;

    const deletedFetch = await getBook(request, hiddenSearch.body[0].id);
    summary.finalGetStatus = deletedFetch.response.status();
    expect(deletedFetch.response.status()).toBe(404);
    expect(deletedFetch.body).toEqual(
      expect.objectContaining({
        status: 404,
        message: expect.stringContaining("libro"),
      })
    );

    const finalMatches = await listBooksByIsbn(request, sku);
    expect(finalMatches.books).toHaveLength(0);
    summary.finalState = "restaurado";
    summary.updatedTitle = patchPayload.title;
    summary.updatedStock = patchPayload.stock;
    summary.updatedVisibility = String(patchPayload.visible);
  } finally {
    if (createdBookId) {
      await deleteBook(request, token, createdBookId);
    }

    const finalCleanup = await listBooksByIsbn(request, sku);
    summary.finalCleanupCount = finalCleanup.books.length;
    summary.finalState = finalCleanup.books.length === 0 ? "restaurado" : "pendiente";

    writeJson(evidenceFile, summary);
    writeText(markdownFile, buildMarkdownSummary(summary));
  }
});
