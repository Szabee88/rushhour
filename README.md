# Rush Hour
Kétszemélyes parancssoros játék véletlenül lépő gépi ellenféllel.

## Indítás Windows alatt
A projekthez JDK 21 és Maven 3.9 kell. Az első fordításhoz internet is szükséges.
Nyiss PowerShellt a pom.xml mappájában.

```powershell
java -version
mvn -v
mvn clean install
java -jar .\target\rushhour-jar-with-dependencies.jar
```

Mindkét verzióellenőrzésnél Java 21 jelenjen meg. Ha a Maven másik Javát használ, állítsd a JAVA_HOME változót a JDK 21 mappájára. Ha a parancs ismeretlen, add a megfelelő bin mappát a PATH-hoz, majd nyiss új terminált.

IntelliJ IDEA-ban nyisd meg a pom.xml fájlt projektként. Válassz JDK 21-et a projekthez és a Maven futtatásához. Használhatod a beépített Mavent, a Maven ablakban futtasd a clean install célokat. A Main osztály közvetlenül is futtatható a projekt gyökérmappájából.

## Játék
A humán játékos kezd. A saját sorában A jobbra, B balra távozik. A sor- és oszlopszámok 1-től indulnak. Bármelyik járművet mozgathatod a saját tengelyén. A kijáratnál csak a saját célautódat vezetheted ki, egy lépéssel teljesen a táblán kívülre. Ha nincs lépés, döntetlen. A gép előbb egy mozgatható autót sorsol, majd annak egy lépését. Nincs körlimit vagy megoldhatósági vizsgálat.

| Parancs | Hatás |
|---|---|
| C -1 | C egy mezőt felfelé vagy balra |
| A 3 | A három mezőt jobbra, ha szabad az út |
| lista | Autók és megengedett előjeles távolságok |
| ment / tolt | Pálya és soron következő játékos írása / olvasása az allas.txt fájlban |
| xml / folytat | Meccs írása / olvasása a mentes.xml fájlban, játékosnévvel együtt |
| top | Ranglista az automatikusan létrejövő helyi H2 adatbázisból |
| sugo / vege | Súgó / kilépés |

Minden fájl a munkamappához képest értendő. Az `xml proba` a mentes-proba.xml fájlba menti a táblát, a játékos nevét és azt, ki következik. A `folytat proba` ezt tölti vissza. A név 1–40 angol betűből, számból, kötőjelből vagy aláhúzásból állhat, kis- és nagybetűtől függetlenül. Azonos névvel felülírod a korábbi mentést. Név nélkül továbbra is a mentes.xml használható. Újraindítás után adj meg egy nevet, majd írd be, hogy folytat. Az XML visszaállítja a mentett nevet is. A gép következő véletlen döntése eltérhet. A ranglista külön él, újrajátszott mentés győzelme is beleszámít.

## Pályafájl
Alapesetben a palya.txt töltődik be. Másik fájl útvonalát első argumentumként adhatod meg. Hibás vagy hiányzó indítófájlnál a beépített 6×12-es pálya indul. Játék közben hibás betöltésnél a régi állás marad.

```text
3 6 A
A 1 1 H 2
B 3 5 H 2
C 2 4 V 2
```

A fejléc a sorok számát, az oszlopok számát és a soron lévő játékost adja meg. Új pályán A kezd. A további sorokban az azonosító, a felső vagy bal szélső mező sora és oszlopa, a tengely (H vízszintes, V függőleges) és a hossz szerepel. Méretkorlát 100×100, egyedi azonosítók A–Z. A és B vízszintes.

## Ellenőrzés
A clean install lefuttatja a Checkstyle-ellenőrzést és a JUnit 5 teszteket, majd futtatható JAR-t készít. A JaCoCo a Main kivételével osztályonként legalább 80% sorlefedettséget követel meg. A jelentés a target/site/jacoco/index.html fájlban nyitható meg.
