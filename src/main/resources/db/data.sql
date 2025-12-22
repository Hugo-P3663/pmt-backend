-- Echantillon de données

-- Utilisateurs
INSERT INTO utilisateur (id, nom_utilisateur, email, mot_de_passe_hash) VALUES
                                                                            ('11111111-1111-1111-1111-111111111111', 'hugo', 'grogrowotoiddi-7273@yopmail.com', '$2a$12$5F0g4/spFNWLO5zMFkE/0ucDCE6aRyfHoWqfmn6JRosqbSlx8PU9O'), -- MDP : jesuishugo
                                                                            ('22222222-2222-2222-2222-222222222222', 'matis', 'trunniduxeffeu-3977@yopmail.com','$2y$10$.SJkAL5Df9p34duxH.VwFeIOC.nk1dPm6ijZa0hkMisDHkjnykdAy'), -- MDP : motdepasse
                                                                            ('33333333-3333-3333-3333-333333333333', 'enzo', 'xusattoddautte-6564@yopmail.com', '$2y$10$xBJSP.zgolp41iPSqIkuxOOHpn0xnDDXkAhGzyrjiQnmbhVK6RXSK') ON CONFLICT DO NOTHING; -- MDP : jesuisenzo

-- Projets
INSERT INTO projet (id, admin_id, nom, description, debute_le) VALUES
                                                                   ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', '11111111-1111-1111-1111-111111111111', 'PMT',     'Plateforme de gestion de projet', now() - interval '10 days'),
                                                                   ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', '22222222-2222-2222-2222-222222222222', 'Feuille de route', 'Plan produit T4', now() - interval '7 days') ON CONFLICT DO NOTHING;

-- Participations
INSERT INTO participation (utilisateur_id, projet_id, role) VALUES
                                                                ('11111111-1111-1111-1111-111111111111', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'administrateur'),
                                                                ('22222222-2222-2222-2222-222222222222', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'membre'),
                                                                ('33333333-3333-3333-3333-333333333333', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'observateur'),
                                                                ('22222222-2222-2222-2222-222222222222', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'administrateur'),
                                                                ('33333333-3333-3333-3333-333333333333', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'membre') ON CONFLICT DO NOTHING;

-- Tâches
INSERT INTO tache (id, projet_id, titre, description, priorite, statut, echeance_le) VALUES
                                                                                         ('c1c1c1c1-c1c1-4c1c-c1c1-c1c1c1c1c1c1', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Initialiser dépôt', 'Créer le dépôt GitHub et activer les protections', 'haute',   'a_faire', now() + interval '3 days'),
                                                                                         ('d2d2d2d2-d2d2-4d2d-d2d2-d2d2d2d2d2d2', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Schéma BD',         'Concevoir MLD et SQL PostgreSQL',                'moyenne', 'en_cours', now() + interval '1 day'),
                                                                                         ('e3e3e3e3-e3e3-4e3e-e3e3-e3e3e3e3e3e3', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'UI tableau de bord','Angular : vue par statuts et filtres',           'basse',   'a_faire', now() + interval '5 days'),
                                                                                         ('f4f4f4f4-f4f4-4f4f-f4f4-f4f4f4f4f4f4', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'API Tâches',        'Spring Boot : CRUD et pagination',               'haute',   'en_cours', now() + interval '2 days'),
                                                                                         ('a5a5a5a5-a5a5-4a5a-a5a5-a5a5a5a5a5a5', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'CI/CD',             'Pipeline build/test/push des images',            'haute',   'termine',  now() - interval '1 day') ON CONFLICT DO NOTHING;

-- Multi‑assignation
INSERT INTO tache_assignee (tache_id, utilisateur_id) VALUES
                                                          ('c1c1c1c1-c1c1-4c1c-c1c1-c1c1c1c1c1c1', '11111111-1111-1111-1111-111111111111'),
                                                          ('d2d2d2d2-d2d2-4d2d-d2d2-d2d2d2d2d2d2', '11111111-1111-1111-1111-111111111111'),
                                                          ('d2d2d2d2-d2d2-4d2d-d2d2-d2d2d2d2d2d2', '22222222-2222-2222-2222-222222222222'),
                                                          ('f4f4f4f4-f4f4-4f4f-f4f4-f4f4f4f4f4f4', '33333333-3333-3333-3333-333333333333') ON CONFLICT DO NOTHING;

-- Invitations
INSERT INTO invitation (id, projet_id, email, statut, envoye_le) VALUES
                                                                     ('99999999-9999-4999-9999-999999999999', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'putarimeudi-1709@yopmail.com', 'envoyee', now()),
                                                                     ('88888888-8888-4888-8888-888888888888', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'vimeprotreivo-5884@yopmail.com', 'acceptee', now() - interval '1 day') ON CONFLICT DO NOTHING;

-- Historique de tâche
INSERT INTO historique_de_tache (tache_id, auteur_id, type_changement, ancienne_valeur, nouvelle_valeur) VALUES
                                                                                                             ('c1c1c1c1-c1c1-4c1c-c1c1-c1c1c1c1c1c1', '11111111-1111-1111-1111-111111111111', 'creation',    NULL,          'tâche créée'),
                                                                                                             ('d2d2d2d2-d2d2-4d2d-d2d2-d2d2d2d2d2d2', '11111111-1111-1111-1111-111111111111', 'statut',      'a_faire',     'en_cours'),
                                                                                                             ('d2d2d2d2-d2d2-4d2d-d2d2-d2d2d2d2d2d2', '22222222-2222-2222-2222-222222222222', 'assignation', 'hugo',        'hugo,matis'),
                                                                                                             ('a5a5a5a5-a5a5-4a5a-a5a5-a5a5a5a5a5a5', '11111111-1111-1111-1111-111111111111', 'statut',      'en_cours',    'termine') ON CONFLICT DO NOTHING;