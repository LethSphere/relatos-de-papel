import { Link, useNavigate } from "react-router-dom";
import Swal from "sweetalert2";
import Cart from "../components/Cart";
import { useCart } from "../hooks/useCart";
import { createOrder } from "../lib/api";
import { useState } from "react";

function CheckoutPage() {
  const { cartItems, clearCart, totalPrice } = useCart();
  const navigate = useNavigate();
  const [submitting, setSubmitting] = useState(false);

  const handlePayment = async () => {
    setSubmitting(true);

    try {
      const payload = {
        items: cartItems.map((item) => ({
          bookId: item.id,
          quantity: item.quantity,
        })),
      };

      const order = await createOrder(payload);

      await Swal.fire({
        icon: "success",
        title: "¡Pedido realizado!",
        text: `La orden ORD-${order.id} se ha creado correctamente.`,
        allowOutsideClick: false,
        confirmButtonText: "Ver perfil",
      });

      clearCart();
      navigate("/perfil");
    } catch (requestError) {
      await Swal.fire({
        icon: "error",
        title: "No fue posible crear la orden",
        text: requestError.message,
        confirmButtonText: "Continuar",
      });
    } finally {
      setSubmitting(false);
    }
  };

  if (cartItems.length === 0) {
    return (
      <section className="page">
        <h1>Checkout</h1>
        <p>No tienes libros en el carrito.</p>

        <Link to="/libros" className="button button-primary margin-top">
          Ir al catálogo
        </Link>
      </section>
    );
  }

  return (
    <section className="checkout-page">
      <div className="page-heading">
        <p className="eyebrow">Compra segura</p>
        <h1>Resumen del pedido</h1>
        <p>
          Revisa los libros seleccionados antes de finalizar la compra. En esta
          versión el checkout registra una orden real en el backend.
        </p>
      </div>

      <div className="checkout-layout">
        <Cart />

        <div className="payment-card">
          <h2>Pago</h2>

          <p>
            El importe total de tu pedido es de{" "}
            <strong>{totalPrice.toFixed(2)} €</strong>.
          </p>

          <button
            className="button button-primary"
            onClick={handlePayment}
            disabled={submitting}
          >
            {submitting ? "Procesando..." : "Proceder al pago"}
          </button>

          <Link to="/libros" className="button button-secondary">
            Seguir comprando
          </Link>
        </div>
      </div>
    </section>
  );
}

export default CheckoutPage;
