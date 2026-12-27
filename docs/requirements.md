# RefurbTrace - Analisi dei requisiti

## 1. Obiettivo del sistema

Il sistema deve consentire la gestione del processo di ricondizionamento dei dispositivi elettronici, garantendo la tracciabilità dei dispositivi, dei componenti hardware e delle operazioni effettuate.

## 2. Attori del sistema

### 2.1 Administrator (ADMIN)

- Gestione degli utenti.
- Gestione dei ruoli e delle autorizzazioni.
- Accesso a tutte le funzionalità del sistema.

### 2.2 Operator (OPERATOR)

- Gestione dei clienti e dei fornitori.
- Gestione degli acquisti e delle vendite.
- Gestione del magazzino.
- Gestione delle garanzie.

### 2.3 Technician (TECHNICIAN)

- Diagnostica dei dispositivi.
- Gestione delle riparazioni.
- Installazione e rimozione dei componenti.
- Verifica del funzionamento dei dispositivi.

## 3. Requisiti funzionali

### 3.1 Gestione utenti (User Management)

#### Requisiti funzionali

- RF-001: Autenticazione mediante email e password.
- RF-002: Logout dal sistema.
- RF-003: Visualizzazione del proprio profilo.
- RF-004: Modifica della propria password.
- RF-005: Creazione di nuovi utenti.
- RF-006: Visualizzazione degli utenti con filtri e paginazione.
- RF-007: Visualizzazione dei dettagli di un utente.
- RF-008: Modifica dei dati di un utente.
- RF-009: Assegnazione e modifica del ruolo.
- RF-010: Disattivazione e riattivazione degli utenti.
- RF-011: Creazione automatica del primo account amministratore alla prima inizializzazione del sistema.

#### Regole di business

- L'email deve essere univoca.
- Ogni utente deve possedere un solo ruolo.
- La registrazione pubblica non è consentita.
- Soltanto gli amministratori possono gestire gli altri utenti.
- Gli utenti disattivati non possono accedere al sistema.
- Un amministratore non può disattivare il proprio account.
- Gli utenti non possono essere eliminati fisicamente.
- L'amministratore iniziale deve essere creato automaticamente soltanto quando la tabella degli utenti è vuota.
- I successivi avvii dell'applicazione non devono modificare le credenziali degli utenti esistenti.

### 3.2 Gestione fornitori (Supplier Management)

#### Requisiti funzionali

- RF-012: Registrazione di nuovi fornitori.
- RF-013: Visualizzazione dei fornitori con paginazione e ordinamento.
- RF-014: Ricerca dei fornitori per ragione sociale, partita IVA e stato di attività.
- RF-015: Visualizzazione dei dettagli di un fornitore.
- RF-016: Modifica dei dati di un fornitore.
- RF-017: Disattivazione e riattivazione dei fornitori.
- RF-018: Consultazione dello storico degli acquisti effettuati presso un fornitore.

#### Regole di business

- La partita IVA deve essere univoca.
- Un nuovo fornitore è attivo per impostazione predefinita.
- Un fornitore inattivo non può essere associato a nuovi acquisti.
- La disattivazione di un fornitore non deve compromettere lo storico degli acquisti.
- Soltanto ADMIN e OPERATOR possono gestire i fornitori.

### 3.3 Gestione acquisti (Purchase Management)

#### Requisiti funzionali

- RF-019: Creazione di un ordine di acquisto.
- RF-020: Aggiunta, modifica e rimozione delle righe di acquisto.
- RF-021: Calcolo automatico dell'importo totale.
- RF-022: Visualizzazione degli ordini con filtri, paginazione e ordinamento.
- RF-023: Visualizzazione dei dettagli di un ordine.
- RF-024: Conferma di un ordine di acquisto.
- RF-025: Annullamento di un ordine di acquisto.
- RF-026: Registrazione della ricezione parziale o completa della merce.
- RF-027: Aggiornamento automatico dello stato dell'ordine e delle disponibilità di magazzino.

#### Stati dell'ordine

- DRAFT: Bozza.
- CONFIRMED: Confermato.
- PARTIALLY_RECEIVED: Merce ricevuta parzialmente.
- RECEIVED: Merce ricevuta completamente.
- CANCELLED: Annullato.

#### Regole di business

