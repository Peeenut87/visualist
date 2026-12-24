# VisuAList

Visuella listor från din AI. Be ChatGPT, Claude eller någon annan om en lista, tryck på länken du får, så ligger listan i appen med bilder, moment och stora checkknappar.

- Ingen inloggning, ingen server. Listorna sparas i telefonen.
- Hela listan ligger efter `#` i länken. Den delen skickas aldrig till webbplatsen.
- Bilder hämtas direkt från adresserna i listan.

## Installera
Öppna appens adress i Chrome på mobilen, tryck på menyn och välj **Installera app**.

## Koppla din AI
Tryck på **Kopiera prompten** i appen och klistra in den hos din AI.

## Länkens format
`#lista=Titel&moment=Rubrik&mall=Mall&vara=Namn&antal=2%20st&pris=20&plats=10-2&info=Kort&lank=https…&bild=https…%20🥛`

`vara` börjar en ny ruta. `moment` och `mall` gäller varorna efter.

## Filer
`app.js` gränssnittet, `lager.js` lagring och applänkar, `sw.js` öppning utan nät (höj `visualist-1` vid ändringar).
