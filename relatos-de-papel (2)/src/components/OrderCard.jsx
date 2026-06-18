function OrderCard({ order }) {
  return (
    <article className="order-card">
      <div className="order-card-header">
        <div>
          <h3>ORD-{order.id}</h3>
          <p>{new Date(order.createdAt).toLocaleDateString("es-ES")}</p>
        </div>

        <span className="order-status">{order.status}</span>
      </div>

      <div className="order-books">
        {order.items.map((item) => (
          <span key={`${order.id}-${item.bookId}`}>
            {item.title} x{item.quantity}
          </span>
        ))}
      </div>

      <div className="order-total">
        <span>Total</span>
        <strong>{Number(order.totalAmount).toFixed(2)} €</strong>
      </div>
    </article>
  );
}

export default OrderCard;
