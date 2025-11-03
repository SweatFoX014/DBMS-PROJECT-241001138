CREATE DATABASE HotelManagement;
USE HotelManagement;

CREATE TABLE Guests (
    GuestID INT PRIMARY KEY,
    FirstName VARCHAR(50),
    LastName VARCHAR(50),
    Email VARCHAR(100),
    PhoneNumber VARCHAR(15)
);
desc Guests;

CREATE TABLE Rooms (
    RoomNumber INT PRIMARY KEY,
    RoomType VARCHAR(50),
    Price DECIMAL(10, 2),
    Capacity INT,
    Status VARCHAR(20)
);
desc Rooms;
CREATE TABLE Services (
    ServiceID INT PRIMARY KEY,
    ServiceName VARCHAR(100),
    Price DECIMAL(10, 2)
);
ALTER TABLE Guests ADD COLUMN Passwd VARCHAR(50);
CREATE TABLE Bookings (
    BookingID INT PRIMARY KEY,
    GuestID INT,
    RoomNumber INT,
    CheckInDate DATE,
    CheckOutDate DATE,
    RoomTotalCost DECIMAL(10, 2),
    ServiceTotalCost DECIMAL(10, 2),
    GrandTotal DECIMAL(10, 2),
    FOREIGN KEY (GuestID) REFERENCES Guests(GuestID),
    FOREIGN KEY (RoomNumber) REFERENCES Rooms(RoomNumber)
);
INSERT INTO Rooms (RoomNumber, RoomType, Price, Capacity, Status)
VALUES
(201, 'Mini', 1000.00, 20, 'Available'),
(202, 'Regular', 2000.00, 30, 'Available'),
(203, 'Deluxe', 3500.00, 15, 'Available'),
(204, 'Executive', 5000.00, 15, 'Available'),
(205, 'Presidential', 10000.00, 9, 'Available');
UPDATE Rooms
SET Capacity = 20
WHERE RoomNumber = 201;
UPDATE Rooms
SET Capacity = 20
WHERE RoomNumber = 202;
UPDATE Rooms
SET Capacity = 30
WHERE RoomNumber = 203;
UPDATE Rooms
SET Capacity = 15
WHERE RoomNumber = 204;
UPDATE Rooms
SET Capacity = 15
WHERE RoomNumber = 205;
UPDATE Rooms SET Status='Available' WHERE RoomType='Mini' LIMIT 20;

UPDATE Rooms SET Status='Available' WHERE RoomType='Regular' LIMIT 20;

UPDATE Rooms SET Status='Available' WHERE RoomType='Deluxe' LIMIT 20;

UPDATE Rooms SET Status='Available' WHERE RoomType='Executive' LIMIT 20;

UPDATE Rooms SET Status='Available' WHERE RoomType='Presidential' LIMIT 20;

