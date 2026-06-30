const http = require("http");
const { URL } = require("url");
const crypto = require("crypto");

const port = Number(process.env.MOCK_API_PORT || 8080);

const users = [
  {
    id: 1,
    name: "Lucia Martin",
    email: "lucia@relatosdepapel.com",
    role: "ROLE_CUSTOMER",
    avatarUrl:
      "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=320&q=80",
    password: "123456",
  },
  {
    id: 2,
    name: "Admin Relatos",
    email: "admin@relatosdepapel.com",
    role: "ROLE_ADMIN",
    avatarUrl:
      "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=320&q=80",
    password: "123456",
  },
];

const tokenStore = new Map();
const orders = [
  {
    id: 1,
    userId: 1,
    userEmail: "lucia@relatosdepapel.com",
    status: "CREATED",
    createdAt: "2026-05-20T09:30:00Z",
    totalAmount: 40.95,
    items: [
      {
        bookId: 1,
        title: "Relatos de Papel Vol. 1",
        quantity: 1,
        unitPrice: 13.35,
        lineTotal: 13.35,
      },
      {
        bookId: 2,
        title: "Relatos de Papel Vol. 2",
        quantity: 2,
        unitPrice: 13.8,
        lineTotal: 27.6,
      },
    ],
  },
];

let nextOrderId = orders.length + 1;
let nextBookId = 16;

const baseBooks = [
  [1, "Relatos de Papel Vol. 1", "Lucia Martin", "9780300000001", "Fantasia", "2010-01-01", 13.35, 3.6, 6, true],
  [2, "Relatos de Papel Vol. 2", "Julian Rojas", "9780300000002", "Misterio", "2011-02-02", 13.8, 3.7, 7, true],
  [3, "Relatos de Papel Vol. 3", "Maria Serrano", "9780300000003", "Historia", "2012-03-03", 14.25, 3.8, 8, true],
  [4, "Relatos de Papel Vol. 4", "Camilo Vega", "9780300000004", "Aventura", "2013-04-04", 14.7, 3.9, 9, true],
  [5, "Relatos de Papel Vol. 5", "Paula Salcedo", "9780300000005", "Romance", "2014-05-05", 15.15, 4.0, 10, true],
  [6, "Relatos de Papel Vol. 6", "Irene Casas", "9780300000006", "Tecnologia", "2015-06-06", 15.6, 4.1, 11, true],
  [7, "Relatos de Papel Vol. 7", "Andres Molina", "9780300000007", "Narrativa", "2016-07-07", 16.05, 4.2, 12, true],
  [8, "Relatos de Papel Vol. 8", "Nora Vidal", "9780300000008", "Ciencia ficcion", "2017-08-08", 16.5, 4.3, 13, true],
  [9, "Relatos de Papel Vol. 9", "Lucia Martin", "9780300000009", "Fantasia", "2018-09-09", 16.95, 4.4, 14, true],
  [10, "Relatos de Papel Vol. 10", "Julian Rojas", "9780300000010", "Misterio", "2019-10-10", 17.4, 4.5, 15, true],
  [11, "Relatos de Papel Vol. 11", "Maria Serrano", "9780300000011", "Historia", "2020-11-11", 17.85, 4.6, 16, true],
  [12, "Relatos de Papel Vol. 12", "Camilo Vega", "9780300000012", "Aventura", "2021-12-12", 18.3, 4.7, 17, true],
  [13, "Relatos de Papel Vol. 13", "Paula Salcedo", "9780300000013", "Romance", "2022-01-13", 18.75, 4.8, 18, true],
  [14, "Relatos de Papel Vol. 14", "Irene Casas", "9780300000014", "Tecnologia", "2023-02-14", 19.2, 4.9, 19, false],
  [15, "Relatos de Papel Vol. 15", "Andres Molina", "9780300000015", "Narrativa", "2024-03-15", 19.65, 5.0, 20, true],
];

