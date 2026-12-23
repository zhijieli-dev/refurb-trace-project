# RefurbTrace

RefurbTrace è un'applicazione web full-stack dedicata alla gestione
del processo di ricondizionamento dei dispositivi elettronici e alla
tracciabilità dei componenti hardware.

Questo progetto personale nasce per mettere in pratica le conoscenze
acquisite durante il mio percorso di studio dello sviluppo backend
con Java, dell'ecosistema Spring, dei database relazionali e di Docker.

Per l'accesso al database utilizzerò principalmente **Spring Data JPA**,
affiancato da **MyBatis** e **JDBC** per alcune funzionalità specifiche.

Mi occuperò personalmente dello sviluppo del backend, della progettazione
del database e della configurazione Docker, mentre il frontend sarà
sviluppato quasi interamente tramite OpenAI Codex.

Il progetto è in continua evoluzione e verrà progressivamente arricchito
con nuove funzionalità e tecnologie, man mano che acquisirò nuove
competenze.

## Descrizione del progetto

RefurbTrace ha lo scopo di gestire il ciclo di vita dei dispositivi
elettronici ricondizionati, consentendo di monitorare le operazioni
di diagnostica, riparazione, sostituzione e riutilizzo dei componenti 
hardware.

Ad esempio, un SSD recuperato da un computer guasto potrà essere
registrato in magazzino e successivamente installato su un altro
dispositivo, mantenendo lo storico completo delle operazioni effettuate.

## Funzionalità previste

- Autenticazione e gestione dei ruoli
- Gestione dei clienti e dei fornitori
- Gestione dei dispositivi elettronici
- Gestione dei componenti hardware
- Gestione del magazzino
- Tracciabilità dei componenti
- Gestione degli interventi di diagnostica e riparazione
- Storico degli interventi
- Gestione degli ordini e delle garanzie
- Importazione ed esportazione dei dati
- Report e statistiche

## Tecnologie previste

| Categoria | Tecnologie |
|---|---|
| Linguaggio | Java 21 |
| Backend | Spring Boot, Spring MVC, Spring Security |
| Persistenza | Spring Data JPA, Hibernate, MyBatis, JDBC |
| Database | MySQL |
| Migrazione del database | Flyway |
| Frontend | Vue.js 3, Vite, Axios |
| Testing | JUnit 5, Mockito, Testcontainers |
| Containerizzazione | Docker, Docker Compose |
| Web Server | Nginx |
| Build Tool | Maven |

## Architettura

Il progetto adotterà un'architettura monolitica modulare, con
separazione tra frontend e backend e comunicazione tramite API REST.

L'intera applicazione sarà containerizzata tramite Docker e gestita
attraverso Docker Compose, con tre container principali.

- **Frontend** — Vue.js e Nginx
- **Backend** — Java e Spring Boot
- **Database** — MySQL

L'obiettivo è consentire l'avvio dell'intero ambiente applicativo
attraverso un unico comando Docker Compose.

## Struttura del progetto

- `backend/` — Applicazione Spring Boot
- `frontend/` — Applicazione Vue.js
- `docs/` — Documentazione tecnica e diagrammi

## Stato del progetto

Attualmente in fase iniziale di progettazione e sviluppo.