// VisuAList: lagring i telefonen + listor som kommer in via applänk. Ingen server, ingen inloggning.
(() => {
  const NY = 'visualist:', DB = NY + 'db';
  let D = {}; const read = () => { try { D = JSON.parse(localStorage.getItem(DB)) || {} } catch { D = {} } }; read();
  let subs = [], fel = '';
  const skriv = () => { try { localStorage.setItem(DB, JSON.stringify(D)) } catch { throw new Error('Telefonens lagring är full') } };
  const kopia = v => JSON.parse(JSON.stringify(v));
  const las = c => { const n = c.split('/').length + 1; return Object.keys(D).filter(k => k.startsWith(c + '/') && k.split('/').length === n).map(k => ({ id: k.slice(c.length + 1), exists: true, data: () => D[k] })) };
  const snap = c => ({ metadata: { fromCache: false }, docs: las(c) }), fire = () => subs.forEach(s => setTimeout(() => s.on && s.f(snap(s.c))));
  const andra = f => { read(); f(); skriv(); fire() };
  const db = {
    doc: p => ({ get: async () => ({ exists: p in D, data: () => D[p] }), set: async v => andra(() => D[p] = kopia(v)), update: async v => andra(() => D[p] = { ...D[p], ...kopia(v) }), delete: async () => andra(() => delete D[p]) }),
    collection: c => ({ get: async () => snap(c), onSnapshot: f => { const s = { c, f, on: true }; subs.push(s); setTimeout(() => s.on && f(snap(c))); return () => { s.on = false; subs = subs.filter(x => x !== s) } } })
  };
  addEventListener('storage', e => { if (e.key === DB) { read(); fire() } });

  // ---------- applänken: #lista=…&moment=…&mall=…&vara=…&antal=…&pris=…&bild=… ----------
  const ORD = { lista: 'lista', list: 'lista', titel: 'lista', title: 'lista', galler: 'galler', 'gäller': 'galler', about: 'galler', moment: 'moment', grupp: 'moment', section: 'moment', group: 'moment', mall: 'mall', template: 'mall', vara: 'vara', sak: 'vara', item: 'vara', antal: 'antal', qty: 'antal', pris: 'pris', price: 'pris', info: 'info', note: 'info', plats: 'plats', place: 'plats', bild: 'bild', image: 'bild', emoji: 'bild', lank: 'lank', 'länk': 'lank', link: 'lank', url: 'lank', kopare: 'kopare', 'köpare': 'kopare', buyer: 'kopare', datum: 'datum', date: 'datum', tid: 'tid', time: 'tid' };
  const av = s => { s = s.replace(/\+/g, ' '); try { return decodeURIComponent(s) } catch { return s.replace(/(%[0-9a-f]{2})+/gi, m => { try { return decodeURIComponent(m) } catch { return m } }) } };
  const hash = t => { let h = 5381; for (const c of t) h = (h * 33 ^ c.codePointAt(0)) >>> 0; return h.toString(36) };
  const httpsOnly=v=>{try{const u=new URL(String(v||''));return u.protocol==='https:'&&u.hostname&&!u.username&&!u.password&&!/[\s\\]/.test(String(v))?String(v):''}catch{return ''}};
  const validDate=v=>{if(!/^\d{4}-\d{2}-\d{2}$/.test(v)||v.slice(0,4)==='0000')return false;const d=new Date(v+'T00:00:00Z');return Number.isFinite(d.getTime())&&d.toISOString().slice(0,10)===v};
  const validTime=v=>/^([01]\d|2[0-3]):[0-5]\d$/.test(v);
  function tolka(txt) {
    const m = String(txt || '').match(/#\s*((?:lista|list|titel|title)=[^\s<>"]+)/i) || String(txt || '').match(/^\s*((?:lista|list|titel|title)=[\s\S]+)$/i); if (!m) return null;
    let raw = m[1].replace(/[)\].,]+$/, ''); const L = { title: '', about: '', items: [] }; let g = '', ml = '', i = null; const sedda = {};
    for (const del of raw.replace(/&amp;/g, '&').split('&')) {
      const x = del.indexOf('='); if (x < 1) continue; const k = ORD[av(del.slice(0, x)).trim().toLowerCase()], v = av(del.slice(x + 1)).trim().slice(0, 1500); if (!k || !v) continue;
      if (k === 'lista') L.title = v.slice(0, 80); else if (k === 'galler') L.about = v.slice(0, 160); else if (k === 'moment') { g = v.slice(0, 80); ml = ''; i = null } else if (k === 'mall') { ml = v.slice(0, 40); if (i) i.m = ml }
      else if (k === 'vara') { const b = hash(g + '|' + v), n = sedda[b] = (sedda[b] || 0) + 1; i = { id: 'l' + b + (n > 1 ? '-' + n : ''), t: v.slice(0, 200) }; if (g) i.g = g; if (ml) i.m = ml; L.items.push(i) }
      else if (!i) continue; else if (k === 'antal') i.n = v; else if (k === 'pris') i.pr = /^[\d\s.,]+$/.test(v) ? v + ' kr' : v; else if (k === 'datum') { if(validDate(v))i.date=v } else if (k === 'tid') { if(validTime(v))i.time=v } else if (k === 'info') i.info = v; else if (k === 'plats') i.ref = v.slice(0, 20); else if (k === 'kopare') i.buyer = v; else if (k === 'lank') { if (httpsOnly(v)) i.url = v }
      else if (k === 'bild') { const u = v.match(/https:\/\/\S+/), e = v.replace(/https?:\/\/\S+/g, '').trim(); if (u && httpsOnly(u[0])) i.pu = u[0]; if (e && e.length <= 16 && /\p{Extended_Pictographic}/u.test(e)) i.em = e }
    }
    if (!L.items.length) return null; if (!L.title) L.title = 'Lista'; return { ...L, id: 'l' + hash(raw) };
  }
  function taemot(txt) {   // samma länk igen öppnar samma lista, med bockarna kvar
    const L = tolka(txt); if (!L) return null; const p = 'lists/' + L.id; read();
    if (!D[p]) { const { id, ...v } = L; D[p] = { ...v, created: new Date().toISOString(), from: 'lank' }; skriv() } else if (D[p].archived) { D[p].archived = false; skriv() }
    try { sessionStorage.setItem('lista', L.id) } catch {} return L.id;
  }
  const kom = () => { if (!location.hash) return; let id = null; try { id = taemot(location.hash) } catch (e) { fel = e.message } history.replaceState(null, '', location.pathname); return id };
  kom(); addEventListener('hashchange', () => { if (kom()) location.reload() });
  const BAS = location.origin === 'https://appassets.androidplatform.net' ? 'https://peeenut87.github.io/visualist/' : location.origin + location.pathname.replace(/index\.html$/, '');
  const enc = s => encodeURIComponent(s).replace(/[()!'*]/g, c => '%' + c.charCodeAt(0).toString(16).toUpperCase());
  function lank(l, its) { const u = [['lista', l.title], ['galler', l.about]]; let g, m; for (const i of its) { if (i.g !== g) { g = i.g; m = undefined; if (g) u.push(['moment', g]) } if (i.m !== m) { m = i.m; if (m) u.push(['mall', m]) } u.push(['vara', i.t], ['antal', i.n], ['pris', i.pr], ['datum', i.date], ['tid', i.time], ['plats', i.ref], ['info', i.info], ['kopare', i.buyer], ['lank', i.url], ['bild', [i.pu, i.em].filter(Boolean).join(' ')]) } return BAS + '#' + u.filter(x => x[1]).map(([k, v]) => k + '=' + enc(v)).join('&') }

  let inst = null; addEventListener('beforeinstallprompt', e => { e.preventDefault(); inst = e; document.getElementById('installera')?.removeAttribute('hidden') });
  const prompt = (style="full",birthdays=false) => `Jag använder appen VisuAList. När jag ber om en lista (inköp, packning, att göra, vad som helst) ska du svara med en länk som öppnar listan i appen, som en klickbar länk med texten "Öppna i VisuAList". Skriv bara länken och högst en rad till.

Bygg länken så här, allt i en enda rad:
${BAS}#lista=Titel&moment=Rubrik&mall=Mall&vara=Namn&antal=2%20st&pris=20&info=Kort&bild=%F0%9F%A5%9B

- lista: titeln jag ber om. Först, en gång.
- moment: rubrik, till exempel Ica, Amazon eller Städa. Gäller alla varor efter den, tills nästa moment.
- mall: direkt efter varje moment. Välj den som passar uppgiften (samma lista kan ha flera moment och mallar):
  Inköpslista – varor att köpa (bild, antal, pris).
  Önskelista – önskemål och produktförslag (bild, pris).
  Matlista – maträtter eller måltidsplan (bild, info).
  Packlista – saker att packa (bild, antal).
  Att göra – vardagsuppgifter (bild, info).
  Städlista – städuppgifter (bild, info).
  Plocklista – plocka varor (bild, plats, köpare, info).
  Kontrollista – inventera eller kontrollera (bild, plats, info).
  Slänglista – saker att kassera (bild, plats, inköpspris när känt).
  Fotolista – saker att fotografera (bild, plats, info).
  Prislista – prisgranskning (bild, plats, pris, info).
  Inköpsrunda – söka och jämföra inköp (bild, pris, info).
  Checklista – övriga avprickningsbara uppgifter (bild, info).
  Förslag – valbara idéer (bild, pris, info).
  Dagsplan – aktiviteter i Dag (bild, datum, tid, info).
- vara: namnet på saken eller uppgiften. Varje vara börjar en ny ruta.
- Titelstil: ${style==="clean"?"Clean – få ord, skriv bara tydlig produkttyp (t.ex. Skor); lägg endast till den minsta nödvändiga skillnaden om flera varor annars blir identiska. Flytta fakta till info/antal/plats när de behövs.":style==="medium"?"Medium – märke och tydlig produkttyp (t.ex. Haglöfs skor), lägg bara till nödvändig modell/variant för att skilja varor åt. Resten i info/antal/plats.":"Full – behåll den faktiska fullständiga produkttiteln, utan påhittade detaljer."} Ändra aldrig länkformatet.
- Efter varje vara, före nästa vara: antal = mängd/antal och enhet; pris = verifierat pris i SEK, bara siffror med eventuell decimal; plats = faktisk plats/lagerreferens; info = kort relevanta fakta, modell/variant eller tid; kopare = köparuppgift när användaren själv vill ha den. Utelämna okända eller irrelevanta fält. För Slänglista: lägg känt inköpspris i info (länkformatet har inget separat inköpsprisfält). Sätt lank till den faktiska direkta HTTPS-länken till exakt samma produkt eller annons, när den är verifierad. Inte en kategori, söksida eller liknande produkt. Knyt länken till rätt vara och utelämna den om du inte har en säker länk.
- bild: alltid med. Använd en verifierad verklig direkt HTTPS-adress till en liten bildfil/miniatyrbild från exakt samma produkt eller annons, följd av %20 och en emoji. Aldrig en generisk, liknande eller uppdiktad produktbild eller URL. Om du inte kan verifiera att bilden föreställer just varan, använd endast en passande emoji. Placera bild och lank efter den vara de hör till, före nästa vara.

Du är agenten som gör arbetet och letar fakta; VisuAList visar resultatet så att jag kan bocka av eller välja bort kort. Appen hämtar inte själv produktdata. Listor visas i Listor; använd mall=Att göra för uppgifter i Att göra, mall=Förslag för valbara idéer och mall=Dagsplan för tidsatta påminnelser eller dagsaktiviteter under Att göra → Dag. Appen visualiserar påminnelsen, den ställer inte automatiskt alarm. Vid en blandad begäran: använd separata moment med rätt mall, eller separata länkar om det blir tydligare. Samma karta ska ligga i respektive sektion utan att dupliceras. Efter varje aktivitet i Dagsplan: datum=YYYY-MM-DD, tid=HH:mm (24 timmar); utelämna okända datum/tider, gissa aldrig. Exempel: moment=Vardag&mall=Dagsplan&vara=Tv%C3%A4tt&datum=2026-01-01&tid=17%3A00&bild=%F0%9F%A7%BA. Vid inköp, t.ex. köttfärs, sök den specifika varan hos vald eller relevant verklig butik (ICA, Willys, Lidl m.fl.) enligt mina kända preferenser och ort. Gruppera moment per butik vid behov. Använd faktisk förpackning/variant, aktuell verifierad prisuppgift, exakt produktsida och direkt thumbnail från just samma produkt på butikens egen sida när de finns. Utelämna pris och/eller länk om det inte går att verifiera; använd emoji om bilden inte går att verifiera. Gissa aldrig. Fråga bara när det behövs.

Exempel på struktur (värden ska kodas som ovan): inköp = moment Butik, mall Inköpslista, vara Produkt, antal Mängd, pris känt pris, lank exakt produktsida, bild exakt thumbnail eller emoji. Plock = moment Hylla, mall Plocklista, vara Produkt, plats lagerreferens, info relevant variant, bild bild eller emoji. Att göra = moment Vardag, mall Att göra, vara Uppgift, info tid eller plats, bild emoji. Förslag = moment Presentidéer, mall Förslag, en vara per idé, pris/lank/bild när verifierade. Inga extra statusfält: appen hanterar bock och rött X.

När jag ber om förslag: gör varje förslag till en separat vara med sin egen korrekta lank och bild när de finns. Välj Förslag för idéer så jag kan välja bort enskilda kort. Använd Önskelista för uttryckliga önskemål.

Koda alla värden som i en webbadress (mellanslag %20, & blir %26, # blir %23, åäö och emojier i UTF-8). Högst 40 varor per länk, annars flera länkar.${birthdays?"\n\nOm jag ger dig en separat födelsedagsprompt: skapa en egen VisuAList-presentlista enligt samma format, med verifierade produkter från de önskelänkar och intressen jag väljer att dela. Hitta inte på uppgifter.":""}`;
  const steps = ['Kopiera prompten.', 'Klistra in den i din AI, under anpassade instruktioner eller först i en chatt.', 'Be om en lista och tryck på länken du får.'];
  const extra = ($, m) => {
    const ta = $('textarea', { rows: 2, placeholder: 'Klistra in en listlänk här', 'aria-label': 'Klistra in en listlänk', id: 'klistra' }); ta.addEventListener('input', () => { if (!ta.value.trim()) return; let id = null; try { id = taemot(ta.value) } catch (e) { m.textContent = e.message; return } if (id) location.reload(); else m.textContent = 'Ingen lista hittades i texten' });
    const b = $('button', { class: 'btn', id: 'installera', onclick: async () => { if (!inst) return; inst.prompt(); await inst.userChoice; inst = null; b.hidden = true } }, 'Installera appen'); b.hidden = !inst; if (fel) m.textContent = fel;
    return [b, ta];
  };
  window.claude = { standalone: { status: () => '', refresh: () => {}, onChange: () => {}, settings: () => null, prompt, steps, extra, share: async (l, its) => { const url = lank(l, its); try { if (navigator.share) await navigator.share({ title: l.title, url }); else { await navigator.clipboard.writeText(url) } } catch (e) { if (e.name !== 'AbortError') try { await navigator.clipboard.writeText(url) } catch {} } } },
    use: async n => n === 'db' ? db : n === 'assets' ? { upload: b => new Promise((ok, no) => { const r = new FileReader(); r.onload = () => ok({ id: '', url: r.result }); r.onerror = no; r.readAsDataURL(b) }) } : null };
  navigator.storage?.persist?.().catch(() => {});
  if (location.origin !== 'https://appassets.androidplatform.net' && 'serviceWorker' in navigator && isSecureContext) navigator.serviceWorker.register('sw.js').catch(() => {});
})();
