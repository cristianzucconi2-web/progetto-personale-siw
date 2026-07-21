-- 1. Autori
INSERT INTO autore (id, nome, cognome, biografia) VALUES (nextval('autore_seq'), 'Mario', 'Rossi', 'Esperto Java con oltre 10 anni di esperienza nello sviluppo enterprise.');
INSERT INTO autore (id, nome, cognome, biografia) VALUES (nextval('autore_seq'), 'Giulia', 'Verdi', 'Designer UX/UI focalizzata su interfacce mobili e web accessibili.');
INSERT INTO autore (id, nome, cognome, biografia) VALUES (nextval('autore_seq'), 'Luca', 'Bianchi', 'Digital Marketer specializzato in campagne SEO e advertising sui social.');
INSERT INTO autore (id, nome, cognome, biografia) VALUES (nextval('autore_seq'), 'Anna', 'Neri', 'Sviluppatrice Frontend amante di React, Vue e delle animazioni CSS.');

-- 2. Categorie
INSERT INTO categoria (id, nome, descrizione) VALUES (nextval('categoria_seq'), 'Programmazione', 'Corsi sullo sviluppo software backend, frontend e mobile.');
INSERT INTO categoria (id, nome, descrizione) VALUES (nextval('categoria_seq'), 'Design', 'Grafica, UX/UI design, prototipazione e web design.');
INSERT INTO categoria (id, nome, descrizione) VALUES (nextval('categoria_seq'), 'Marketing', 'Strategie di crescita, SEO, social media marketing ed e-commerce.');

-- 3. Piattaforme
INSERT INTO piattaforma (id, nome, url_sito, descrizione) VALUES (nextval('piattaforma_seq'), 'Udemy', 'https://www.udemy.com', 'Piattaforma globale di apprendimento online.');
INSERT INTO piattaforma (id, nome, url_sito, descrizione) VALUES (nextval('piattaforma_seq'), 'Coursera', 'https://www.coursera.org', 'Corsi universitari certificati online.');

-- 4. Utente Admin e Utenti di Prova
INSERT INTO users (id, name, surname, email) VALUES (nextval('users_seq'), 'Admin', 'CourseHub', 'admin@coursehub.it');
INSERT INTO credentials (id, username, password, role, user_id) VALUES (nextval('credentials_seq'), 'admin', '$2a$10$lQpf/73orx5T3TBzbu.xNOXFgODGsR4wc39vTGc6Hbt8cdQVza.Pq', 'ADMIN', currval('users_seq'));
INSERT INTO users (id, name, surname, email) VALUES (nextval('users_seq'), 'Mario', 'Gialli', 'mario.gialli@email.com');
INSERT INTO credentials (id, username, password, role, user_id) VALUES (nextval('credentials_seq'), 'mario', '$2a$10$lQpf/73orx5T3TBzbu.xNOXFgODGsR4wc39vTGc6Hbt8cdQVza.Pq', 'DEFAULT', currval('users_seq'));
INSERT INTO users (id, name, surname, email) VALUES (nextval('users_seq'), 'Clara', 'Neri', 'clara.neri@email.com');
INSERT INTO credentials (id, username, password, role, user_id) VALUES (nextval('credentials_seq'), 'clara', '$2a$10$lQpf/73orx5T3TBzbu.xNOXFgODGsR4wc39vTGc6Hbt8cdQVza.Pq', 'DEFAULT', currval('users_seq'));

