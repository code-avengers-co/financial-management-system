INSERT INTO public.users (name, email, hash_password, role, active)
VALUES ('Administrador', 'admin@teste.com', '{argon2}$argon2id$v=19$m=16384,t=2,p=1$8x7HRD/8EZ4aeaBpuDO/SQ$tinKNwNE4gMU8PYVZqSOUzRQ1Hk6scJtrlFNgAQbI2E', 'ADMIN', true),
       ('Usuário Teste', 'usuario@teste.com', '{argon2}$argon2id$v=19$m=16384,t=2,p=1$cOUBb1bXvu0vE+WcXXLt8A$v+3u0BNO1WC8xVooMYwPJmG6aBakege4Y3jxAcbBG6s', 'USER', true) ON CONFLICT (email) DO
UPDATE SET hash_password = EXCLUDED.hash_password;
