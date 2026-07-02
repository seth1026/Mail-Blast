<h1 align="center">
  <br>
  🚀 Mail-Blast
  <br>
</h1>

<h4 align="center">An AI-powered email outreach platform for automated, hyper-personalized campaigns.</h4>

<p align="center">
  <a href="#features">Features</a> •
  <a href="#tech-stack">Tech Stack</a> •
  <a href="#how-it-works">How It Works</a> •
  <a href="#getting-started">Getting Started</a> •
  <a href="#environment-variables">Environment Variables</a>
</p>

---

## 🌟 Overview

**Mail-Blast** is a production-grade SaaS platform built to revolutionize cold email outreach. Whether you're a job seeker pitching to recruiters or a sales team reaching out to prospects, generic emails don't work anymore. 

Mail-Blast solves this by integrating **Groq's lightning-fast LLaMA 3** AI with your **Gmail** account. Simply upload your resume or professional background, create a recipient list, and Mail-Blast will dynamically generate and send a unique, hyper-personalized email to every single person on your list. 

Complete with **open tracking**, **automatic reply detection**, and a **beautiful analytics dashboard**, it's your ultimate outreach copilot.

---

## ✨ Features

- **🧠 AI-Powered Personalization:** Connects to Groq (LLaMA 3) to dynamically write emails based on your custom prompts.
- **📄 Resume Context Injection:** Paste your resume (plain text or LaTeX) into a template, and the AI will extract your most relevant skills to perfectly match the recipient's company and role.
- **📬 Native Gmail Integration:** Authenticate securely via Google OAuth2 to send emails directly from your own Gmail account—ensuring high deliverability.
- **👁️ Open & Reply Tracking:** Embeds invisible tracking pixels to detect exactly when a recipient opens your email, and polls the Gmail API to pull their exact replies directly into your dashboard.
- **📊 Campaign Analytics:** A gorgeous, responsive dashboard to monitor Total Sent, Open Rates, Reply Rates, and individual recipient activity.
- **⚙️ Background Processing:** Built with RabbitMQ and Quartz Scheduler to handle rate-limiting and asynchronous email dispatching reliably at scale.

---

## 🛠️ Tech Stack

### Backend (Robust & Scalable)
*   **Java 21 & Spring Boot 3** (REST APIs)
*   **PostgreSQL** (Relational Database)
*   **Flyway** (Database Migrations)
*   **RabbitMQ** (Message Broker for asynchronous email dispatch)
*   **Quartz Scheduler** (Cron jobs and background processing)
*   **Spring Security & JWT** (Authentication)
*   **Gmail API** (OAuth2 email sending and reply sync)
*   **CommonMark** (Markdown to HTML rendering)

### Frontend (Modern & Fast)
*   **React 18 & TypeScript** 
*   **Vite** (Next-generation frontend tooling)
*   **React Router** (Navigation)
*   **TanStack Query (React Query)** (Server state and caching)
*   **Lucide React** (Beautiful iconography)
*   **Vanilla CSS** (Custom, modern design system)

---

## 🚀 How It Works

1. **Connect Gmail:** Link your Gmail account securely in the Settings tab via Google OAuth2.
2. **Add Recipients:** Create a list of targets including their Name, Email, Company, and Role.
3. **Build a Template:** Create an AI-powered template. Write a system prompt and paste your resume for context. 
4. **Launch Campaign:** Select your template, attach your recipient list, and set a daily sending limit.
5. **Sit Back & Track:** The backend queues the emails, generates the personalized HTML via AI, sends them out, and tracks all opens and replies on your Campaign Report dashboard.

---

## 💻 Getting Started

### Prerequisites
- Java 21
- Node.js (v18+)
- PostgreSQL (running on port 5433)
- RabbitMQ (running on port 5672)
- Redis (running on port 6379)

### 1. Clone the repository
```bash
git clone https://github.com/seth1026/Mail-Blast.git
cd Mail-Blast
```

### 2. Set up Environment Variables
Copy the `.env.example` file to `.env` in the root directory and fill in your API keys (Google OAuth, Gmail API, and Groq API).

### 3. Run with Docker (Recommended for Production)
The entire application (Frontend, Backend, PostgreSQL, Redis, RabbitMQ) is fully dockerized.
You can launch the entire stack with a single command:
```bash
docker-compose up -d --build
```
Navigate to `http://localhost:5173` in your browser.

### 4. Local Development (Without Docker for Apps)
If you prefer to run the apps locally for development (leaving only the databases in Docker):
```bash
# Start infrastructure
docker-compose up -d postgres redis rabbitmq

# Start Backend
cd backend
mvn clean spring-boot:run "-Dspring-boot.run.profiles=dev"

# Start Frontend (in a new terminal)
cd frontend
npm install
npm run dev
```

---

## 🔐 Environment Variables

To run this project, you will need to configure the following environment variables in your `.env` file:

*   `APP_SECRET_KEY` - 32+ char string for JWT signing
*   `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` - Postgres credentials
*   `RABBITMQ_HOST`, `RABBITMQ_PORT` - RabbitMQ connection details
*   `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` - For App Login
*   `GMAIL_CLIENT_ID`, `GMAIL_CLIENT_SECRET` - For sending emails
*   `GROQ_API_KEY` - For LLaMA 3 email generation

---

<p align="center">
  Built with ❤️ by an AI engineer. 
</p>
