-- Primeiro admin. Login: admin@miniloja.com / Admin@12345  (hash BCrypt)
-- TROQUE A SENHA ANTES DE PUBLICAR.
insert into users (name, email, password_hash, role)
values ('Administrador', 'admin@miniloja.com',
        '$2a$10$2n4lM/gSGdUNE1nQt7djfOGhKsfeU9Q8keIreI5cgKUEOtoAW353K',
        'ADMIN');
