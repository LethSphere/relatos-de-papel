import BookCard from "../components/BookCard";
import Cart from "../components/Cart";
import SearchBar from "../components/SearchBar";
import { useBookSearch } from "../hooks/useBookSearch";

function HomePage() {
  const { searchTerm, setSearchTerm, books, totalResults, loading, error } =
    useBookSearch();

  return (
    <section className="catalog-page">
      <div className="page-heading">
        <p className="eyebrow">Catálogo</p>
        <h1>Encuentra tu próxima lectura</h1>
        <p>
          Explora el catálogo real de Relatos de Papel. La búsqueda consulta el
          backend a través del Gateway.
        </p>
      </div>

      <div className="catalog-layout">
        <div className="catalog-main">
          <SearchBar
            value={searchTerm}
            onChange={setSearchTerm}
            totalResults={totalResults}
            loading={loading}
          />

          {error && (
            <div className="empty-state">
              <h2>No fue posible cargar el catálogo</h2>
              <p>{error}</p>
            </div>
          )}

          <div className="books-grid">
            {books.map((book) => (
              <BookCard key={book.id} book={book} />
            ))}
          </div>

          {!loading && !error && books.length === 0 && (
            <div className="empty-state">
              <h2>No se han encontrado libros</h2>
              <p>Prueba con otro término de búsqueda.</p>
            </div>
          )}
        </div>

        <Cart />
      </div>
    </section>
  );
}

export default HomePage;