const books = baseBooks.map(
  ([id, title, author, isbn, category, publicationDate, price, rating, stock, visible]) => ({
    id,
    title,
    author,
    isbn,
    category,
    publicationDate,
    price,
    rating,
    stock,
    visible,
    description: `Historia ${id} del catalogo de Relatos de Papel para pruebas automatizadas.`,
    imageUrl:
      "https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=900&q=80",
    createdAt: `2026-01-${String(id).padStart(2, "0")}T10:00:00Z`,
    updatedAt: `2026-01-${String(id).padStart(2, "0")}T10:00:00Z`,
  })
);

function sendJson(res, status, payload) {
  res.writeHead(status, {
    "Content-Type": "application/json",
    "Access-Control-Allow-Origin": "http://localhost:5173",
    "Access-Control-Allow-Methods": "GET,POST,PUT,PATCH,DELETE,OPTIONS",
    "Access-Control-Allow-Headers": "Content-Type, Authorization",
  });
  res.end(JSON.stringify(payload));
}

function sendEmpty(res, status) {
  res.writeHead(status, {
    "Access-Control-Allow-Origin": "http://localhost:5173",
    "Access-Control-Allow-Methods": "GET,POST,PUT,PATCH,DELETE,OPTIONS",
    "Access-Control-Allow-Headers": "Content-Type, Authorization",
  });
  res.end();
}

function sendHtml(res, status, html) {
  res.writeHead(status, {
    "Content-Type": "text/html; charset=utf-8",
    "Access-Control-Allow-Origin": "http://localhost:5173",
    "Access-Control-Allow-Methods": "GET,POST,PUT,PATCH,DELETE,OPTIONS",
    "Access-Control-Allow-Headers": "Content-Type, Authorization",
  });
  res.end(html);
}

function readBody(req) {
  return new Promise((resolve, reject) => {
    let data = "";
    req.on("data", (chunk) => {
      data += chunk;
    });
    req.on("end", () => {
      if (!data) {
        resolve({});
        return;
      }
      try {
        resolve(JSON.parse(data));
      } catch (error) {
        reject(error);
      }
    });
    req.on("error", reject);
  });
}

function nowIso() {
  return new Date().toISOString();
}

function getBearerToken(req) {
  const header = req.headers.authorization || "";
  if (!header.startsWith("Bearer ")) {
    return null;
  }
  return header.slice(7);
}

function getAuthenticatedUser(req) {
  const token = getBearerToken(req);
  if (!token) {
    return null;
  }
  return tokenStore.get(token) || null;
}

function requireAuth(req, res) {
  const user = getAuthenticatedUser(req);
  if (!user) {
    sendJson(res, 401, {
      timestamp: nowIso(),
      status: 401,
      error: "Unauthorized",
      message: "Unauthorized",
      path: req.url,
    });
    return null;
  }
  return user;
}

function requireAdmin(req, res) {
  const user = requireAuth(req, res);
  if (!user) {
    return null;
  }
  if (user.role !== "ROLE_ADMIN") {
    sendJson(res, 403, {
      timestamp: nowIso(),
      status: 403,
      error: "Forbidden",
      message: "Admin role required",
      path: req.url,
    });
    return null;
  }
  return user;
}

function normalize(value) {
  return String(value || "").trim().toLowerCase();
}

function findBooks(searchParams, pathId) {
  if (pathId) {
    return books.find((book) => book.id === Number(pathId)) || null;
  }

  const filters = {
    title: searchParams.get("title"),
    author: searchParams.get("author"),
    isbn: searchParams.get("isbn"),
    category: searchParams.get("category"),
    visible: searchParams.get("visible"),
  };

  return books.filter((book) => {
    if (filters.visible === null && book.visible === false && searchParams.has("title")) {
      // allow hidden only when explicitly requested
    }
    if (filters.title && !normalize(book.title).includes(normalize(filters.title))) {
      return false;
    }
    if (filters.author && !normalize(book.author).includes(normalize(filters.author))) {
      return false;
    }
    if (filters.isbn && !normalize(book.isbn).includes(normalize(filters.isbn))) {
      return false;
    }
    if (filters.category && !normalize(book.category).includes(normalize(filters.category))) {
      return false;
    }
    if (filters.visible !== null) {
      if (String(book.visible) !== String(filters.visible)) {
        return false;
      }
    } else if (book.visible === false) {
      return false;
    }
    return true;
  });
}

