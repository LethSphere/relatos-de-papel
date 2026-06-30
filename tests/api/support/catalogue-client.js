async function readJson(response) {
  return response.headers()["content-type"]?.includes("application/json")
    ? response.json()
    : null;
}

async function authenticate(apiContext, email, password) {
  const response = await apiContext.post("auth/token", {
    data: { email, password },
  });

  return {
    response,
    body: await readJson(response),
  };
}

async function searchBooks(apiContext, filters = {}) {
  const params = new URLSearchParams();

  Object.entries(filters).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== "") {
      params.set(key, String(value));
    }
  });

  const suffix = params.toString() ? `?${params.toString()}` : "";
  const response = await apiContext.get(`catalogue/books/search${suffix}`);

  return {
    response,
    body: await readJson(response),
  };
}

async function listBooksByIsbn(apiContext, isbn) {
  const [visibleBooks, hiddenBooks] = await Promise.all([
    searchBooks(apiContext, { isbn, visible: true }),
    searchBooks(apiContext, { isbn, visible: false }),
  ]);

  const merged = [...(visibleBooks.body || []), ...(hiddenBooks.body || [])];
  const deduped = Array.from(new Map(merged.map((book) => [book.id, book])).values());

  return {
    visibleResponse: visibleBooks.response,
    hiddenResponse: hiddenBooks.response,
    books: deduped,
  };
}

async function createBook(apiContext, token, payload) {
  const response = await apiContext.post("catalogue/books", {
    data: payload,
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  return {
    response,
    body: await readJson(response),
  };
}

async function getBook(apiContext, id) {
  const response = await apiContext.get(`catalogue/books/${id}`);

  return {
    response,
    body: await readJson(response),
  };
}

async function patchBook(apiContext, token, id, payload) {
  const response = await apiContext.patch(`catalogue/books/${id}`, {
    data: payload,
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  return {
    response,
    body: await readJson(response),
  };
}

async function deleteBook(apiContext, token, id) {
  const response = await apiContext.delete(`catalogue/books/${id}`, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  return {
    response,
    body: await readJson(response),
  };
}

module.exports = {
  authenticate,
  createBook,
  deleteBook,
  getBook,
  listBooksByIsbn,
  patchBook,
  searchBooks,
};
