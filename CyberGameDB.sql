*--Các câu lệnh tạo các bảng với các ràng buộc 
Create database QLCyberGameDB
go
use QLCyberGameDB
go

--Tạo dữ liệu bảng CyberGameDB 
Create table CyberGameDB
(
  MaCG varchar(10) primary key, 
  TenCG nvarchar(50) unique,
) 
   
--Tạo dữ liệu bảng NhânViên
Create table NhanVien
( 
  MaNV varchar(10) primary key, 
  TenNv nvarchar(50), 
  NgaySinh date,
  GioiTinh nvarchar(10), 
  SoDienThoai varchar(15), 
  ChucVu nvarchar(30), 
)

--Tạo dữ liệu bảng Khách Hàng 
Create table KhachHang
( 
  MaKH varchar(10) primary key,
  TenKH nvarchar(50), 
  NgaySinh date,
  GioiTinh nvarchar(10),
  SoDienThoai varchar(15) 
)

--Tạo dữ liệu bảng Khu Vực 
Create table KhuVuc
( 
   MaKV varchar(10) primary key,
   TenKV nvarchar(50) unique, 
   LoaiKV nvarchar(30),
   GiaTien int
)

--Tạo dữ liệu bảng Máy Tính 
Create table MayTinh 
( 
  Constraint FK_MayTinh_KhuVuc
  Foreign key (MaKV) references KhuVuc(MaKV),

  MaMT varchar(10) primary key, 
  TenMT nvarchar(50), 
  CauHinh nvarchar(100), 
  TrangThai nvarchar(30),
  MaKV varchar(10)
)

--Tạo dữ liệu bảng Gói Cước 
Create table GioiCuoc 
( 
  MaGC varchar(10) primary key, 
  TenGC nvarchar(50), 
  ThoiGian int,
  GiaTien int
)
DROP TABLE GOICUOC
--Tạo dữ liệu bảng Phiên Chơi 
Create table PhienChoi 
(
  MaPC varchar(10) primary key, 
  MaKH varchar(10), 
  MaMT varchar(10), 
  MaNV varchar(10), 
  ThoiGianBatDau datetime,
  ThoiGianKetThuc datetime,
  TongTien int, 

  Constraint Fk_PhienChoi_KhachHang
  Foreign key (MaKH) references KhachHang(MaKH), 

  Constraint Fk_PhienChoi_MayTinh
  Foreign key (MaMT) references MayTinh(MaMT), 

  Constraint Fk_PhienChoi_NhanVien
  Foreign key (MaNV) references NhanVien(MaNV)
) 

--Tạo dữ liệu bảng Dịch Vụ 
Create table DichVu
(
  MaDV varchar(10) primary key, 
  TenDV nvarchar(50), 
  DonGia int, 
  DonViTinh nvarchar(20)
)

--Tạo dữ liệu bảng Hoá Đơn 
Create table HoaDon 
( 
 MaHD varchar(10) primary key, 
 MaPC varchar(10), 
 MaDV varchar(10), 
 NgapLap datetime,
 TongTien int, 
 PhuongThucTT nvarchar(30),

 Constraint Fk_HoaDon_PhienChoi
 Foreign key (MaPC) references PhienChoi(MaPC),
 
 Constraint Fk_HoaDon_DichVu
 Foreign key (MaDV) references DichVu(MaDV)
) 

**--Viết Câu lệnh nhập dữ liệu vào các bảng
Select * From CyberGameDB 
insert into CyberGameDB values 
('CG01', N'CyberGameDB 01'), 
('CG02', N'CyberGameDB 02'), 
('CG03', N'CyberGameDB 03'), 
('CG04', N'CyberGameDB 04'),
('CG05', N'CyberGameDB 05');


Select * From NhanVien 
insert into NhanVien values 
('NV01', N'Phạm Diệu Linh', '2006 - 12 - 11', N'Nữ', '0949600455', N'Quản Lý'), 
('NV02', N'Bùi Mai Phương', '2006 - 10 - 24', N'Nữ', '0972170565', N'Thu ngân'), 
('NV03', N'Nguyễn Gia Đức Anh', '2006 - 05 - 03', N'Nam', '0869314822', N'Nhân viên'), 
('NV04', N'Phùng Thị Hoài Thanh', '2006 - 12 - 23', N'Nữ', '0388224370', N'Nhân viên'), 
('NV05', N'Cao Thị Ánh Quỳnh', '2006 - 10 - 22', N'Nữ', '0388224370', N'Kỹ thuật'); 

