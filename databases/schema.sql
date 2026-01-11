CREATE TABLE IF NOT EXISTS Users
(
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    username varchar(100) UNIQUE,
    password varchar(500),
    salt     varchar(100)
);

CREATE TABLE IF NOT EXISTS Packs
(
    id      INTEGER PRIMARY KEY AUTOINCREMENT,
    name    varchar(100),
    userId int REFERENCES Users (id)
);

Create TABLE IF NOT EXISTS PackTypes
(
    id   INTEGER PRIMARY KEY AUTOINCREMENT,
    name varchar(100) UNIQUE
);

CREATE TABLE IF NOT EXISTS PackPackType
(
    packId     int REFERENCES Packs (id),
    packTypeId int REFERENCES PackTypes (id)
);

CREATE TABLE IF NOT EXISTS Cards
(
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    front      varchar,
    frontType int,
    back       varchar,
    backType  int,
    lPoint    int,
    packId    int REFERENCES Packs (id)
);

CREATE TABLE IF NOT EXISTS Choices
(
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    choiceText varchar,
    isCorrect  boolean,
    cardId     int REFERENCES Cards (id)
);

CREATE TABLE IF NOT EXISTS Media
(
    UUID        varchar PRIMARY KEY,
    extension   varchar,
    cardId      int REFERENCES Cards (id)
    );