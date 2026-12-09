# SmartShop – Üzletfüggő bevásárlólista

## 1. Cél és technológia
A SmartShop webalkalmazás a kiválasztott üzlet kategóriasorrendje alapján rendezi a bevásárlólistát.

React és TypeScript frontend, Java és Spring Boot backend, PostgreSQL-adatbázis.

## 2. Szerepkör és fő forgatókönyv
Egy szerepkör van, a **vásárló**, aki regisztráció nélkül használja a közös listát. A három nézet a **Bevásárlólista**, a **Bevásárlási mód**, valamint az **Üzletek és kategóriák**. A vásárló üzletet választ, szükség szerint beállítja a kategóriasorrendet, tételeket vesz fel és kipipálja őket.

## 3. Elfogadási feltételek

**EF1 – Üzletek.** Induláskor két mintaüzlet érhető el, eltérő kategóriasorrenddel. Új üzlet egyedi, nem üres névvel hozható létre; kezdetben nincs hozzá elhelyezett kategória. Üzletváltáskor a listaelemek és kipipálások megmaradnak, csak a sorrend és a figyelmeztetések változhatnak.

**EF2 – Termékkategóriák.** Induláskor közös, globális kategóriák vannak (pl. Zöldség-gyümölcs, Pékáru, Tejtermékek, Húsáru, Italok, Háztartás). Új kategória létrehozható, de egyik üzletbe sem kerül be automatikusan. Üres vagy már létező kategórianév nem fogadható el, kis- és nagybetűtől függetlenül.

**EF3 – Bolti elrendezés.** Az üzlethez kategóriák rendelhetők, fel/le gombokkal átrendezhetők, illetve onnan eltávolíthatók. Egy kategória egy üzletben legfeljebb egyszer szerepelhet. Az első elem feljebb, illetve az utolsó lejjebb mozgatása nem változtat a sorrenden; más üzletek elrendezése érintetlen marad.

**EF4 – Termékek kezelése.** A név és a globális kategória kötelező. A pozitív egész vagy tizedes mennyiség, a választható vagy egyedi mértékegység és a legfeljebb 250 karakteres megjegyzés külön-külön opcionális. Bevitelkor a pont és a vessző is elfogadott, a vesszőt számfeldolgozás előtt normalizáljuk. A backend felvételkor és módosításkor három tizedesjegyre kerekít (`HALF_UP`), elutasítja a nullára kerekedő értéket, a többit kerekítve tárolja és adja vissza. A felület vesszővel, felesleges záró nullák nélkül jelenít meg. Példák: `1,1255` → `1,126`, `1.1254` → `1,125`, `0,0009` → `0,001`, `2,9999` → `3`. A `0,0001` hibás. A tételek módosíthatók és törölhetők. Azonos név kétszeri felvétele két külön tételt ad.

**EF5 – Bevásárlási sorrend.** A még nem megvásárolt tételek a kiválasztott üzlet kategóriasorrendjében, kategóriánként csoportosítva jelennek meg; kategórián belül a hozzáadás sorrendje számít. Ha a Pékáru a Tejtermékek előtt van, a Kenyér a Tej előtt látszik akkor is, ha később vették fel.

**EF6 – Hiányzó kategória.** Ha egy termék kategóriája nincs elhelyezve az adott üzletben, a tétel a lista végére kerül, pirossal aláhúzva, „A kategória nincs elhelyezve ebben az üzletben” figyelmeztetéssel. A termék ekkor is kipipálható. A kategória elhelyezése után a figyelmeztetés eltűnik.

**EF7 – Vásárlási állapot.** A termék kipipálható, a jelölés visszavonható. A megvásárolt termék az alaplistán marad, de a hátralévő nézetből eltűnik. Az „Új bevásárlás” minden jelölést visszaállít; a „Megvásároltak törlése” csak a kipipált tételeket törli. Üres listánál és az összes termék megvásárlásakor megfelelő üzenet jelenik meg.

**EF8 – Hibakezelés és adatmegőrzés.** Üres név, érvénytelen üzlet-/kategóriaazonosító, duplikált üzlet–kategória kapcsolat, hibás (0, negatív, nem numerikus) mennyiség és 250 karakternél hosszabb megjegyzés esetén a művelet elutasítandó, az adatok nem változhatnak. Az üzletek, kategóriák, elrendezések, termékek, kipipálások és a kiválasztott üzlet PostgreSQL-ben tárolódnak, újraindítás után megmaradnak.

## 4. Korlátok és értelmezések
A kategória globális, az elhelyezése üzletenkénti. A hiányzó elhelyezés jelzése a bolti beállításra vonatkozik. A hatókörön kívül esik az útvonal-optimalizálás, az üzlet- és kategóriatörlés, az automatikus termékfelismerés, az árak kezelése, a bolti alaprajz, a GPS, a többfelhasználós működés és a mobilra optimalizálás.
