-- Migration number: 0001 	 2026-12-11T14:51:22.334Z

-- Таблица пользователей
CREATE TABLE IF NOT EXISTS users (
    userID TEXT PRIMARY KEY NOT NULL,
    email TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    display_name TEXT NOT NULL,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL
);

-- Таблица refresh-токенов и пользовательских сессий
CREATE TABLE IF NOT EXISTS refresh_tokens (
    refreshtokenID TEXT PRIMARY KEY NOT NULL,
    userid TEXT NOT NULL,
    token_hash TEXT NOT NULL UNIQUE,
    tokenfamilyid TEXT NOT NULL,
    device_label TEXT,
    expires_at TEXT NOT NULL,
    created_at TEXT NOT NULL,
    last_used_at TEXT,
    revoked_at TEXT,

    FOREIGN KEY (userid) REFERENCES users(userID)
        ON DELETE CASCADE
);

-- Справочник видов растений
CREATE TABLE IF NOT EXISTS plant_species (
    plantspeciesID TEXT PRIMARY KEY NOT NULL,
    source TEXT NOT NULL,
    external_id TEXT NOT NULL,
    scientific_name TEXT NOT NULL,
    common_name TEXT,
    description TEXT,
    light TEXT,
    watering TEXT,
    temperature TEXT,
    fetched_at TEXT,

    UNIQUE (source, external_id)
);

-- Коллекция растений пользователей
CREATE TABLE IF NOT EXISTS plants (
    plantID TEXT PRIMARY KEY NOT NULL,
    userid TEXT NOT NULL,
    speciesid TEXT,
    name TEXT NOT NULL,
    notes TEXT,
    photo_key TEXT,
    added_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    deleted_at TEXT,
    version INTEGER NOT NULL DEFAULT 1 CHECK (version >= 1),

    FOREIGN KEY (userid) REFERENCES users(userID)
        ON DELETE CASCADE,

    FOREIGN KEY (speciesid) REFERENCES plant_species(plantspeciesID)
        ON DELETE SET NULL
);

-- Расписание ухода за растениями
CREATE TABLE IF NOT EXISTS care_schedules (
    carescheduleID TEXT PRIMARY KEY NOT NULL,
    plantid TEXT NOT NULL UNIQUE,
    watering_interval_days INTEGER
        CHECK (watering_interval_days IS NULL OR watering_interval_days > 0),
    fertilizing_interval_days INTEGER
        CHECK (fertilizing_interval_days IS NULL OR fertilizing_interval_days > 0),
    next_watering_at TEXT,
    next_fertilizing_at TEXT,
    enabled INTEGER NOT NULL DEFAULT 1 CHECK (enabled IN (0, 1)),
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1 CHECK (version >= 1),

    FOREIGN KEY (plantid) REFERENCES plants(plantID)
        ON DELETE CASCADE
);

-- История ухода за растениями
CREATE TABLE IF NOT EXISTS care_records (
    carerecordID TEXT PRIMARY KEY NOT NULL,
    plantid TEXT NOT NULL,
    type TEXT NOT NULL,
    occurred_at TEXT NOT NULL,
    note TEXT,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    deleted_at TEXT,
    version INTEGER NOT NULL DEFAULT 1 CHECK (version >= 1),

    FOREIGN KEY (plantid) REFERENCES plants(plantID)
        ON DELETE CASCADE
);

-- Индексы для ускорения поиска
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_userid
    ON refresh_tokens(userid);

CREATE INDEX IF NOT EXISTS idx_plants_userid
    ON plants(userid);

CREATE INDEX IF NOT EXISTS idx_care_records_plantid
    ON care_records(plantid);

CREATE INDEX IF NOT EXISTS idx_care_records_occurred_at
    ON care_records(occurred_at);