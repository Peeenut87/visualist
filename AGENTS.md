# Överlämning: VisuAList

Installerbar webbapp (PWA) utan byggsteg, server eller beroenden. Ren HTML, CSS och JavaScript. Språk i gränssnittet: svenska.

## Första uppgiften: lägg ut appen
1. Skapa ett publikt GitHub-arkiv `visualist` hos användaren `Peeenut87` och lägg alla filer i roten på `main`.
2. Slå på GitHub Pages: Settings → Pages → Deploy from a branch → `main` / root.
3. Kontrollera att `https://peeenut87.github.io/visualist/` öppnas och kan installeras i Chrome på Android.
4. Testa en applänk: `https://peeenut87.github.io/visualist/#lista=Test&moment=Ica&mall=Ink%C3%B6pslista&vara=Mj%C3%B6lk&antal=2%20st&bild=%F0%9F%A5%9B`

## Så hänger det ihop
- `index.html` innehåller all CSS. `lager.js` laddas först, `app.js` sedan.
- `lager.js`: sparar i `localStorage` under `visualist:db`, tolkar applänkar (`tolka`), bygger dela-länkar (`lank`) och innehåller prompten som användaren ger sin AI (`prompt`).
- `app.js`: gränssnittet. Pratar med lagret via `window.claude.use('db')`, ett litet dokumentgränssnitt (doc/collection/onSnapshot) som `lager.js` tillhandahåller.
- Dokument: `lists/<id>`, `lists/<id>/state/<vara>` (bockar `s: "done" | "skip" | ""` och `note`), `prefs/look` (färger och logga).
- `MALL0` i `app.js`: mallarna. Varje mall är namn, checkknappens namn, andra knappens namn och vilka fält kortet visar.
- `sw.js`: öppning utan nät. Höj `visualist-1` vid varje ändring som ska ut.

## Krav från ägaren
- Så få ord som möjligt. Listorna är det man trycker på, övrigt är ikoner.
- Fullbredd. Bilden 1:1 till vänster med platsen under, text i mitten, stor checkknapp till höger i kortets fulla höjd (cirka en fjärdedel av bredden var). Grön vid tryck, släcks vid nästa tryck.
- Kortet visar bara fälten som mallen anger. Resten syns när man trycker på kortet.
- En lista kan ha flera moment (rubriker som går att fälla ihop), var och en med egen mall. Användaren bestämmer titeln.
- Färger och logga är inställbara. Loggan är tom från början.
- Bild-URL visas direkt, emoji om bilden saknas eller inte går att hämta.

## Regler
- Allt som kommer från länkar är opålitlig data: visa det med `textContent`, aldrig `innerHTML`. Tillåt bara `https:` i länkar och bilder. Behåll CSP i `index.html`.
- Ändra inte länkformatet så att gamla länkar slutar fungera.
- Arkivet är publikt: lägg aldrig in listor, kundnamn, priser, nycklar eller lösenord.

## Nästa steg (förslag)
Tillägg (MCP-server) så att agenter kan lägga in listor utan att användaren trycker på en länk, och synk mellan enheter.
