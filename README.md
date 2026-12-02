# SmartShop

A SmartShop közös bevásárlólistát kezel. A kiválasztott üzlet kategóriasorrendje határozza meg, milyen sorrendben jelennek meg a tételek. Az alkalmazás React és TypeScript felületből, Spring Boot backendből és PostgreSQL-adatbázisból áll.

<a id="running-the-application"></a>

## Indítás Dockerrel

Docker Desktop vagy Docker Engine és a `--wait` kapcsolót támogató Docker Compose v2 szükséges. A parancsokat a repó gyökérkönyvtárából futtasd.

1. Ha még nincs `.env` fájlod, másold le a [mintát](.env.example). Windows PowerShellben:

   ```powershell
   Copy-Item .env.example .env
   ```

   Linuxon és macOS-en: `cp .env.example .env`.

2. A `.env` fájlban töltsd ki a `SMARTSHOP_DB_PASSWORD` mezőt. Az alapértelmezett port 8080. Ha foglalt, módosítsd a `SMARTSHOP_PORT` értékét. A jelszó helyben marad, a `.env` fájl Gitből kizárt.

3. Indítsd el a projektet:

   ```bash
   docker compose --env-file .env -p smartshop up --build -d --wait --wait-timeout 180
   ```

4. Nyisd meg a [http://localhost:8080](http://localhost:8080) címet, vagy használd a beállított portot. A Docker együtt indítja a három szolgáltatást.

A `-p smartshop` adja meg a Docker-projekt nevét. Választhatsz másik nevet, például `smartshop-beadas`. Ugyanahhoz a példányhoz minden parancsban ugyanazt a nevet használd. A névhez külön adatbáziskötet tartozik, ezért a meglévő adataid eléréséhez a korábbi projektnevet használd. Két egyidejű példányhoz két külön port kell.

| Művelet | Parancs |
|---|---|
| Állapot | `docker compose --env-file .env -p smartshop ps` |
| Naplók | `docker compose --env-file .env -p smartshop logs --tail 100` |
| Leállítás | `docker compose --env-file .env -p smartshop stop` |
| Újraindítás leállítás után | `docker compose --env-file .env -p smartshop up -d --wait` |
| Konténerek eltávolítása | `docker compose --env-file .env -p smartshop down` |

A `down` megtartja az adatbáziskötetet. A `down --volumes` törli a kötetet és a tárolt adatokat. A `.env`-ben megadott jelszó átírásával egy már létrehozott adatbázis jelszava nem változik meg.

### Tiszta indítás mintaadatokkal

Használj új projektnevet, például `-p smartshop-demo`, a fenti indítóparancsban. Az új projekt saját adatbázist kap. Ha a jelenlegi példány is fut, az újhoz adj meg másik `SMARTSHOP_PORT` értéket.

Ha a meglévő helyi `smartshop` példányt akarod újrakezdeni, az első parancs **végleg törli annak mentett adatait**:

```bash
docker compose --env-file .env -p smartshop down --volumes
docker compose --env-file .env -p smartshop up --build -d --wait --wait-timeout 180
```

Az üres adatbázisba első induláskor két mintaüzlet és hat kategória kerül. A bevásárlólista üresen indul.

## A fő folyamat kipróbálása

1. Friss adatbázison válassz a két mintaüzlet közül. Ezek ugyanazt a hat kategóriát eltérő sorrendben használják.
2. A **New item** gombbal vegyél fel egy tejet és egy kenyeret eltérő kategóriában. Válts üzletet, vagy módosítsd a sorrendet a **Stores → Layout** alatt. A lista követi a bolti elrendezést.
3. Hozz létre egy kategóriát a **Categories** oldalon, és vegyél fel hozzá egy tételt. Amíg a kategóriát nem rendeled az üzlethez, a tétel figyelmeztetéssel a lista végén jelenik meg, és kipipálható marad.
4. Pipálj ki egy tételt, majd válts üzletet és frissítsd az oldalt. A jelölés és a kiválasztott üzlet megmarad. A **Remaining** szűri a megvásárolt tételeket, a **New shopping trip** visszaállítja a jelöléseket, a **Delete purchased** törli a kipipált tételeket.

A mennyiség, a mértékegység és a legfeljebb 250 karakteres megjegyzés külön-külön opcionális. A mennyiséget vesszővel vagy ponttal is megadhatod. A backend `HALF_UP` szabállyal legfeljebb három tizedesjegyre kerekít. Például az `1,1255` értékből `1,126` lesz. A nullára kerekedő mennyiség hibás.

<a id="development-and-testing"></a>

## Fejlesztés és tesztelés

**Backend:** JDK 25 szükséges. A `backend` mappából futtasd a `.\mvnw.cmd test` parancsot PowerShellben, Linuxon és macOS-en pedig a `./mvnw test` parancsot.

**Frontend:** Node.js 24 szükséges. A `frontend` mappából futtasd:

```bash
npm ci
npm test
npm run lint
npm run build
npm run test:regression
```

Ha a PowerShell tiltja az npm szkript futtatását, használd az `npm.cmd` parancsot. A regressziós ellenőrzés egy szándékosan hibássá tett és a javított API-kliensen is lefut, az eredmény a `frontend/tests/evidence/regression-204.txt` fájlba kerül.

Docker nélküli backendindításhoz indíts PostgreSQL 17-et egy `smartshop` adatbázissal, majd add meg a `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` és `SPRING_JPA_HIBERNATE_DDL_AUTO=update` környezeti változókat. A `backend` mappából futtasd a `.\mvnw.cmd spring-boot:run` vagy a `./mvnw spring-boot:run` parancsot. A backend a 8080-as porton indul. A frontend helyi indítását a [frontend útmutatója](frontend/README.md) írja le.

A Dockeres integrációs tesztet kizárólag külön tesztadatbázison futtasd. A teszt tételeket hoz létre, visszaállítja a vásárlási jelöléseket, és töröl tételeket. Az elkülönített futtatás és az adatmegőrzés ellenőrzése a [tesztelési útmutatóban](docs/testing.md) szerepel.

## Dokumentáció

- [Specifikáció és elfogadási feltételek](docs/specification.md)
- [Tesztek és ellenőrzési eredmények](docs/testing.md)
- [AI-döntések](docs/ai-decisions/README.md)
- [Az első működő verzió összefoglalója](docs/milestone-2.md) (`milestone-2` címke)
