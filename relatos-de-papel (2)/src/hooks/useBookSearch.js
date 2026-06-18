import { useEffect, useState } from "react";
import { getBooks, searchBooks } from "../lib/api";

export function useBookSearch() {
  const [searchTerm, setSearchTerm] = useState("");
  const [books, setBooks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let ignore = false;

    async function loadBooks() {
      setLoading(true);
      setError("");

      try {
        const data = searchTerm.trim()
          ? await searchBooks({ title: searchTerm.trim() })
          : await getBooks();

        if (!ignore) {
          setBooks(data);
        }
      } catch (fetchError) {
        if (!ignore) {
          setError(fetchError.message);
          setBooks([]);
        }
      } finally {
        if (!ignore) {
          setLoading(false);
        }
      }
    }

    const timeoutId = window.setTimeout(loadBooks, 250);
    return () => {
      ignore = true;
      window.clearTimeout(timeoutId);
    };
  }, [searchTerm]);

  return {
    searchTerm,
    setSearchTerm,
    books,
    totalResults: books.length,
    loading,
    error,
  };
}
