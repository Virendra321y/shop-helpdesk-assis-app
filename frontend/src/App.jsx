import { useState } from "react";
import { classifyComplaint, sendChatMessage } from "./api.js";

const starterPrompts = [
  "Where is my order?",
  "I need help with a return",
  "My delivery is late",
];

function Logo() {
  return (
    <div className="brand">
      <div className="brand-mark" aria-hidden="true">
        <svg viewBox="0 0 32 32" fill="none">
          <path
            d="M7 10.5h18v13H7zM11 10.5V8a5 5 0 0 1 10 0v2.5"
            stroke="currentColor"
            strokeWidth="2"
            strokeLinecap="round"
            strokeLinejoin="round"
          />
          <path
            d="m12.5 17 2.2 2.2 4.8-4.8"
            stroke="currentColor"
            strokeWidth="2"
            strokeLinecap="round"
            strokeLinejoin="round"
          />
        </svg>
      </div>
      <div>
        <span className="brand-name">shopassist</span>
        <span className="brand-caption">CUSTOMER CARE</span>
      </div>
    </div>
  );
}

function App() {
  const [activePage, setActivePage] = useState("chat");
  const [conversationId, setConversationId] = useState(null);
  const [messages, setMessages] = useState([]);
  const [message, setMessage] = useState("");
  const [chatBusy, setChatBusy] = useState(false);
  const [chatError, setChatError] = useState("");
  const [complaint, setComplaint] = useState("");
  const [classification, setClassification] = useState(null);
  const [classifyBusy, setClassifyBusy] = useState(false);
  const [classifyError, setClassifyError] = useState("");

  async function handleSendMessage(event) {
    event.preventDefault();
    const text = message.trim();
    if (!text || chatBusy) return;

    setMessages((current) => [...current, { role: "customer", text }]);
    setMessage("");
    setChatError("");
    setChatBusy(true);

    try {
      const response = await sendChatMessage(text, conversationId);
      setConversationId(response.conversationId);
      setMessages((current) => [
        ...current,
        { role: "assistant", text: response.answer },
      ]);
    } catch (error) {
      setChatError(error.message);
    } finally {
      setChatBusy(false);
    }
  }

  async function handleClassifyComplaint(event) {
    event.preventDefault();
    const text = complaint.trim();
    if (!text || classifyBusy) return;

    setClassifyBusy(true);
    setClassifyError("");
    setClassification(null);
    try {
      const result = await classifyComplaint(text);
      setClassification(result);
    } catch (error) {
      setClassifyError(error.message);
    } finally {
      setClassifyBusy(false);
    }
  }

  function startNewChat() {
    setConversationId(null);
    setMessages([]);
    setMessage("");
    setChatError("");
    setActivePage("chat");
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <Logo />

        <div className="sidebar-section-label">WORKSPACE</div>
        <nav className="navigation" aria-label="Main navigation">
          <button
            className={`nav-item ${activePage === "chat" ? "active" : ""}`}
            onClick={() => setActivePage("chat")}
          >
            <span className="nav-icon" aria-hidden="true">⌂</span>
            <span>Customer chat</span>
            {activePage === "chat" && <span className="active-dot" />}
          </button>
          <button
            className={`nav-item ${activePage === "classify" ? "active" : ""}`}
            onClick={() => setActivePage("classify")}
          >
            <span className="nav-icon" aria-hidden="true">◎</span>
            <span>Complaint insights</span>
            {activePage === "classify" && <span className="active-dot" />}
          </button>
        </nav>

        <div className="sidebar-divider" />
        <button className="new-chat-button" onClick={startNewChat}>
          <span aria-hidden="true">＋</span> New conversation
        </button>

        <div className="sidebar-bottom">
          <div className="support-card">
            <div className="support-card-icon" aria-hidden="true">✦</div>
            <strong>Here for you</strong>
            <p>Our support assistant is ready whenever you need a hand.</p>
            <span className="online-indicator"><i /> Available now</span>
          </div>
          <div className="profile">
            <div className="profile-avatar">S</div>
            <div className="profile-info">
              <strong>ShopAssist</strong>
              <span>Help center</span>
            </div>
            <span className="profile-menu" aria-hidden="true">•••</span>
          </div>
        </div>
      </aside>

      <main className="main-panel">
        <header className="topbar">
          <div className="breadcrumb">
            <span>Support</span>
            <span className="breadcrumb-slash">/</span>
            <strong>{activePage === "chat" ? "Customer chat" : "Complaint insights"}</strong>
          </div>
          <div className="topbar-right">
            <span className="secure-label"><span aria-hidden="true">✓</span> Secure support</span>
            <div className="topbar-avatar">S</div>
          </div>
        </header>

        {activePage === "chat" ? (
          <section className="chat-page">
            <div className="chat-content">
              <div className="assistant-status">
                <span className="status-icon" aria-hidden="true">✦</span>
                <span>SHOPASSIST <i /> ONLINE</span>
              </div>

              {messages.length === 0 ? (
                <div className="welcome">
                  <div className="welcome-sparkle" aria-hidden="true">✳</div>
                  <p className="eyebrow">YOUR PERSONAL SUPPORT ASSISTANT</p>
                  <h1>How can we help<br />you today?</h1>
                  <p className="welcome-copy">
                    From tracking an order to sorting out a return, we’re here
                    to make things easy.
                  </p>
                  <div className="prompt-list">
                    {starterPrompts.map((prompt, index) => (
                      <button
                        key={prompt}
                        className="prompt-card"
                        onClick={() => setMessage(prompt)}
                      >
                        <span className={`prompt-icon prompt-icon-${index}`} aria-hidden="true">
                          {["↗", "↩", "◷"][index]}
                        </span>
                        <span>{prompt}</span>
                        <span className="prompt-arrow" aria-hidden="true">→</span>
                      </button>
                    ))}
                  </div>
                </div>
              ) : (
                <div className="message-list" aria-live="polite">
                  {messages.map((item, index) => (
                    <div className={`message-row ${item.role}`} key={`${index}-${item.role}`}>
                      {item.role === "assistant" && (
                        <div className="message-avatar" aria-hidden="true">✦</div>
                      )}
                      <div className="message-bubble">{item.text}</div>
                    </div>
                  ))}
                  {chatBusy && (
                    <div className="message-row assistant">
                      <div className="message-avatar" aria-hidden="true">✦</div>
                      <div className="message-bubble typing" aria-label="Assistant is responding">
                        <i /><i /><i />
                      </div>
                    </div>
                  )}
                  <div className="message-end" />
                </div>
              )}
            </div>

            <div className="composer-wrap">
              {chatError && <p className="error-message" role="alert">{chatError}</p>}
              <form className="composer" onSubmit={handleSendMessage}>
                <input
                  aria-label="Your message"
                  placeholder="Type your message..."
                  value={message}
                  onChange={(event) => setMessage(event.target.value)}
                  disabled={chatBusy}
                />
                <span className="composer-hint">Press Enter to send</span>
                <button
                  type="submit"
                  className="send-button"
                  disabled={!message.trim() || chatBusy}
                  aria-label="Send message"
                >
                  <svg viewBox="0 0 20 20" fill="none" aria-hidden="true">
                    <path d="M3 10h13M10 4l6 6-6 6" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" />
                  </svg>
                </button>
              </form>
              <p className="privacy-note"><span aria-hidden="true">♢</span> ShopAssist can make mistakes. Please don’t share sensitive information.</p>
            </div>
          </section>
        ) : (
          <section className="insights-page">
            <div className="insights-heading">
              <div className="insights-mark" aria-hidden="true">◎</div>
              <p className="eyebrow">SMART SUPPORT TOOLS</p>
              <h1>Complaint insights</h1>
              <p>Understand an issue at a glance. Add a complaint and we’ll identify its category, urgency, and a short summary.</p>
            </div>
            <form className="classify-form" onSubmit={handleClassifyComplaint}>
              <label htmlFor="complaint">Customer complaint</label>
              <textarea
                id="complaint"
                placeholder="For example: My order was supposed to arrive three days ago, but the tracking hasn’t updated..."
                value={complaint}
                onChange={(event) => setComplaint(event.target.value)}
                rows={5}
                required
              />
              <div className="classify-form-footer">
                <span>{complaint.length} characters</span>
                <button type="submit" className="primary-button" disabled={!complaint.trim() || classifyBusy}>
                  {classifyBusy ? "Analyzing..." : "Analyze complaint"}
                  {!classifyBusy && <span aria-hidden="true">→</span>}
                </button>
              </div>
            </form>
            {classifyError && <p className="error-message classify-error" role="alert">{classifyError}</p>}
            {classification && (
              <article className="result-card" aria-live="polite">
                <div className="result-heading">
                  <div>
                    <p className="eyebrow">ANALYSIS COMPLETE</p>
                    <h2>Complaint summary</h2>
                  </div>
                  <span className="result-check" aria-hidden="true">✓</span>
                </div>
                <p className="result-summary">{classification.summary}</p>
                <div className="result-tags">
                  <div className="result-tag">
                    <span>Category</span>
                    <strong>{classification.category}</strong>
                  </div>
                  <div className="result-tag">
                    <span>Priority</span>
                    <strong className={`priority-${String(classification.priority).toLowerCase()}`}>
                      <i /> {classification.priority}
                    </strong>
                  </div>
                </div>
              </article>
            )}
          </section>
        )}
      </main>
    </div>
  );
}

export default App;
