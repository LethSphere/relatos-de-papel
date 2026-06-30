const sku = process.env.TEST_PRODUCT_SKU || "TEST-ACT3-001";

function buildBookPayload(overrides = {}) {
  return {
    title: `Libro QA ${sku}`,
    author: "Equipo QA Automation",
    publicationDate: "2025-01-15",
    category: "Automatizacion",
    isbn: sku,
    rating: 4.5,
    visible: true,
    stock: 9,
    price: 19.99,
    description:
      "Libro de pruebas automatizadas para validar CRUD, carga y seguridad.",
    imageUrl:
      "https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=900&q=80",
    ...overrides,
  };
}

module.exports = {
  sku,
  buildBookPayload,
};
