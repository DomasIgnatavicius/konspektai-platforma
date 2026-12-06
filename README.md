# Konspektų ir mokymosi medžiagos bendrinimo platforma

| Projektas | Turinys |
|---|---|
| [`conspect-sharing-be`](conspect-sharing-be) | Spring Boot modulinis monolitas (REST API, WebSocket), e2e testai |
| [`conspect-sharing-ui`](conspect-sharing-ui) | React + Material UI naudotojo sąsaja |

Serveris ir sąsaja paleidžiami atskirai (du terminalai):

```powershell
cd conspect-sharing-be
mvn package -DskipTests
java -jar target/konspektai-1.0.0-SNAPSHOT.jar
```

```powershell
cd conspect-sharing-ui
npm install
npm run dev
```

Sąsaja – http://localhost:5173, API – http://localhost:8080.

Reikia JDK 21, Maven ir Node.js 20+ (npm). Daugiau – projektų README failuose.