function validateBookPayload(payload, partial = false) {
  const required = [
    "title",
    "author",
    "publicationDate",
    "category",
    "isbn",
    "rating",
    "visible",
    "stock",
    "price",
    "description",
    "imageUrl",
  ];

  if (!partial) {
    for (const field of required) {
      if (payload[field] === undefined || payload[field] === null || payload[field] === "") {
        return `${field}: must not be blank`;
      }
    }
  }

  if (payload.rating !== undefined && Number(payload.rating) < 1) {
    return "rating: must be greater than or equal to 1.0";
  }
  if (payload.stock !== undefined && Number(payload.stock) < 0) {
    return "stock: must be greater than or equal to 0";
  }
  if (payload.price !== undefined && Number(payload.price) < 0) {
    return "price: must be greater than or equal to 0.0";
  }

  return null;
}

function buildBookResponse(payload, existing = null) {
  const timestamp = nowIso();
  return {
    id: existing?.id || nextBookId++,
    title: payload.title,
    author: payload.author,
    publicationDate: payload.publicationDate,
    category: payload.category,
    isbn: payload.isbn,
    rating: Number(payload.rating),
    visible: Boolean(payload.visible),
    stock: Number(payload.stock),
    price: Number(payload.price),
    description: payload.description,
    imageUrl: payload.imageUrl,
    createdAt: existing?.createdAt || timestamp,
    updatedAt: timestamp,
  };
}

function buildOpenApi() {
  return {
    openapi: "3.0.3",
    info: {
      title: "Relatos de Papel Mock API",
      version: "1.0.0",
    },
    servers: [{ url: `http://localhost:${port}` }],
    paths: {
      "/api/auth/token": {
        post: {
          requestBody: { required: true },
          responses: { 200: { description: "Opaque token generated" } },
        },
      },
      "/api/users/profile": {
        get: {
          responses: { 200: { description: "Current user profile" } },
        },
      },
      "/api/catalogue/books": {
        get: { responses: { 200: { description: "Book list" } } },
        post: { responses: { 201: { description: "Book created" } } },
      },
      "/api/catalogue/books/search": {
        get: { responses: { 200: { description: "Filtered books" } } },
      },
      "/api/catalogue/books/{id}": {
        get: { responses: { 200: { description: "Book by id" } } },
        patch: { responses: { 200: { description: "Book updated" } } },
        delete: { responses: { 204: { description: "Book deleted" } } },
      },
      "/api/orders": {
        post: { responses: { 201: { description: "Order created" } } },
      },
      "/api/orders/me/recent": {
        get: { responses: { 200: { description: "Recent orders" } } },
      },
    },
  };
}

