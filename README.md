# Krikbuzz Live 🏏

Krikbuzz Live is a cricket web application I built around T20 matches. The main idea was to create something more interactive than a regular live score website.

Apart from checking the score and ball-by-ball updates, users can make predictions, see how they rank against other fans, and chat about the match. I also added an AI assistant so users can ask questions about the ongoing game.

## What can you do with it?

- **Live Score:** Follow the match with the current score, wickets and overs.
- **Ball-by-Ball Updates:** See each delivery as the match progresses, with updates sent in real time.
- **Predictions:** Predict how many runs will be scored in an over and earn points based on the result.
- **Leaderboard:** Check your prediction score and compare it with other users.
- **Fan Chat:** Share opinions and discuss what's happening in the match.
- **Ask AI:** Ask questions about the match and get answers using the available match data.
- **Login & Signup:** Create an account and access features that require authentication.

## Technologies I Used

I used **React.js, Vite, JavaScript and CSS** to build the frontend. The backend is developed using **Java 24 and Spring Boot**, where I implemented the APIs and application logic.

For the database, I used **PostgreSQL**, hosted on Neon. I used Spring Data JPA to work with database records and Spring Security with JWT for authentication.

One of the important parts of this project is real-time communication. I used **WebSockets** to send ball-by-ball updates to the frontend. For the AI assistant, I integrated Google's **Gemini API**.

The project uses Maven for backend builds. I'm using Render for backend hosting and Vercel for the frontend.

## Folder Structure

```text
krikbuzz-live/
│
├── backend/
│   ├── src/main/java/com/krikbuzz/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── entity/
│   │   ├── repository/
│   │   ├── security/
│   │   ├── service/
│   │   └── websocket/
│   ├── src/main/resources/
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── services/
│   │   ├── App.jsx
│   │   └── App.css
│   └── package.json
│
├── README.md
└── ARCHITECTURE.md
```

## Running It Locally

You'll need Java 24, Node.js, npm and PostgreSQL installed.

First, configure the database connection and required environment variables for the backend.

Open a terminal in the `backend` folder and run:

```powershell
.\mvnw.cmd spring-boot:run
```

Once the backend is running, open another terminal in the `frontend` folder and run:

```bash
npm install
npm run dev
```

Vite will provide a local URL, usually `http://localhost:5173`, where you can open the application.

## Environment Variables

The backend needs a few environment variables to connect to the database and external services.

These include `SPRING_DATASOURCE_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `GEMINI_API_KEY` and `FRONTEND_URL`.

Set them in your local environment or deployment settings. Keep passwords and API keys private and never push them to GitHub.

## API Endpoints

The backend has APIs for user authentication, match information, ball history, predictions, chat and AI questions.

Some of the main routes are:

- `GET /api/health`
- `POST /api/auth/signup`
- `POST /api/auth/login`
- `GET /api/matches`
- `GET /api/matches/{id}`
- `POST /api/matches`
- `GET /api/matches/{id}/balls`
- `POST /api/matches/{id}/predictions`
- `GET /api/matches/{id}/leaderboard`
- `GET /api/matches/{id}/chat`
- `POST /api/matches/{id}/chat`
- `POST /api/matches/{id}/ask`

## Why I Built This

I wanted to work on a project where the frontend, backend, database and real-time communication all come together.

While building Krikbuzz Live, I got to work with Spring Boot APIs, database relationships, JWT authentication, WebSockets and an external AI API. There is still room to improve the application, but the project gave me a chance to put these technologies together in a practical way.

**Krikbuzz Live is still being tested and improved.**