- Soltanto ADMIN e OPERATOR possono gestire gli acquisti.
- Il fornitore deve essere attivo alla creazione e alla conferma.
- Un ordine deve contenere almeno una riga per essere confermato.
- La quantità e il prezzo unitario devono essere maggiori di zero.
- Un ordine può essere modificato solamente nello stato DRAFT.
- Un ordine può essere annullato solamente negli stati DRAFT e CONFIRMED.
- La quantità ricevuta non può superare quella ordinata.
- I dispositivi vengono registrati al momento della ricezione.
- Un ordine è completato quando tutte le righe risultano interamente ricevute.
- La registrazione della ricezione deve essere atomica, quindi in caso di errore, tutte le modifiche effettuate durante la stessa operazione devono essere annullate.

### 3.4 Gestione prodotti (Product Management)

#### Requisiti funzionali

- RF-028: Creazione di nuovi prodotti.
- RF-029: Visualizzazione dei prodotti con paginazione e ordinamento.
- RF-030: Ricerca dei prodotti mediante filtri dinamici per nome, SKU, marchio, modello, categoria e stato.
- RF-031: Visualizzazione dei dettagli di un prodotto.
- RF-032: Modifica dei dati di un prodotto.
- RF-033: Disattivazione e riattivazione dei prodotti.
- RF-034: Gestione dei marchi.
- RF-035: Gestione delle categorie.
- RF-036: Gestione delle caratteristiche tecniche dei prodotti.

#### Regole di business

- Ogni prodotto deve avere uno SKU univoco.
- Ogni prodotto deve appartenere a una categoria.
- Ogni prodotto deve essere associato a un marchio.
- Non sono ammessi marchi o categorie duplicati.
- Un prodotto è attivo per impostazione predefinita.
- Un prodotto inattivo non può essere inserito in nuovi ordini.
- La disattivazione di un prodotto deve preservare lo storico.
- Tutti gli utenti autenticati possono consultare il catalogo.
- Soltanto ADMIN e OPERATOR possono creare e modificare prodotti.
- Ogni categoria può definire caratteristiche tecniche specifiche.
- Le caratteristiche tecniche devono essere configurabili dinamicamente.
- Ogni caratteristica deve avere un tipo di dato definito.
- Un prodotto può avere solamente caratteristiche appartenenti alla propria categoria.
- Il valore di ogni caratteristica deve rispettare il tipo di dato previsto.
- Un prodotto non può avere più valori per la stessa caratteristica.

### 3.5 Gestione dispositivi (Device Management)

#### Requisiti funzionali

- RF-037: Registrazione dei dispositivi durante la ricezione della merce.
- RF-038: Visualizzazione dei dispositivi con paginazione e ordinamento.
- RF-039: Ricerca mediante filtri dinamici per numero seriale, prodotto, marchio, categoria, stato e condizione estetica.
- RF-040: Visualizzazione dei dettagli di un dispositivo.
- RF-041: Aggiornamento dello stato operativo.
- RF-042: Assegnazione della condizione estetica.
- RF-043: Consultazione della configurazione hardware attuale.
- RF-044: Consultazione dello storico degli interventi.
- RF-045: Consultazione delle informazioni di provenienza e acquisto.

#### Stati del dispositivo

- PENDING_DIAGNOSIS: In attesa di diagnostica.
- IN_DIAGNOSIS: Diagnostica in corso.
- IN_REPAIR: In riparazione.
- PENDING_TEST: In attesa di test.
- AVAILABLE: Disponibile per la vendita.
- SOLD: Venduto.
- DISMANTLED: Smontato.
- DISPOSED: Smaltito.

#### Condizioni estetiche

- GRADE_A: Ottime condizioni estetiche.
- GRADE_B: Lievi segni di utilizzo.
- GRADE_C: Evidenti segni di utilizzo.
- GRADE_D: Danni estetici importanti.

#### Regole di business

- Ogni dispositivo deve avere un numero seriale univoco.
- Ogni dispositivo deve essere associato a una riga di acquisto.
- Lo stato iniziale deve essere PENDING_DIAGNOSIS.
- Le transizioni di stato devono rispettare il ciclo di vita previsto.
- Un dispositivo può essere venduto solamente nello stato AVAILABLE.
- Un dispositivo diventa disponibile alla vendita solamente dopo aver superato i test di funzionamento.
- Un dispositivo smaltito non può essere riutilizzato.
- Lo storico delle operazioni deve essere conservato.
- Il sistema deve impedire la sovrascrittura accidentale delle modifiche effettuate contemporaneamente da più utenti sullo stesso dispositivo.

### 3.6 Gestione componenti (Component Management)

#### Requisiti funzionali

