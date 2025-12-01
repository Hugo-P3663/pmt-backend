-- Clean + Create (DEV)

-- Sécurité encodage
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;

-- Extension UUID
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 1) Nettoyage complet (ordre respecte les dépendances)
DO $$
BEGIN
  IF to_regclass('public.tache_assignee') IS NOT NULL THEN
    EXECUTE 'DROP TABLE public.tache_assignee CASCADE';
END IF;
  IF to_regclass('public.historique_de_tache') IS NOT NULL THEN
    EXECUTE 'DROP TABLE public.historique_de_tache CASCADE';
END IF;
  IF to_regclass('public.invitation') IS NOT NULL THEN
    EXECUTE 'DROP TABLE public.invitation CASCADE';
END IF;
  IF to_regclass('public.participation') IS NOT NULL THEN
    EXECUTE 'DROP TABLE public.participation CASCADE';
END IF;
  IF to_regclass('public.tache') IS NOT NULL THEN
    EXECUTE 'DROP TABLE public.tache CASCADE';
END IF;
  IF to_regclass('public.projet') IS NOT NULL THEN
    EXECUTE 'DROP TABLE public.projet CASCADE';
END IF;
  IF to_regclass('public.utilisateur') IS NOT NULL THEN
    EXECUTE 'DROP TABLE public.utilisateur CASCADE';
END IF;
END$$;

-- 1.b) Supprimer d'anciens types ENUM inutiles s'ils existent (DEV)
DO $$
BEGIN
  IF EXISTS (SELECT 1 FROM pg_type WHERE typname = 'statut_tache') THEN
    EXECUTE 'DROP TYPE statut_tache';
END IF;
  IF EXISTS (SELECT 1 FROM pg_type WHERE typname = 'type_role') THEN
    EXECUTE 'DROP TYPE type_role';
END IF;
END$$;

-- 2) Création du schéma avec VARCHAR + CHECK (pas d'ENUM natif)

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