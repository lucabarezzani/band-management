# band-management
Backend per un gestionale di una banda musicale: gestisce l'anagrafica dei membri e delle sezioni, repertorio con le parti in PDF, calendario di prove, concerti e servizi, scalette, assegnazione delle parti ai musicisti ad ogni concerto, conferme di presenza ai servizi con quorum e statistiche per gli amministratori

Sviluppato con Spring Boot e PostgreSQL, con autenticazione JWT e 3 ruoli applicativi, in ordine gerarchico: ADMIN > DIRECTOR > MUSICIAN.

## Funzionalità
- Membri e sezioni
    - Registrazione con scelta dello strumento e login con JWT
    - Profilo personale con immagine caricata su Cloudinary
    - Gestione dei membri da parte dell'admin (creazione, modifica, ruolo, attivazione e disattivazione)
    - Ordine dei musicisti all'interno di ogni sezione, riordinabile dal maestro

- Repertorio
    - Pezzi con titolo, compositore, arrangiatore, durata e partitura
    - Parti in PDF per ogni strumento e voce (1° clarinetto, 2° tromba…)
    - Ricerca per titolo, compositore e arrangiatore, con paginazione e ordinamento

- Eventi
    - Tre tipi di evento: prove, concerti e servizi (processioni, sfilate, cerimonie)
    - Calendario unico con filtri per tipo e periodo
    - Previsioni meteo per gli eventi all'aperto, con avviso di pioggia
    - Esportazione in PDF degli eventi confermati

- Concerti
    - Scaletta ordinata con durata totale, esportabile in PDF
    - Stato della pratica SIAE
    - Assegnazione delle parti concerto per concerto: proposta automatica in base al posto in sezione, correzione e conferma da parte del maestro
    - Pagina "le mie parti" con i PDF da studiare per ogni concerto

- Servizi
    - Conferma di presenza (sì / no con motivo) entro una scadenza
    - Quorum minimo e controllo del quorum, che conferma o annulla il servizio

- Statistiche
    - Dashboard con membri attivi, prossimi eventi, servizi sotto quorum e pratiche SIAE aperte
    - Percentuale di risposte "sì" ai servizi per musicista, filtrabile per periodo e strumento

## Tecnologie utilizzate
- Linguaggio Java (versione 21)
- Framework Spring Boot
- PostgreSQL
- JWT per l'autenticazione
- Cloudinary per la gestione dei file
- Open-Meteo per il meteo
- OpenPDF per la generazione dei PDF
- Maven per la build

## Ruoli e permessi
Come detto sopra, i ruoli sono gerarchici: chi ha un ruolo può fare anceh tutto ciò che permettono di fare i ruoli sotto di lui
- ADMIN: amministratore della piattaforma: può gestire gli strumenti, visualizza le statistiche, esporta in PDF l'elenco dei servizi, più tutto ciò che fa il maestro
- DIRECTOR: maestro: gestisce il repertorio, le parti, gli eventi, le assegnazioni delle parti, il controllo del quorum e la conferma o meno di un evento, più tutto ciò che può fare il musicista
- MUSICIAN: musicista: consulta calendario e repertorio, risponde ai servizi, scarica le proprie parti assegnate dal maestro, gestisce il proprio profilo

## Modello dati
Il database è composto da 11 tabelle. Di seguito vengono descritte. Nella root del progetto è presente il diagramma ER in formato immagine o json:
- users: membri della banda, con ruolo, strumento e posto nella sezione
- instruments: strumenti, raggruppati per sezione (legni, ottoni, percussioni)
- pieces: pezzi del repertorio
- parts: parti in PDF di un pezzo, per strumento e voce
- events: dati comuni a tutti gli eventi
- rehearsals: prove (sottoclasse di events)
- concerts: concerti, con lo stato della pratica SIAE (sottoclasse di events)
- services: servizi, con quorum, scadenza e stato (sottoclasse di events)
- concert_pieces: scaletta di un concerto, con l'ordine dei pezzi
- part_assignments: quale parte suona ogni musicista, per ogni pezzo di ogni concerto
- attendances: conferme di presenza ai servizi

events è la classe base di una gerarchia JOINED con 3 sottoclassi: rehearsals, concerts e services. I tre tipi condividono dati comunie  eil calendario, ma hanno campi e comportamenti propri (scaletta e SIAE per i concert, quorum e scadenza per i servizi).
Con JOINED i campi comuni stanno nella tabella events, mentre ogni sottoclasse ha una propria tabella con i soli campi specifici; la sua chiave primaria è anche chiave esterna verso events.id.

## API Esterne
Nel progetto vengono utilizzati 2 servizi esterni:
- Cloudinary: caricamento e gestione immagini del profilo e PDF
- Open-Meteo: previsioni meteo per l'ora di inizio degli eventi all'aperto, con avviso di pioggia.

## Requisiti per l'avvio del progetto
- Java 21
- Maven (oppure il wrapper ./mvnw incluso nel progetto)
- un database PostgreSQL raggiungibile
- un account Cloudinary con il piano gratuito

## Procedura per l'avvio del progetto
1. clonare il repository
```bash
git clone https://github.com/lucabarezzani/band-management
cd [cartella]
```

2. creare un DB vuoto su PostgreSQL. Le tabelle vengono create automaticamente da Hibernate al primo avvio. Nella tabella user sarà presente inoltre un utente di default amministratore

