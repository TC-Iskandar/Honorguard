# Honorguard

A squad-based tabletop combat game in Java. It can be played in the console, and has the beginnings of a web version built with Spring Boot and React.

## Requirements

- Java 17
- Maven
- Node.js 22.12 or newer, with npm (only for the web page)

## Run the web version

The server and the page run separately, so use two terminals.

Start the server on port 8080:

```bash
mvn spring-boot:run
```

Start the page on port 5173:

```bash
cd frontend
npm install
npm run dev
```

Then open http://localhost:5173. During development, Vite passes requests to `/api` on to the server.

## Run the console version

Run `Main` from your IDE with the project folder as the working directory, or use Maven:

```bash
mkdir -p src/main/java/OutputFiles
mvn compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=Main
```

The `OutputFiles` folder is not in git and has to exist before the game starts. Each run writes its output to `Output.txt` there.

## Tests and checks

```bash
mvn test
```

In `frontend/`:

```bash
npm run lint
npm run build
```

## Project layout

| Path | Contents |
| --- | --- |
| `src/main/java/Units/` | Squads, weapons, dice, traits and factions |
| `src/main/java/Scripts/` | Console menus |
| `src/main/java/Web/` | Spring Boot server and API |
| `src/test/java/` | Java tests |
| `frontend/` | React page (Vite and TypeScript) |
| `squads/` | Squads as JSON files |

## API

| Endpoint | Returns |
| --- | --- |
| `GET /api/factions` | The names of all factions |
