-- Clean + Create

-- Sécurité encodage
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;

-- Extension UUID
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Création du schéma avec VARCHAR + CHECK (pas d'ENUM natif)

CREATE TABLE utilisateur (
                             id uuid PRIMARY KEY,
                             nom_utilisateur varchar(50) NOT NULL,
                             email varchar(255) NOT NULL UNIQUE,
                             mot_de_passe_hash text NOT NULL,
                             cree_le timestamptz NOT NULL DEFAULT now(),
                             maj_le timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE projet (
                        id uuid PRIMARY KEY,
                        admin_id uuid NOT NULL REFERENCES utilisateur(id) ON DELETE RESTRICT,
                        nom varchar(140) NOT NULL,
                        description text,
                        debute_le timestamptz,
                        cree_le timestamptz NOT NULL DEFAULT now(),
                        maj_le timestamptz NOT NULL DEFAULT now(),
                        CONSTRAINT uq_projet_admin_nom UNIQUE (admin_id, nom)
);

CREATE TABLE tache (
                       id uuid PRIMARY KEY,
                       projet_id uuid NOT NULL REFERENCES projet(id) ON DELETE CASCADE,
                       titre varchar(140) NOT NULL,
                       description text,
                       priorite varchar(10) NOT NULL CHECK (priorite IN ('basse','moyenne','haute')),
                       statut varchar(32) NOT NULL CHECK (statut IN ('a_faire','en_cours','termine')),
                       echeance_le timestamptz,
                       cree_le timestamptz NOT NULL DEFAULT now(),
                       maj_le timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_tache_projet_statut ON tache(projet_id, statut);

CREATE TABLE participation (
                               utilisateur_id uuid NOT NULL REFERENCES utilisateur(id) ON DELETE CASCADE,
                               projet_id uuid NOT NULL REFERENCES projet(id) ON DELETE CASCADE,
                               role varchar(32) NOT NULL CHECK (role IN ('administrateur','membre','observateur')),
                               rejoint_le timestamptz NOT NULL DEFAULT now(),
                               PRIMARY KEY (utilisateur_id, projet_id)
);

CREATE TABLE invitation (
                            id uuid PRIMARY KEY,
                            projet_id uuid NOT NULL REFERENCES projet(id) ON DELETE CASCADE,
                            email varchar(255) NOT NULL,
                            statut varchar(20) NOT NULL CHECK (statut IN ('envoyee','acceptee','refusee','expiree')),
                            envoye_le timestamptz NOT NULL DEFAULT now(),
                            repondu_le timestamptz
);

CREATE TABLE historique_de_tache (
                                     id bigserial PRIMARY KEY,
                                     tache_id uuid NOT NULL REFERENCES tache(id) ON DELETE CASCADE,
                                     auteur_id uuid REFERENCES utilisateur(id) ON DELETE SET NULL,
                                     type_changement varchar(30) NOT NULL CHECK (type_changement IN ('creation','modification','statut','priorite','assignation','commentaire')),
                                     ancienne_valeur text,
                                     nouvelle_valeur text,
                                     cree_le timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_hist_tache_cree ON historique_de_tache(tache_id, cree_le DESC);

CREATE TABLE tache_assignee (
                                tache_id uuid NOT NULL REFERENCES tache(id) ON DELETE CASCADE,
                                utilisateur_id uuid NOT NULL REFERENCES utilisateur(id) ON DELETE CASCADE,
                                assigne_le timestamptz NOT NULL DEFAULT now(),
                                PRIMARY KEY (tache_id, utilisateur_id)
);

-- Echantillon de données

-- Utilisateurs
INSERT INTO utilisateur (id, nom_utilisateur, email, mot_de_passe_hash) VALUES
  ('11111111-1111-1111-1111-111111111111', 'hugo', 'grogrowotoiddi-7273@yopmail.com', '$2y$10$dqq0UYv8aHZ5L21Jt/2Fg.inpVREBOzSnSyaLXELImWiUxhIgnfYu'), -- MDP : test
  ('22222222-2222-2222-2222-222222222222', 'matis', 'trunniduxeffeu-3977@yopmail.com','$2y$10$.SJkAL5Df9p34duxH.VwFeIOC.nk1dPm6ijZa0hkMisDHkjnykdAy'), -- MDP : motdepasse
  ('33333333-3333-3333-3333-333333333333', 'enzo', 'xusattoddautte-6564@yopmail.com', '$2y$10$xBJSP.zgolp41iPSqIkuxOOHpn0xnDDXkAhGzyrjiQnmbhVK6RXSK'); -- MDP : jesuisenzo

-- Projets
INSERT INTO projet (id, admin_id, nom, description, debute_le) VALUES
  ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', '11111111-1111-1111-1111-111111111111', 'PMT',     'Plateforme de gestion de projet', now() - interval '10 days'),
  ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', '22222222-2222-2222-2222-222222222222', 'Feuille de route', 'Plan produit T4', now() - interval '7 days');

-- Participations
INSERT INTO participation (utilisateur_id, projet_id, role) VALUES
  ('11111111-1111-1111-1111-111111111111', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'administrateur'),
  ('22222222-2222-2222-2222-222222222222', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'membre'),
  ('33333333-3333-3333-3333-333333333333', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'observateur'),
  ('22222222-2222-2222-2222-222222222222', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'administrateur'),
  ('33333333-3333-3333-3333-333333333333', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'membre');

-- Tâches
INSERT INTO tache (id, projet_id, titre, description, priorite, statut, echeance_le) VALUES
  ('c1c1c1c1-c1c1-4c1c-c1c1-c1c1c1c1c1c1', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Initialiser dépôt', 'Créer le dépôt GitHub et activer les protections', 'haute',   'a_faire', now() + interval '3 days'),
  ('d2d2d2d2-d2d2-4d2d-d2d2-d2d2d2d2d2d2', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Schéma BD',         'Concevoir MLD et SQL PostgreSQL',                'moyenne', 'en_cours', now() + interval '1 day'),
  ('e3e3e3e3-e3e3-4e3e-e3e3-e3e3e3e3e3e3', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'UI tableau de bord','Angular : vue par statuts et filtres',           'basse',   'a_faire', now() + interval '5 days'),
  ('f4f4f4f4-f4f4-4f4f-f4f4-f4f4f4f4f4f4', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'API Tâches',        'Spring Boot : CRUD et pagination',               'haute',   'en_cours', now() + interval '2 days'),
  ('a5a5a5a5-a5a5-4a5a-a5a5-a5a5a5a5a5a5', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'CI/CD',             'Pipeline build/test/push des images',            'haute',   'termine',  now() - interval '1 day');

-- Multi‑assignation
INSERT INTO tache_assignee (tache_id, utilisateur_id) VALUES
  ('c1c1c1c1-c1c1-4c1c-c1c1-c1c1c1c1c1c1', '11111111-1111-1111-1111-111111111111'),
  ('d2d2d2d2-d2d2-4d2d-d2d2-d2d2d2d2d2d2', '11111111-1111-1111-1111-111111111111'),
  ('d2d2d2d2-d2d2-4d2d-d2d2-d2d2d2d2d2d2', '22222222-2222-2222-2222-222222222222'),
  ('f4f4f4f4-f4f4-4f4f-f4f4-f4f4f4f4f4f4', '33333333-3333-3333-3333-333333333333');

-- Invitations
INSERT INTO invitation (id, projet_id, email, statut, envoye_le) VALUES
  ('99999999-9999-4999-9999-999999999999', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'putarimeudi-1709@yopmail.com', 'envoyee', now()),
  ('88888888-8888-4888-8888-888888888888', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'vimeprotreivo-5884@yopmail.com', 'acceptee', now() - interval '1 day');

-- Historique de tâche
INSERT INTO historique_de_tache (tache_id, auteur_id, type_changement, ancienne_valeur, nouvelle_valeur) VALUES
  ('c1c1c1c1-c1c1-4c1c-c1c1-c1c1c1c1c1c1', '11111111-1111-1111-1111-111111111111', 'creation',    NULL,          'tâche créée'),
  ('d2d2d2d2-d2d2-4d2d-d2d2-d2d2d2d2d2d2', '11111111-1111-1111-1111-111111111111', 'statut',      'a_faire',     'en_cours'),
  ('d2d2d2d2-d2d2-4d2d-d2d2-d2d2d2d2d2d2', '22222222-2222-2222-2222-222222222222', 'assignation', 'hugo',        'hugo,matis'),
  ('a5a5a5a5-a5a5-4a5a-a5a5-a5a5a5a5a5a5', '11111111-1111-1111-1111-111111111111', 'statut',      'en_cours',    'termine');