- RF-046: Registrazione dei componenti acquistati direttamente dai fornitori.
- RF-047: Registrazione dei componenti recuperati dallo smontaggio dei dispositivi.
- RF-048: Visualizzazione dei componenti con paginazione e ordinamento.
- RF-049: Ricerca dei componenti mediante filtri dinamici.
- RF-050: Visualizzazione dei dettagli e della provenienza di un componente.
- RF-051: Verifica dello stato di funzionamento dei componenti.
- RF-052: Installazione di un componente su un dispositivo.
- RF-053: Rimozione di un componente da un dispositivo.
- RF-054: Consultazione dello storico delle installazioni e delle rimozioni.
- RF-055: Registrazione dello smaltimento di un componente.

#### Stati del componente

- PENDING_TEST: In attesa di verifica.
- AVAILABLE: Disponibile in magazzino.
- INSTALLED: Installato su un dispositivo.
- DEFECTIVE: Guasto.
- DISPOSED: Smaltito.

#### Regole di business

- Ogni componente deve essere associato a un prodotto.
- Ogni componente deve essere identificato univocamente.
- Ogni componente deve avere una sola provenienza originale.
- La provenienza originale non può essere modificata durante le successive installazioni.
- Soltanto i componenti disponibili possono essere installati.
- Un componente non può essere installato contemporaneamente su più dispositivi.
- Un componente guasto o smaltito non può essere installato.
- Ogni installazione e rimozione deve essere registrata indicando la data e il tecnico responsabile.
- Le operazioni di installazione e rimozione devono essere atomiche.
- Lo storico delle installazioni deve essere conservato.

### 3.7 Gestione magazzino (Inventory Management)

#### Requisiti funzionali

- RF-056: Visualizzazione delle disponibilità di magazzino.
- RF-057: Consultazione delle quantità suddivise per prodotto e stato operativo.
- RF-058: Ricerca mediante filtri dinamici per prodotto, categoria e marchio.
- RF-059: Configurazione della soglia minima di disponibilità per ciascun prodotto.
- RF-060: Segnalazione dei prodotti sotto la soglia minima.
- RF-061: Consultazione dello storico dei movimenti di magazzino.

#### Regole di business

- Le disponibilità devono essere calcolate dinamicamente.
- Soltanto i dispositivi e i componenti nello stato AVAILABLE devono essere conteggiati come disponibili.
- La soglia minima deve essere maggiore o uguale a zero.
- Un prodotto deve essere segnalato quando la disponibilità è inferiore alla soglia minima.
- Anche i prodotti con disponibilità pari a zero devono essere visualizzati.

### 3.8 Gestione riparazioni (Repair Management)

#### Requisiti funzionali

- RF-062: Creazione di una riparazione associata a un dispositivo.
- RF-063: Assegnazione di un tecnico responsabile.
- RF-064: Registrazione della diagnostica.
- RF-065: Registrazione delle singole operazioni di riparazione.
- RF-066: Registrazione della durata e del costo di manodopera delle singole operazioni.
- RF-067: Associazione delle operazioni alle installazioni e rimozioni dei componenti.
- RF-068: Calcolo automatico della durata e del costo totale della manodopera.
- RF-069: Aggiornamento dello stato della riparazione.
- RF-070: Consultazione dello storico delle riparazioni.
- RF-071: Ricerca delle riparazioni mediante filtri dinamici, paginazione e ordinamento.

#### Stati della riparazione

- PENDING: In attesa.
- IN_PROGRESS: In corso.
- COMPLETED: Completata.
- CANCELLED: Annullata.

#### Regole di business

- Ogni riparazione deve essere associata a un dispositivo.
- Ogni riparazione deve avere un tecnico responsabile.
- Un dispositivo non può avere più riparazioni attive contemporaneamente.
- La durata e il costo delle operazioni non possono essere negativi.
- Le operazioni di installazione e rimozione devono essere associate alla relativa installazione del componente.
- Al completamento della riparazione, il dispositivo deve passare allo stato PENDING_TEST.
- Lo storico delle riparazioni deve essere conservato.

### 3.9 Gestione clienti (Customer Management)

#### Requisiti funzionali

- RF-072: Registrazione di clienti privati.
- RF-073: Registrazione di clienti aziendali.
- RF-074: Visualizzazione dei clienti con paginazione e ordinamento.
- RF-075: Ricerca dei clienti mediante filtri dinamici.
- RF-076: Visualizzazione dei dettagli di un cliente.
- RF-077: Modifica dei dati di un cliente.
- RF-078: Disattivazione e riattivazione dei clienti.
- RF-079: Consultazione dello storico degli acquisti.
- RF-080: Consultazione delle garanzie associate ai dispositivi acquistati.

