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

## 🚀 User Guide: How to Use Mail-Blast

Once you have the app running locally, follow these steps to launch your first AI-powered campaign:

### 1. Authenticate & Connect Gmail
- Navigate to `http://localhost:5173` and sign in using your Google Account.
- Go to the **Settings** tab.
- Click **"Connect Gmail Account"** to grant Mail-Blast permission to send emails on your behalf and monitor replies.

### 2. Build Your Target List
- Go to the **Lists** tab and click **"Create List"** (e.g., "Software Engineering Roles").
- Click into your new list and click **"Add Recipient"**.
- Fill in the recipient's details (Email, First Name, Last Name, Company, Role).
- **Crucial Step:** Paste the exact **Job Description** they are hiring for into the optional Job Description field. The AI will use this to dynamically tailor your email to their specific needs!

### 3. Create an AI Template
- Go to the **Templates** tab and click **"New Template"**.
- Provide a clear **Subject Line** (e.g., `Application for {{role}} at {{company}}`).
- Provide your **Resume Context**. Paste your full plain text or LaTeX resume here.
- Optionally, add an **Email Signature** that will be appended to the bottom of all generated emails.
- Save the template.

### 4. Launch Your Campaign
- Go to the **Campaigns** tab and click **"New Campaign"**.
- Give it a name, select your **Template**, select your **Recipient List**, and choose the **Gmail Account** you connected earlier.
- Set a **Daily Sending Limit** to avoid hitting spam filters.
- Click **"Launch Campaign"**. 

### 5. Review & Track
- The backend engine will immediately begin processing your recipients.
- It calls the **Groq API** to generate a highly personalized email cross-referencing your global Resume against the recipient's specific Job Description.
- Invisible tracking pixels and click-tracking links are injected.
- The email is dispatched via the Gmail API.
- Monitor your **Open Rates**, **Click Rates**, and **Reply Rates** directly on the Campaign dashboard!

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

## 🔐 Environment Variables Guide

To run this project, you must copy the `.env.example` file to a new file named `.env` and fill in the required keys.

### Core Application Keys
*   `APP_SECRET_KEY`: Generate a random 32+ character string. This is used for signing JWT tokens.
*   `APP_ENCRYPTION_KEY`: Generate an exact 32-character string. This is used for AES-256 encryption in the database.

### Google OAuth & Gmail API Credentials
To authenticate users and send emails on their behalf, you must create a project in the Google Cloud Console:
1. Go to the [Google Cloud Console](https://console.cloud.google.com/).
2. Create a new Project.
3. Navigate to **APIs & Services > Library** and enable the **Gmail API**.
4. Navigate to **OAuth consent screen**, configure it for "External" users, and add the `/auth/gmail.send` and `/auth/gmail.readonly` scopes.
5. Navigate to **Credentials** and click **Create Credentials > OAuth client ID**.
6. Choose **Web application**.
7. Add authorized redirect URIs:
   - For App Login (Frontend): `http://localhost:5173`
   - For Gmail OAuth (Backend): `http://localhost:8080/api/v1/gmail/callback`
8. Copy your **Client ID** and **Client Secret**.
9. Paste them into your `.env` file under both the `GOOGLE_CLIENT_ID`/`SECRET` variables (for app login) and `GMAIL_CLIENT_ID`/`SECRET` variables (for sending emails). *Note: You can use the exact same Client ID and Secret for both if you configure both redirect URIs on the same credential.*

### Groq API Key
To power the AI email generation:
1. Go to the [Groq Console](https://console.groq.com/keys).
2. Create an account or sign in.
3. Generate a new API Key.
4. Paste it into your `.env` file under `GROQ_API_KEY`.

---

<p align="center">
  Built with ❤️ by an AI engineer. 
</p>
