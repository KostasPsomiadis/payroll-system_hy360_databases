CREATE DATABASE IF NOT EXISTS hy360_payroll_2025;
USE hy360_payroll_2025;


CREATE TABLE TMHMA (
    did INT NOT NULL AUTO_INCREMENT,
    Onoma VARCHAR(100) NOT NULL,
    PRIMARY KEY (did)
);

CREATE TABLE YPALLHLOS (
    eid INT NOT NULL,
    Onoma VARCHAR(50) NOT NULL,
    Epwnymo VARCHAR(50) NOT NULL,
    Dieythynsh_katoikias VARCHAR(100),
    Thlefwno VARCHAR(15),
    IBAN VARCHAR(34),
    Onoma_Trapezas VARCHAR(50),
    Hmeromhnia_Enarkshs DATE NOT NULL,
    Oikogeneiakh_Katastash BOOLEAN DEFAULT FALSE,
    Kathgoria_proswpikoy ENUM('ADMIN', 'TEACHING') NOT NULL, 
    employment_type ENUM('PERMANENT', 'CONTRACT') NOT NULL, 
    did INT NOT NULL,
    PRIMARY KEY (eid),
    FOREIGN KEY (did) REFERENCES TMHMA(did) ON UPDATE CASCADE
);

CREATE TABLE MONIMOS_YPALLHLOS (
    eid INT NOT NULL,
    PRIMARY KEY (eid),
    FOREIGN KEY (eid) REFERENCES YPALLHLOS(eid) ON DELETE CASCADE
);

CREATE TABLE SYMBASIOYXOS (
    eid INT NOT NULL,
    PRIMARY KEY (eid),
    FOREIGN KEY (eid) REFERENCES YPALLHLOS(eid) ON DELETE CASCADE
);

CREATE TABLE PAIDI (
    eid INT NOT NULL,
    cid INT NOT NULL,
    Hmeromhnia_Gennhshs DATE NOT NULL,
    PRIMARY KEY (eid, cid),
    FOREIGN KEY (eid) REFERENCES YPALLHLOS(eid) ON DELETE CASCADE
);

CREATE TABLE SYMBASH (
    symb_id INT NOT NULL AUTO_INCREMENT,
    Hmeromhnia_Enarkshs_symbashs DATE NOT NULL,
    Hmeromhnia_Lhkshs_symbashs DATE NOT NULL,
    Misthos FLOAT NOT NULL,
    eid INT NOT NULL,
    PRIMARY KEY (symb_id),
    FOREIGN KEY (eid) REFERENCES SYMBASIOYXOS(eid) ON DELETE CASCADE,
    CONSTRAINT chk_dates CHECK (Hmeromhnia_Lhkshs_symbashs > Hmeromhnia_Enarkshs_symbashs)
); 

CREATE TABLE PLHRWMH (
    payid INT NOT NULL AUTO_INCREMENT,
    Hmeromhnia_Plhrwmhs DATE NOT NULL,
    Poso FLOAT NOT NULL,
    eid INT NOT NULL,
    PRIMARY KEY (payid),
    FOREIGN KEY (eid) REFERENCES YPALLHLOS(eid) ON DELETE CASCADE
);