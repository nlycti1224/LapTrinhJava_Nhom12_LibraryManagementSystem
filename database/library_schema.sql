-- =====================================================================
-- HỆ THỐNG QUẢN LÝ THƯ VIỆN (LibraryDB) - SCHEMA (8 BẢNG)
-- Chạy trên Microsoft SQL Server (SSMS / sqlcmd)
-- =====================================================================

IF DB_ID(N'LibraryDB') IS NULL
    CREATE DATABASE LibraryDB;
GO

USE LibraryDB;
GO

-- Xóa bảng cũ theo thứ tự ngược khóa ngoại để có thể bấm F5 chạy lại nhiều lần
IF OBJECT_ID(N'dbo.Fines', N'U') IS NOT NULL DROP TABLE dbo.Fines;
IF OBJECT_ID(N'dbo.BorrowDetails', N'U') IS NOT NULL DROP TABLE dbo.BorrowDetails;
IF OBJECT_ID(N'dbo.BorrowRecords', N'U') IS NOT NULL DROP TABLE dbo.BorrowRecords;
IF OBJECT_ID(N'dbo.Books', N'U') IS NOT NULL DROP TABLE dbo.Books;
IF OBJECT_ID(N'dbo.Readers', N'U') IS NOT NULL DROP TABLE dbo.Readers;
IF OBJECT_ID(N'dbo.Authors', N'U') IS NOT NULL DROP TABLE dbo.Authors;
IF OBJECT_ID(N'dbo.Categories', N'U') IS NOT NULL DROP TABLE dbo.Categories;
IF OBJECT_ID(N'dbo.Users', N'U') IS NOT NULL DROP TABLE dbo.Users;
GO

-- 1. Bảng Tài khoản nhân viên / thủ thư
CREATE TABLE Users (
    UserID   INT IDENTITY(1,1) PRIMARY KEY,
    Username NVARCHAR(50)  NOT NULL UNIQUE,
    Password NVARCHAR(100) NOT NULL,
    FullName NVARCHAR(100) NOT NULL,
    Role     NVARCHAR(30)  NOT NULL DEFAULT N'Thủ thư'
        CHECK (Role IN (N'Admin', N'Thủ thư'))
);
GO

-- 2. Bảng Thể loại sách
CREATE TABLE Categories (
    CategoryID   INT IDENTITY(1,1) PRIMARY KEY,
    CategoryName NVARCHAR(100) NOT NULL UNIQUE,
    Description  NVARCHAR(255) NULL
);
GO

-- 3. Bảng Tác giả
CREATE TABLE Authors (
    AuthorID    INT IDENTITY(1,1) PRIMARY KEY,
    AuthorName  NVARCHAR(120) NOT NULL,
    Nationality NVARCHAR(80)  NULL,
    Biography   NVARCHAR(500) NULL
);
GO

-- 4. Bảng Sách
CREATE TABLE Books (
    BookID       INT IDENTITY(1,1) PRIMARY KEY,
    BookCode     NVARCHAR(20)  NOT NULL UNIQUE,
    Title        NVARCHAR(200) NOT NULL,
    CategoryID   INT NOT NULL,
    AuthorID     INT NOT NULL,
    Publisher    NVARCHAR(120) NULL,
    PublishYear  INT           NULL CHECK (PublishYear >= 1900 AND PublishYear <= 2100),
    TotalQty     INT           NOT NULL DEFAULT 1 CHECK (TotalQty >= 0),
    AvailableQty INT           NOT NULL DEFAULT 1 CHECK (AvailableQty >= 0),
    Location     NVARCHAR(50)  NULL,
    Status       NVARCHAR(30)  NOT NULL DEFAULT N'Còn sách'
        CHECK (Status IN (N'Còn sách', N'Hết sách', N'Ngừng lưu hành')),
    CONSTRAINT FK_Books_Categories FOREIGN KEY (CategoryID) REFERENCES Categories(CategoryID),
    CONSTRAINT FK_Books_Authors    FOREIGN KEY (AuthorID)   REFERENCES Authors(AuthorID),
    CONSTRAINT CK_Books_Qty        CHECK (AvailableQty <= TotalQty)
);
GO