Select * From KhachHang
insert into KhachHang Values
('KH01', N'Nguyễn Thuỳ Linh', '2007 - 03 - 15', N'Nữ', '0949600456'), 
('KH02', N'Nguyễn Huyền Trang', '2008 - 07 - 22', N'Nữ', '0949600488'), 
('KH03', N'Nguyễn Kiều Trang', '2009 - 07 - 23', N'Nữ', '0949600466'), 
('KH04', N'Phạm Quang Khánh', '2006 - 10 - 10', N'Nam', '0949600388'), 
('KH05', N'Triệu Khác Nguyên', '2005 - 12 -20', N'Nam', '0795197740');

Select * From KhuVuc
insert into KhuVuc values 
('KV01', N'Khu vực thường', N'Thường', 8000),
('KV02', N'Khu vực VIP', N'VIP', 12000),
('KV03', N'Khu vực Gaming', N'Gaming', 15000),
('KV04', N'Khu vực cấu hình cao', N'Cao cấp', 18000),
('KV05', N'Khu vực yên tĩnh', N'Thường', 10000);

Select * From MayTinh 
insert into MayTinh values 
('MT01', N'Máy tính 01', N'Core i3, Ram 8GB', N'Đang sử dụng', 'KV01'), 
('MT02', N'Máy tính 02', N'Core i5, Ram 16GB', N'Đang sử dụng', 'KV02'), 
('MT03', N'Máy tính 03', N'Core i7, Ram 16GB', N'Đang sử dụng', 'KV03'), 
('MT04', N'Máy Tính 04', N'Core i7, Ram 32GB', N'Bảo trì', 'KV04'), 
('MT05', N'Máy tính 05', N'Core i5, Ram 8GB', N'Đang sử dụng', 'KV05'); 

Select * From PhienChoi 
insert into PhienChoi values 
('PC01', 'KH01', 'MT01', 'NV02', '2026-12-15 08:00', '2026-12-15 10:00', 16000),
('PC02', 'KH02', 'MT02', 'NV02', '2026-12-15 09:00', '2026-12-15 12:00', 36000),
('PC03', 'KH03', 'MT03', 'NV03', '2026-12-15 13:00', '2026-12-15 15:00', 30000),
('PC04', 'KH04', 'MT05', 'NV04', '2026-12-15 14:00', '2026-12-15 16:00', 20000),
('PC05', 'KH05', 'MT03', 'NV01', '2026-12-15 15:00', '2026-12-15 17:00', 30000);

Select * From DichVu 
insert into DichVu values 
('DV01', N'Mì tôm', 10000, N'Gói'), 
('DV02', N'Nước Ngọt', 12000, N'Lon'), 
('DV03', N'Xúc Xích', 15000, N'Cây'), 
('DV04', N'Bánh Mỳ', 20000, N'Cái'), 
('DV05', N'Nước suối', 8000, N'Chai'), 
('DV06', N'Trà sữa', 25000, N'Ly'), 
('DV07', N'Cà phê', 18000, N'Ly'),
('DV08', N'Khăn lạnh', 300, N'Cái'), 
('DV09', N'Bim bim', 10000, N'Gói'), 
('DV10', N'Bánh ngot', 15000, N'Cái'); 

Select * From HoaDon 
insert into HoaDon values 
('HD01', 'PC01', 'DV01', '2026-12-15', 26000, N'Tiền mặt'),
('HD02', 'PC02', 'DV02', '2026-12-15', 48000, N'Chuyển khoản'),
('HD03', 'PC03', 'DV03', '2026-12-15', 45000, N'Tiền mặt'),
('HD04', 'PC04', 'DV04', '2026-12-15', 40000, N'Chuyển khoản'),
('HD05', 'PC05', 'DV05', '2026-12-15', 38000, N'Tiền mặt');