const server = http.createServer(async (req, res) => {
  const parsedUrl = new URL(req.url, `http://localhost:${port}`);
  const { pathname, searchParams } = parsedUrl;

  if (req.method === "OPTIONS") {
    sendEmpty(res, 204);
    return;
  }

  if (req.method === "GET" && pathname === "/") {
    sendHtml(
      res,
      200,
      "<html><body><h1>Relatos Mock API</h1><p>Running</p></body></html>"
    );
    return;
  }

  if (req.method === "GET" && pathname === "/actuator/health") {
    sendJson(res, 200, { status: "UP" });
    return;
  }

  if (req.method === "GET" && pathname === "/api-json") {
    sendJson(res, 200, buildOpenApi());
    return;
  }

  if (req.method === "POST" && pathname === "/api/auth/token") {
    const body = await readBody(req).catch(() => null);
    const user = users.find(
      (candidate) =>
        candidate.email === body?.email && candidate.password === body?.password
    );

    if (!user) {
      sendJson(res, 401, {
        timestamp: nowIso(),
        status: 401,
        error: "Unauthorized",
        message: "Credenciales invalidas",
        path: pathname,
      });
      return;
    }

    const token = crypto.randomBytes(16).toString("hex");
    tokenStore.set(token, user);
    sendJson(res, 200, {
      opaqueToken: token,
      expiresAt: new Date(Date.now() + 30 * 60 * 1000).toISOString(),
    });
    return;
  }

  if (req.method === "POST" && pathname === "/api/auth/refresh") {
    const body = await readBody(req).catch(() => null);
    const user = tokenStore.get(body?.opaqueToken);
    if (!user) {
      sendJson(res, 401, {
        timestamp: nowIso(),
        status: 401,
        error: "Unauthorized",
        message: "Token invalido",
        path: pathname,
      });
      return;
    }
    const token = crypto.randomBytes(16).toString("hex");
    tokenStore.set(token, user);
    sendJson(res, 200, {
      opaqueToken: token,
      expiresAt: new Date(Date.now() + 30 * 60 * 1000).toISOString(),
    });
    return;
  }

  if (req.method === "POST" && pathname === "/api/auth/validate") {
    const body = await readBody(req).catch(() => null);
    const user = tokenStore.get(body?.opaqueToken);
    if (!user) {
      sendJson(res, 401, {
        timestamp: nowIso(),
        status: 401,
        error: "Unauthorized",
        message: "Token invalido",
        path: pathname,
      });
      return;
    }
    sendJson(res, 200, {
      valid: true,
      userId: user.id,
      email: user.email,
      role: user.role,
    });
    return;
  }

  if (req.method === "GET" && pathname === "/api/users/profile") {
    const user = requireAuth(req, res);
    if (!user) {
      return;
    }
    sendJson(res, 200, {
      id: user.id,
      name: user.name,
      email: user.email,
      role: user.role,
      avatarUrl: user.avatarUrl,
    });
    return;
  }

  if (req.method === "GET" && pathname === "/api/catalogue/books") {
    sendJson(res, 200, books.filter((book) => book.visible));
    return;
  }

  if (req.method === "GET" && pathname === "/api/catalogue/books/search") {
    sendJson(res, 200, findBooks(searchParams));
    return;
  }

  const bookDetailMatch = pathname.match(/^\/api\/catalogue\/books\/(\d+)$/);
  if (req.method === "GET" && bookDetailMatch) {
    const book = findBooks(searchParams, bookDetailMatch[1]);
    if (!book) {
      sendJson(res, 404, {
        timestamp: nowIso(),
        status: 404,
        error: "Not Found",
        message: `No se encontro el libro con id ${bookDetailMatch[1]}`,
        path: pathname,
      });
      return;
    }
    sendJson(res, 200, book);
    return;
  }

  const availabilityMatch = pathname.match(/^\/api\/catalogue\/books\/(\d+)\/availability$/);
  if (req.method === "GET" && availabilityMatch) {
    const requestedQuantity = Number(searchParams.get("quantity") || "1");
    const book = findBooks(searchParams, availabilityMatch[1]);
    if (!book) {
      sendJson(res, 200, {
        id: Number(availabilityMatch[1]),
        exists: false,
        visible: false,
        enoughStock: false,
        priceValid: false,
        availableStock: 0,
        message: "El libro no existe",
      });
      return;
    }
    sendJson(res, 200, {
      id: book.id,
      title: book.title,
      exists: true,
      visible: book.visible,
      enoughStock: book.stock >= requestedQuantity,
      priceValid: book.price >= 0,
      availableStock: book.stock,
      price: book.price,
      message: book.stock >= requestedQuantity ? "Disponible" : "El libro no tiene stock suficiente",
    });
    return;
  }

  if (req.method === "POST" && pathname === "/api/catalogue/books") {
    const user = requireAdmin(req, res);
    if (!user) {
      return;
    }
    const body = await readBody(req).catch(() => null);
    const validationError = validateBookPayload(body);
    if (validationError) {
      sendJson(res, 400, {
        timestamp: nowIso(),
        status: 400,
        error: "Bad Request",
        message: validationError,
        path: pathname,
      });
      return;
    }
    if (books.some((book) => normalize(book.isbn) === normalize(body.isbn))) {
      sendJson(res, 400, {
        timestamp: nowIso(),
        status: 400,
        error: "Bad Request",
        message: `Ya existe un libro con el ISBN ${body.isbn}`,
        path: pathname,
      });
      return;
    }
    const book = buildBookResponse(body);
    books.push(book);
    sendJson(res, 201, book);
    return;
  }

  if (req.method === "PATCH" && bookDetailMatch) {
    const user = requireAdmin(req, res);
    if (!user) {
      return;
    }
    const existing = books.find((book) => book.id === Number(bookDetailMatch[1]));
    if (!existing) {
      sendJson(res, 404, {
        timestamp: nowIso(),
        status: 404,
        error: "Not Found",
        message: `No se encontro el libro con id ${bookDetailMatch[1]}`,
        path: pathname,
      });
      return;
    }
    const body = await readBody(req).catch(() => null);
    const nextState = { ...existing, ...body };
    const validationError = validateBookPayload(nextState, true);
    if (validationError) {
      sendJson(res, 400, {
        timestamp: nowIso(),
        status: 400,
        error: "Bad Request",
        message: validationError,
        path: pathname,
      });
      return;
    }
    if (
      body.isbn &&
      books.some(
        (book) =>
          book.id !== existing.id && normalize(book.isbn) === normalize(body.isbn)
      )
    ) {
      sendJson(res, 400, {
        timestamp: nowIso(),
        status: 400,
        error: "Bad Request",
        message: `Ya existe un libro con el ISBN ${body.isbn}`,
        path: pathname,
      });
      return;
    }
    Object.assign(existing, {
      ...body,
      rating: body.rating !== undefined ? Number(body.rating) : existing.rating,
      stock: body.stock !== undefined ? Number(body.stock) : existing.stock,
      price: body.price !== undefined ? Number(body.price) : existing.price,
      visible: body.visible !== undefined ? Boolean(body.visible) : existing.visible,
      updatedAt: nowIso(),
    });
    sendJson(res, 200, existing);
    return;
  }

  if (req.method === "DELETE" && bookDetailMatch) {
    const user = requireAdmin(req, res);
    if (!user) {
      return;
    }
    const index = books.findIndex((book) => book.id === Number(bookDetailMatch[1]));
    if (index === -1) {
      sendJson(res, 404, {
        timestamp: nowIso(),
        status: 404,
        error: "Not Found",
        message: `No se encontro el libro con id ${bookDetailMatch[1]}`,
        path: pathname,
      });
      return;
    }
    books.splice(index, 1);
    sendEmpty(res, 204);
    return;
  }

  if (req.method === "POST" && pathname === "/api/orders") {
    const user = requireAuth(req, res);
    if (!user) {
      return;
    }
    const body = await readBody(req).catch(() => null);
    const items = Array.isArray(body?.items) ? body.items : [];
    if (items.length === 0) {
      sendJson(res, 400, {
        timestamp: nowIso(),
        status: 400,
        error: "Bad Request",
        message: "items: must not be empty",
        path: pathname,
      });
      return;
    }
    const orderItems = items.map((item) => {
      const book = books.find((candidate) => candidate.id === Number(item.bookId));
      return {
        bookId: Number(item.bookId),
        title: book ? book.title : `Libro ${item.bookId}`,
        quantity: Number(item.quantity),
        unitPrice: book ? book.price : 0,
        lineTotal: Number(((book ? book.price : 0) * Number(item.quantity)).toFixed(2)),
      };
    });
    const totalAmount = Number(
      orderItems.reduce((sum, item) => sum + item.lineTotal, 0).toFixed(2)
    );
    const order = {
      id: nextOrderId++,
      userId: user.id,
      userEmail: user.email,
      status: "CREATED",
      createdAt: nowIso(),
      totalAmount,
      items: orderItems,
    };
    orders.unshift(order);
    sendJson(res, 201, order);
    return;
  }

  if (req.method === "GET" && pathname === "/api/orders/me/recent") {
    const user = requireAuth(req, res);
    if (!user) {
      return;
    }
    sendJson(
      res,
      200,
      orders.filter((order) => order.userId === user.id).slice(0, 5)
    );
    return;
  }

  if (req.method === "GET" && pathname === "/api/orders/me") {
    const user = requireAuth(req, res);
    if (!user) {
      return;
    }
    sendJson(res, 200, orders.filter((order) => order.userId === user.id));
    return;
  }

  sendJson(res, 404, {
    timestamp: nowIso(),
    status: 404,
    error: "Not Found",
    message: `No route for ${pathname}`,
    path: pathname,
  });
});

server.listen(port, () => {
  console.log(`Relatos mock API listening on http://localhost:${port}`);
});