-- 5. Corsi
INSERT INTO corso (id, titolo, descrizione, durata, prezzo, url_corso, autore_id, piattaforma_id) VALUES (nextval('corso_seq'), 'Java Base', 'Impara le basi di Java, programmazione orientata agli oggetti e costrutti fondamentali.', 20, 49.99, 'http://java.com', (SELECT id FROM autore WHERE cognome = 'Rossi' LIMIT 1), (SELECT id FROM piattaforma WHERE nome = 'Udemy' LIMIT 1));
INSERT INTO corso (id, titolo, descrizione, durata, prezzo, url_corso, autore_id, piattaforma_id) VALUES (nextval('corso_seq'), 'Spring Boot Pro', 'Sviluppo backend moderno con Spring Boot, Spring Security e database relazionali.', 45, 99.99, 'http://spring.io', (SELECT id FROM autore WHERE cognome = 'Rossi' LIMIT 1), (SELECT id FROM piattaforma WHERE nome = 'Udemy' LIMIT 1));
INSERT INTO corso (id, titolo, descrizione, durata, prezzo, url_corso, autore_id, piattaforma_id) VALUES (nextval('corso_seq'), 'Figma Masterclass', 'Diventa un professionista della prototipazione di interfacce web e mobile con Figma.', 30, 29.99, 'http://figma.com', (SELECT id FROM autore WHERE cognome = 'Verdi' LIMIT 1), (SELECT id FROM piattaforma WHERE nome = 'Coursera' LIMIT 1));
INSERT INTO corso (id, titolo, descrizione, durata, prezzo, url_corso, autore_id, piattaforma_id) VALUES (nextval('corso_seq'), 'React & Next.js Completo', 'Sviluppo frontend moderno SPA e SSR con React 18, Next.js e Tailwind CSS.', 50, 79.99, 'https://react.dev', (SELECT id FROM autore WHERE cognome = 'Neri' LIMIT 1), (SELECT id FROM piattaforma WHERE nome = 'Udemy' LIMIT 1));
INSERT INTO corso (id, titolo, descrizione, durata, prezzo, url_corso, autore_id, piattaforma_id) VALUES (nextval('corso_seq'), 'SEO & Web Marketing', 'Ottimizza il tuo posizionamento sui motori di ricerca e lancia campagne pubblicitarie.', 15, 19.99, 'https://seo.org', (SELECT id FROM autore WHERE cognome = 'Bianchi' LIMIT 1), (SELECT id FROM piattaforma WHERE nome = 'Coursera' LIMIT 1));
INSERT INTO corso (id, titolo, descrizione, durata, prezzo, url_corso, autore_id, piattaforma_id) VALUES (nextval('corso_seq'), 'Node.js & Express', 'Costruisci API RESTful veloci e scalabili con Node.js ed Express.', 35, 59.99, 'https://nodejs.org', (SELECT id FROM autore WHERE cognome = 'Rossi' LIMIT 1), (SELECT id FROM piattaforma WHERE nome = 'Udemy' LIMIT 1));

-- 6. Associazione Corsi-Categorie (Tabella Join Many-to-Many)
INSERT INTO corso_categorie (corsi_id, categorie_id) VALUES ((SELECT id FROM corso WHERE titolo = 'Java Base' LIMIT 1), (SELECT id FROM categoria WHERE nome = 'Programmazione' LIMIT 1));
INSERT INTO corso_categorie (corsi_id, categorie_id) VALUES ((SELECT id FROM corso WHERE titolo = 'Spring Boot Pro' LIMIT 1), (SELECT id FROM categoria WHERE nome = 'Programmazione' LIMIT 1));
INSERT INTO corso_categorie (corsi_id, categorie_id) VALUES ((SELECT id FROM corso WHERE titolo = 'Figma Masterclass' LIMIT 1), (SELECT id FROM categoria WHERE nome = 'Design' LIMIT 1));
INSERT INTO corso_categorie (corsi_id, categorie_id) VALUES ((SELECT id FROM corso WHERE titolo = 'React & Next.js Completo' LIMIT 1), (SELECT id FROM categoria WHERE nome = 'Programmazione' LIMIT 1));
INSERT INTO corso_categorie (corsi_id, categorie_id) VALUES ((SELECT id FROM corso WHERE titolo = 'React & Next.js Completo' LIMIT 1), (SELECT id FROM categoria WHERE nome = 'Design' LIMIT 1));
INSERT INTO corso_categorie (corsi_id, categorie_id) VALUES ((SELECT id FROM corso WHERE titolo = 'SEO & Web Marketing' LIMIT 1), (SELECT id FROM categoria WHERE nome = 'Marketing' LIMIT 1));
INSERT INTO corso_categorie (corsi_id, categorie_id) VALUES ((SELECT id FROM corso WHERE titolo = 'Node.js & Express' LIMIT 1), (SELECT id FROM categoria WHERE nome = 'Programmazione' LIMIT 1));

-- 7. Commenti e Recensioni Iniziali
INSERT INTO commento (id, commento, voto, data_pubblicazione, utente_id, corso_id) VALUES (nextval('commento_seq'), 'Corso fantastico, spiegazioni chiarissime ed esempi pratici molto utili!', 5, '2026-05-10', (SELECT id FROM users WHERE email = 'mario.gialli@email.com' LIMIT 1), (SELECT id FROM corso WHERE titolo = 'Java Base' LIMIT 1));
INSERT INTO commento (id, commento, voto, data_pubblicazione, utente_id, corso_id) VALUES (nextval('commento_seq'), 'Il corso è buono ma avrei preferito approfondire di più la gestione dei database.', 3, '2026-06-15', (SELECT id FROM users WHERE email = 'clara.neri@email.com' LIMIT 1), (SELECT id FROM corso WHERE titolo = 'Java Base' LIMIT 1));
INSERT INTO commento (id, commento, voto, data_pubblicazione, utente_id, corso_id) VALUES (nextval('commento_seq'), 'Un must-have per chiunque voglia lavorare come sviluppatore Java enterprise.', 5, '2026-07-01', (SELECT id FROM users WHERE email = 'mario.gialli@email.com' LIMIT 1), (SELECT id FROM corso WHERE titolo = 'Spring Boot Pro' LIMIT 1));