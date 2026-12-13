-- Migration number: 0002 	 2026-12-11T15:52:10.612Z

-- Firebase Authentication теперь управляет авторизацией.
-- Удаляем старую таблицу собственных refresh-токенов.

DROP TABLE IF EXISTS refresh_tokens;

-- Удаляем больше не используемое хранение хешей паролей.

ALTER TABLE users DROP COLUMN password_hash;