3. Configurare le variabili d'ambiente: le credenziali non sono incluse nel repository, ma è presente un file properties.env.example che contiene tutto quello che serve. Nello specifico, è necessario creare un file properties.env contenente:
    - DB_URL: L'url del DB
    - DB_USERNAME: username per accesso al DB
    - DB_PWD: password per accesso al DB
    - JWT_SECRET: secret per firmare i tojen JWT (vedi sotto)
        Per generarlo:
        ```bash
        openssl rand -base60 32
        ```
    - ADMIN_USERNAME: username dell'amministratore di default
    - ADMIN_PASSWORD: password dell'amministratore di default (da cambiare dopo il primo accesso)
    - ADMIN_EMAIL: email dell'amministratore di default
    - ADMIN_FIRSTNAME: nome dell'amministratore di default
    - ADMIN_LASTNAME: cognome dell'amministratore di default
    - CLOUDINARY_CLOUD_NAME: nome dell'istanza Cloudinary
    - CLOUDINARY_API_KEY: API key Cloudinary
    - CLOUDINARY_API_SECRET: Secret Cloudinary
    - OPENMETEO_URL = https://api.open-meteo.com (URL di OpenMeteo)

Il file properties.env viene letto automaticamente all'avvio ed è escluso dal repository tramite .gitignore.

**ATTENZIONE** per poter scaricare i PDF da Cloudinary, è necessario abilitare l'opzione "Allow delivery of PDF and ZIP files" nelle impostazioni di sicurezza dell'account. Senza, Cloudinary ritorna 401 alle chiamate ai PDF.

4. avviare l'applicazione
    ```bash
    ./mvnw spring-boot:run
    ```
L'applicazione risponde su http://localhost:8080/api

## Documentazione e test delle API
con l'applicazione avviata, la documentazione interattiva è disponibile su: http://localhost:8080/swagger-ui.html
Nella root è presente anche una collection postman in formato JSON.

## Convenzioni e scelte progettuali
- Tutti gli endpoint hanno il prefisso /api, con il nome al plurale
- Gli endpoint /me agiscono sull'utente autenticato, ricavato dal JWT
- Gli elenchi che crescono nel tempo sono paginati con i parametri page, size e sort; le liste legate ad un singolo elemento (scaletta, parti di un pezzo, assegnazioni) sono restituite per intero
- Le date sono in formato ISO 8601 in UTC (2026-12-21T20:00:00Z). I filtri per periodo usano giorni interpretati nel fuso orario italiano
- Codici di risposta: 
    - 200: lettura e modifica
    - 201: creazione
    - 204: eliminazione
    - 400: dati non validi
    - 401: autenticazione mancante o scaduta
    - 403: non autorizzato (ruolo troppo basso)
    - 404: risorsa inesistente
    - 409: risorsa in conflitto (AlreadyExistsException)
    - 502: servizio esterno non disponibile
- Tutti gli errori hanno lo stesso formato:
```json
{
  "error": "Bad Request",
  "message": "Invalid data",
  "timestamp": "2026-11-25T18:00:00Z",
  "errors": {
    "email": "email must be a valid email address"
  }
}
```
Il campo errors è presente solo per gli errori di validazione
- Ereditarietà JOINED per gli eventi: mantiene lo schema normalizzato, permette a attendances di riferirsi a events con una normale chiave esterna e consente query polimorfiche (TYPE(e) IN :types) per il calendario.
    - SINGLE_TABLE metterebbe tutto in un'unica tabella, con molte colonne sempre vuote (il quorum di una prova, lo stato SIAE di un servizio) e senza poter usare NOT NULL sui campi specifici.
    - TABLE_PER_CLASS non avrebbe una tabella comune: attendances non potrebbe avere una chiave esterna verso "un evento qualsiasi" e le ricerche su tutti gli eventi richiederebbero delle UNION.
- Ci sono delle chiavi primarie composte per le tabelle di collegamento (concert_pieces, part_assignments, attendances), in cui l'identità di una riga à data dalla combinazione di due entità
- Lo stesso pezzo può essere suonato con parti diverse in concerti diversi. La proposta automatica distribuisce i musicisti tra le parti in base al posto in sezione (sectionOrder) e non modifica mai le assegnazioni già confermate dal maestro
- Le conferme di presenza sono collegate alla classe events, non solo ai servizi. L'idea di un possibile sviluppo futuro è quella di estendere il controllo anche alle altre tipologie di eventi
- Login con username e non con email: essendo che nelle bande ormai (purtroppo) ci sono persone meno giovani, potrebbe succedere che la mail non è univoca (per esempio, il papà che usa la mail del figlio). Pertanto, la login si basa su un altro campo, scelto dall'utente, "username".
- Il codice che parla con Cloudinary e con Open-Meteo è isolato in service dedicati, così il resto dell'applicazione non dipende dal fromato delle loro risposte.

## Possibili sviluppi futuri
- Notifiche email: promemoria per gli eventi, esito del controllo del quorum, comunicazioni generiche
- Job pianificati per il controllo automatico del quorum alla scadenza e per i promemoria
- Copia delle assegnazioni da un concerto ad un altro
- Registro delle presenze effettive per tutte le tipologie di eventi
- Assenze dichiarate ai concerti escluse dalla proposta automatica delle parti
- Quorum per sezione nei servizi
- Statistiche parametrizzabili per sezione e tipo di evento
- Ricerca a più parole sui membri