#### Tipologie di cliente

- IndividualCustomer: Cliente privato.
- BusinessCustomer: Cliente aziendale.

#### Regole di business

- Ogni cliente deve appartenere a una sola tipologia.
- Il codice fiscale deve essere univoco per i clienti privati.
- La partita IVA deve essere univoca per i clienti aziendali.
- Un nuovo cliente è attivo per impostazione predefinita.
- Un cliente inattivo non può effettuare nuovi acquisti.
- La disattivazione non deve compromettere lo storico degli acquisti e delle garanzie.
- Soltanto ADMIN e OPERATOR possono gestire i clienti.

### 3.10 Gestione vendite e resi (Sales Management)

#### Requisiti funzionali

- RF-081: Creazione di un ordine di vendita.
- RF-082: Aggiunta e rimozione dei dispositivi dall'ordine.
- RF-083: Definizione del prezzo di vendita di ogni dispositivo.
- RF-084: Calcolo automatico dell'importo totale.
- RF-085: Conferma e annullamento degli ordini.
- RF-086: Ricerca degli ordini mediante filtri dinamici, paginazione e ordinamento.
- RF-087: Consultazione dei dettagli di un ordine.
- RF-088: Registrazione delle richieste di reso.
- RF-089: Approvazione o rifiuto delle richieste di reso.
- RF-090: Registrazione della ricezione dei dispositivi restituiti.
- RF-091: Registrazione dei rimborsi.
- RF-092: Consultazione dello storico delle vendite e dei resi.

#### Regole di business

- Ogni ordine deve essere associato a un cliente attivo.
- Soltanto i dispositivi disponibili possono essere venduti.
- Ogni riga di vendita deve identificare un singolo dispositivo.
- Il prezzo di vendita deve essere maggiore di zero.
- Il completamento della vendita deve aggiornare lo stato dei dispositivi a SOLD.
- La vendita deve essere un'operazione atomica.
- Lo stesso dispositivo non può essere venduto contemporaneamente a clienti differenti.
- Una riga di vendita può avere più richieste di reso, ma solamente una richiesta attiva alla volta.
- Un dispositivo restituito deve essere nuovamente sottoposto a diagnostica.
- Lo storico delle vendite e dei resi deve essere conservato.

### 3.11 Gestione garanzie (Warranty Management)

#### Requisiti funzionali

- RF-093: Generazione automatica della garanzia al completamento della vendita.
- RF-094: Consultazione dei dettagli della garanzia.
- RF-095: Verifica della validità della garanzia.
- RF-096: Ricerca delle garanzie mediante filtri dinamici, paginazione e ordinamento.
- RF-097: Annullamento della garanzia.
- RF-098: Associazione degli interventi di riparazione alla relativa garanzia.
- RF-099: Consultazione dello storico degli interventi effettuati in garanzia.

#### Stati della garanzia

- ACTIVE: Garanzia attiva.
- EXPIRED: Garanzia scaduta.
- CANCELLED: Garanzia annullata.

#### Regole di business

- Ogni garanzia deve appartenere a una riga di vendita.
- Ogni riga di vendita può avere una sola garanzia.
- La data di scadenza deve essere successiva alla data di inizio.
- Lo stato della garanzia deve essere calcolato dinamicamente.
- Una garanzia annullata o scaduta non può coprire nuovi interventi.
- Una garanzia può coprire più interventi di riparazione.
- La garanzia deve appartenere al dispositivo interessato dalla riparazione.

### 3.12 Report e statistiche (Reporting)

#### Requisiti funzionali

- RF-100: Visualizzazione di una dashboard riepilogativa.
- RF-101: Generazione di report relativi agli acquisti.
- RF-102: Generazione di report relativi alle vendite.
- RF-103: Generazione di report relativi alle disponibilità di magazzino.
- RF-104: Generazione di report relativi alle riparazioni.
- RF-105: Generazione di report relativi hai resi e ai rimborsi.
- RF-106: Generazione di report relativi alle garanzie.
- RF-107: Applicazione di filtri dinamici e temporali ai report compatibili.
- RF-108: Esportazione dei risultati in formato CSV.

#### Regole di business

- I report devono essere generati sulla base dei dati presenti nel sistema.
- I report delle vendite devono considerare solamente gli ordini completati.
- I rimborsi effettuati devono essere considerati nel calcolo delle vendite nette.
- I report di magazzino devono includere anche i prodotti con disponibilità pari a zero.
- L'accesso ai report deve essere limitato in base al ruolo dell'utente.
- I report devono essere esclusivamente in lettura.