-- 5. Bảng Độc giả & Thẻ thư viện
CREATE TABLE Readers (
    ReaderID   INT IDENTITY(1,1) PRIMARY KEY,
    CardCode   NVARCHAR(20)  NOT NULL UNIQUE,
    FullName   NVARCHAR(120) NOT NULL,
    Gender     NVARCHAR(10)  NOT NULL DEFAULT N'Nam'
        CHECK (Gender IN (N'Nam', N'Nữ', N'Khác')),
    Phone      NVARCHAR(15)  NULL,
    Email      NVARCHAR(120) NULL,
    Address    NVARCHAR(255) NULL,
    CardStatus NVARCHAR(30)  NOT NULL DEFAULT N'Hoạt động'
        CHECK (CardStatus IN (N'Hoạt động', N'Đã khóa', N'Hết hạn')),
    CreatedAt  DATETIME      NOT NULL DEFAULT GETDATE()
);
GO

-- 6. Bảng Phiếu mượn sách
CREATE TABLE BorrowRecords (
    BorrowID   INT IDENTITY(1,1) PRIMARY KEY,
    ReaderID   INT          NOT NULL,
    UserID     INT          NOT NULL,
    BorrowDate DATE         NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    DueDate    DATE         NOT NULL,
    ReturnDate DATE         NULL,
    Status     NVARCHAR(30) NOT NULL DEFAULT N'Đang mượn'
        CHECK (Status IN (N'Đang mượn', N'Đã trả', N'Quá hạn')),
    Note       NVARCHAR(255) NULL,
    CONSTRAINT FK_BorrowRecords_Readers FOREIGN KEY (ReaderID) REFERENCES Readers(ReaderID),
    CONSTRAINT FK_BorrowRecords_Users   FOREIGN KEY (UserID)   REFERENCES Users(UserID),
    CONSTRAINT CK_BorrowRecords_Dates   CHECK (DueDate >= BorrowDate)
);
GO

-- 7. Bảng Chi tiết phiếu mượn
CREATE TABLE BorrowDetails (
    DetailID         INT IDENTITY(1,1) PRIMARY KEY,
    BorrowID         INT          NOT NULL,
    BookID           INT          NOT NULL,
    Quantity         INT          NOT NULL DEFAULT 1 CHECK (Quantity > 0),
    ReturnStatus     NVARCHAR(30) NOT NULL DEFAULT N'Chưa trả'
        CHECK (ReturnStatus IN (N'Chưa trả', N'Đã trả', N'Mất/Hỏng')),
    ActualReturnDate DATE         NULL,
    CONSTRAINT FK_BorrowDetails_BorrowRecords FOREIGN KEY (BorrowID) REFERENCES BorrowRecords(BorrowID) ON DELETE CASCADE,
    CONSTRAINT FK_BorrowDetails_Books         FOREIGN KEY (BookID)   REFERENCES Books(BookID)
);
GO

-- 8. Bảng Phí phạt quá hạn / hư hỏng
CREATE TABLE Fines (
    FineID      INT IDENTITY(1,1) PRIMARY KEY,
    BorrowID    INT            NOT NULL,
    ReaderID    INT            NOT NULL,
    OverdueDays INT            NOT NULL DEFAULT 0 CHECK (OverdueDays >= 0),
    FineAmount  DECIMAL(12, 0) NOT NULL DEFAULT 0 CHECK (FineAmount >= 0),
    Reason      NVARCHAR(255)  NOT NULL,
    PaidStatus  NVARCHAR(30)   NOT NULL DEFAULT N'Chưa đóng'
        CHECK (PaidStatus IN (N'Chưa đóng', N'Đã đóng')),
    PaidAt      DATETIME       NULL,
    CONSTRAINT FK_Fines_BorrowRecords FOREIGN KEY (BorrowID) REFERENCES BorrowRecords(BorrowID),
    CONSTRAINT FK_Fines_Readers       FOREIGN KEY (ReaderID) REFERENCES Readers(ReaderID)
);
GO
