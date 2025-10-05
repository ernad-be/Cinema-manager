CREATE TABLE Genre (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    shortName TEXT
);
CREATE TABLE Distributor (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL
);
CREATE TABLE Director (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    surname TEXT NOT NULL
);
CREATE TABLE Movie (
    id INTEGER PRIMARY KEY,
    title TEXT NOT NULL,
    duration INTEGER NOT NULL,
    releaseYear INTEGER NOT NULL,
    genreId INTEGER,
    distributorId INTEGER,
    directorId INTEGER,
    posterFileName TEXT,
    FOREIGN KEY (genreId) REFERENCES Genre(id) ON DELETE SET NULL,
    FOREIGN KEY (distributorId) REFERENCES Distributor(id) ON DELETE SET NULL,
    FOREIGN KEY (directorId) REFERENCES Director(id) ON DELETE SET NULL
);
CREATE TABLE Hall (
	id INTEGER NOT NULL,
	name TEXT NOT NULL,
	capacity INTEGER NOT NULL,
	CONSTRAINT Hall_PK PRIMARY KEY (id)
);
CREATE TABLE Screening (
	id INTEGER NOT NULL,
	date_time TEXT NOT NULL,
	movie_id INTEGER,
	hall_id INTEGER,
	CONSTRAINT Screening_PK PRIMARY KEY (id),
	CONSTRAINT Screening_Hall_FK FOREIGN KEY (hall_id) REFERENCES Hall(id),
	CONSTRAINT Screening_Movie_FK FOREIGN KEY (movie_id) REFERENCES Movie(id)
);
CREATE TABLE Actor (
	id INTEGER NOT NULL,
	name TEXT,
	surname TEXT,
	birthDate TEXT,
	CONSTRAINT Actor_PK PRIMARY KEY (id)
);
CREATE TABLE MovieActor (
    movieID INTEGER,
    actorID INTEGER,
    PRIMARY KEY (movieID, actorID),
    FOREIGN KEY (movieID) REFERENCES Movie(id) ON DELETE CASCADE,
    FOREIGN KEY (actorID) REFERENCES Actor(id) ON DELETE CASCADE
);
CREATE TABLE Employee (
    id INTEGER PRIMARY KEY,
    name TEXT,
    surname TEXT,
    position TEXT
);
CREATE TABLE Customer (
    id INTEGER PRIMARY KEY,
    name TEXT,
    surname TEXT,
    phoneNumber TEXT
);
CREATE TABLE Reservation (
    id INTEGER PRIMARY KEY,
    date_time TEXT,
    status TEXT,
    employeeId INTEGER,
    customerId INTEGER,
    FOREIGN KEY (employeeId) REFERENCES Employee(id),
    FOREIGN KEY (customerId) REFERENCES Customer(id)
);
CREATE TABLE Ticket (
    seatNum TEXT NOT NULL,
    screeningId INTEGER NOT NULL,
    price REAL NOT NULL,
    employeeId INTEGER,
    reservationId INTEGER,
    PRIMARY KEY (screeningId, seatNum),
    FOREIGN KEY (screeningId) REFERENCES Screening(id)
        ON DELETE CASCADE,
    FOREIGN KEY (employeeId) REFERENCES Employee(id),
    FOREIGN KEY (reservationId) REFERENCES Reservation(id)
);
