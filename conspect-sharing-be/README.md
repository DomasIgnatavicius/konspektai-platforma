# conspect-sharing-be – platformos serverinė dalis

Java 21 · Spring Boot 4 · Spring Modulith (modulinis monolitas) · REST/JSON API · JPA/Flyway · WebSocket · Lombok · MapStruct.
Tik API: naudotojo sąsaja – atskiras React projektas [`../conspect-sharing-ui`](../conspect-sharing-ui),
kuris paleidžiamas ir diegiamas atskirai, o `/api` ir `/ws` užklausas nukreipia į šį serverį.

## Paleidimas

```powershell
mvn package -DskipTests
$env:APP_ADMIN_PASSWORD = "PasirinktasSlaptazodis1"
java -jar target/konspektai-1.0.0-SNAPSHOT.jar
```

API veikia http://localhost:8080; sąsają paleiskite `conspect-sharing-ui` projekte (`npm run dev`,
http://localhost:5173). Administratorius: `admin@konspektai.local` su `APP_ADMIN_PASSWORD`
slaptažodžiu (nenurodžius – sugeneruojamas ir parodomas žurnale). Registracijos patvirtinimo ir kiti laiškai
kūrimo aplinkoje matomi sąsajoje adresu http://localhost:5173/dev/mailbox.

Visi API keliai – `/api/**` (sesijos slapukas + CSRF `XSRF-TOKEN` slapukas / `X-XSRF-TOKEN` antraštė),
bendras redagavimas – `/ws/notes/{id}`.

Pastaba: projekto kelyje turi būti tik ASCII simboliai – Windows (kodų lentelė 1252) neperduoda `ų`, `ž` ir pan.
Java paleidikliui, todėl IntelliJ ir `mvn spring-boot:run` nerastų klasių.
Nuorodos el. laiškuose (registracijos patvirtinimas, slaptažodžio atkūrimas, kvietimai) veda į sąsają adresu
`app.ui-url` (numatyta http://localhost:5173, keičiama kintamuoju `APP_UI_URL`).

Duomenys saugomi `./data` (H2 failinė DB ir įkelti failai). PostgreSQL: profilis `postgres`
(`--spring.profiles.active=postgres`, kintamieji `DB_URL`, `DB_USER`, `DB_PASSWORD`).

## Testai

```powershell
mvn test
```

* `ModularityTest` – Spring Modulith patikrina modulių ribas ir ciklų nebuvimą, sugeneruoja diagramas į
  `target/spring-modulith-docs`.
* `LayeredArchitectureTest` – ArchUnit patikrina sluoksnių priklausomybių kryptį (žr. žemiau).
* `e2e/*E2eTest` – visa programa paleidžiama atsitiktiniame prievade, scenarijai vykdomi įdiegtoje Chrome
  naršyklėje per Playwright (`E2E_HEADLESS=false` – matomas langas). Sąsają tame pačiame prievade pateikia tik
  testams skirta `UiTestConfig` iš `../conspect-sharing-ui/dist`, todėl prieš testus paleiskite
  `npm run build` sąsajos projekte (kitas katalogas – `-De2e.ui.dist=...`).

## Moduliai

| Modulis | Atsakomybė |
|---|---|
| `shared` | bendras branduolys: saugumas, klaidos, laiko formatavimas, Markdown, GDPR SPI |
| `catalog` | universitetai, programos, dalykai, temos, tipai, grupės |
| `account` | registracija, prisijungimas, profilis, duomenų eksportas, ištrynimas, blokavimas |
| `material` | failų įkėlimas, antivirusinė patikra, paieška, vertinimai, komentarai |
| `notes` | konspektai, bendraautoriai, bendras redagavimas realiu laiku (WebSocket + OT) |
| `flashcards` | kortelių rinkiniai, kortelės iš konspekto fragmentų, kartojimas |
| `assessments` | kalendorius, priminimų nustatymai, idempotentiškas priminimų siuntimas |
| `moderation` | pranešimai apie turinį ir administratoriaus sprendimai |
| `notification` | pranešimai platformoje ir el. laiškų išsiuntimo eilė |
| `audit` | administracinių veiksmų žurnalas |

## Sluoksniai modulyje

Kiekvienas modulis `lt.vgtu.konspektai.<modulis>` suskirstytas į sluoksnius; priklausomybės eina tik žemyn
(`controller → dto/service → domain`, `service → repository → entity`), tai tikrina `LayeredArchitectureTest`.
Atskirų API fasadų nėra: kitam moduliui matomi tik `service` ir `domain` paketai (Spring Modulith `@NamedInterface`,
tikrina `ModularityTest`). Iškėlus modulį į mikroservisą, jo paslaugas pasiektų naujas REST valdiklis.

| Paketas | Turinys |
|---|---|
| `controller` | REST valdikliai (ir WebSocket apdorojimas) – dirba tik su DTO ir servisais |
| `dto` | užklausų/atsakymų įrašai ir `<Modulis>DtoMapper` (MapStruct: DTO ↔ domeno modelis) |
| `service` | verslo logika ir transakcijos; grąžina domeno modelius. Kiti moduliai kviečia šias paslaugas tiesiogiai |
| `domain` | domeno įrašai ir enum'ai be JPA/web priklausomybių |
| `repository` | Spring Data JPA repozitorijos |
| `entity` | JPA esybės (`*Entity`) ir `<Modulis>EntityMapper` (MapStruct: esybė → domeno modelis) |

Atvaizdavimą generuoja MapStruct kompiliavimo metu (`target/generated-sources/annotations`): komponentai yra
Spring bean'ai (`-Amapstruct.defaultComponentModel=spring`), o nepriskirtas tikslo laukas yra kompiliavimo klaida
(`-Amapstruct.unmappedTargetPolicy=ERROR`), todėl pridėjus lauką DTO ar domeno įraše jo neįmanoma pamiršti.
