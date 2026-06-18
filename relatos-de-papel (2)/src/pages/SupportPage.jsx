import { useEffect, useMemo, useRef, useState } from "react";
import { buildSupportWebSocketUrl } from "../lib/api";

function SupportPage() {
  const wsUrl = useMemo(() => buildSupportWebSocketUrl(), []);
  const socketRef = useRef(null);
  const [status, setStatus] = useState("Conectando...");
  const [canSend, setCanSend] = useState(false);
  const [input, setInput] = useState("");
  const [messages, setMessages] = useState([]);

  useEffect(() => {
    const ws = new WebSocket(wsUrl);

    ws.onopen = () => {
      setStatus("Conectado");
      setCanSend(true);
    };

    ws.onmessage = (event) => {
      try {
        const payload = JSON.parse(event.data);
        setMessages((current) => [...current, payload]);
      } catch {
        setMessages((current) => [
          ...current,
          { sender: "system", message: event.data, error: false },
        ]);
      }
    };

    ws.onerror = () => {
      setStatus("Error de conexión");
      setCanSend(false);
    };

    ws.onclose = () => {
      setStatus("Desconectado");
      setCanSend(false);
    };

    socketRef.current = ws;
    return () => {
      socketRef.current = null;
      ws.close();
    };
  }, [wsUrl]);

  const handleSubmit = (event) => {
    event.preventDefault();
    const socket = socketRef.current;
    if (!socket || socket.readyState !== WebSocket.OPEN || !input.trim()) {
      return;
    }

    const message = input.trim();
    setMessages((current) => [
      ...current,
      {
        sender: "user",
        message,
        error: false,
        timestamp: new Date().toISOString(),
      },
    ]);
    socket.send(JSON.stringify({ message }));
    setInput("");
  };

  return (
    <section className="support-page">
      <div className="page-heading">
        <p className="eyebrow">Atención al cliente</p>
        <h1>Soporte en tiempo real</h1>
        <p>
          El chat se conecta a <code>comms-service</code> a través del API
          Gateway y responde con Gemini cuando la clave está configurada.
        </p>
      </div>

      <div className="support-card">
        <div className="support-status">
          <strong>Estado:</strong> {status}
        </div>

        <div className="support-messages">
          {messages.map((message, index) => (
            <article
              key={`${message.timestamp || "msg"}-${index}`}
              className={`support-message support-message-${message.sender}`}
            >
              <strong>{message.sender === "user" ? "Tú" : "Soporte"}</strong>
              <p>{message.message}</p>
            </article>
          ))}

          {messages.length === 0 && (
            <p className="support-empty">
              Abre la conversación preguntando por libros, pedidos o soporte.
            </p>
          )}
        </div>

        <form className="support-form" onSubmit={handleSubmit}>
          <textarea
            value={input}
            onChange={(event) => setInput(event.target.value)}
            placeholder="Escribe tu consulta"
            rows={4}
          />

          <button
            className="button button-primary"
            type="submit"
            disabled={!canSend}
          >
            Enviar mensaje
          </button>
        </form>
      </div>
    </section>
  );
}

export default SupportPage;
