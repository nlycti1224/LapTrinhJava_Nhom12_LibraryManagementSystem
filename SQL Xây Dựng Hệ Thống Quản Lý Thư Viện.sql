*--Viết các câu lệnh tạo các bảng với các ràng buộc
Create database QLThuVien 
go 
use QLThuVien
go 

--Tạo dữ liệu bảng Thư Viện 
Create table ThuVien
(
  MaTV varchar(10) primary key, 
  TenTV nvarchar(50) unique, 
) 

--Tạo dữ liệu bảng NhanVien 
Create table NhanVien
( 
  MaNV varchar(10) primary key, 
  TenNV nvarchar(50) not null, 
  NgaySinh date, 
  GioiTinh nvarchar(10), 
  SDT varchar(15) unique, 
  ChucVu nvarchar(50),
) 

--Tạo dữ liệu bảng Theloai 
Create table TheLoai 
(
  MaTL varchar(10) primary key, 
  TenTL nvarchar(50) unique, 
) 

--Tạo dữ liệu bảng TacGia 
Create table TacGia 
( 
  MaTG varchar(10) primary key, 
  TenTG nvarchar(50) not null,
  NgaySinh date, 
  QueQuan nvarchar(100),
) 

--Tạo dữ liệu bảng DocGia
Create table DocGia 
( 
  MaDG varchar(10) primary key, 
  TenDG nvarchar(50) not null, 
  NgaySinh date, 
  GioiTinh nvarchar(10), 
  SDT varchar(15) unique, 
  DiaChi nvarchar(100), 
)

--Tạo dữ liệu bảng Sach 
Create table Sach 
(
  MaSach varchar(10) primary key,
  TenSach nvarchar(100) not null, 
  MaTL varchar(10), 
  MaTG varchar(10), 
  NhaXuatBan nvarchar(100), 
  NamXuatBan int, 
  SoLuong int, 
  GiaTien decimal(12,2),
  Foreign key (MaTL) references TheLoai(MaTL), 
  Foreign key (MaTG) references TacGia(MaTG),
) 

--Tạo dữ liệu bảng PhieuMuon
Create table PhieuMuon
( 
  MaPM varchar(10) primary key, 
  MaDG varchar(10),
  MaNV varchar(10), 
  NgayMuon date, 
  HanTra date, 
  TrangThai nvarchar(30), 
  foreign key (MaDG) references DocGia(MaDG), 
  Foreign key (MaNV) references NhanVien(MaNV), 
)
 
--Tạo dữ liệu bảng ChiTietPhieuMuon 
Create table ChiTietPhieuMuon 
(
  MaCTPM varchar(10) primary key, 
  MaPM varchar(10), 
  MaSach varchar(10), 
  SoLuong int,
  NgayTra date, 
  TrangThai nvarchar(30), 
  Foreign key (MaPM) references PhieuMuon(MaPM),
  Foreign key (MaSach) references Sach(MaSach),
)

--Tạo dữ liệu bảng PhieuPhat
Create table PhieuPhat 
(
  MaPP varchar(10) primary key, 
  MaCTPM varchar(10), 
  NgayPhat date,
  LyDo nvarchar(100), 
  SoTien decimal(12,2), 
  TrangThai nvarchar(30), 
  Foreign key (MaCTPM) references ChiTietPhieuMuon(MaCTPM), 
) 

**--Viết câu lệnh nhập dữ liệu vào các bảng 
Select * From ThuVien
insert into ThuVien values
('TV01', N'Trung Tâm Văn Hoá Và Thư Viện Hà Nội'); 

Select * From NhanVien 
insert into NhanVien values
('NV01', N'Phạm Diệu Linh', '2006 - 12 - 11', N'Nữ','0949600455', N'Quản Lý'), 
('NV02', N'Bùi Mai Phương', '2006 - 10 - 24', N'Nữ', '0972170565', N'Thủ Thư'), 
('NV03', N'Phùng Thị Hoài Thanh', '2006 - 12 - 23', N'Nữ', '0378722555', N'Nhân Viên'), 
('NV04', N'Nguyễn Gia Đức Anh', '2006 - 05 - 03', N'Nam', '0869314822', N'Nhân Viên'); 

Select * From TheLoai 
insert into TheLoai values 
('TL01', N'Văn học'),
('TL02', N'Khoa học'),
('TL03', N'Lịch sử'),
('TL04', N'Công nghệ'),
('TL05', N'Kinh tế'),
('TL06', N'Tâm lý học'),
('TL07', N'Thiếu nhi'),
('TL08', N'Giáo dục'); 

Select * From TacGia 
insert into TacGia values 
('TG01', N'Nguyễn Nhật Ánh', '1955-05-07', N'Quảng Nam'),
('TG02', N'Nam Cao', '1917-10-29', N'Hà Nam'),
('TG03', N'Tô Hoài', '1920-09-27', N'Hà Nội'),
('TG04', N'Ngô Tất Tố', '1894-06-19', N'Bắc Ninh'),
('TG05', N'Xuân Diệu', '1916-02-02', N'Bình Định'),
('TG06', N'Tố Hữu', '1920-10-04', N'Thừa Thiên Huế'),
('TG07', N'Vũ Trọng Phụng', '1912-10-20', N'Hà Nội'),
('TG08', N'Nguyễn Du', '1765-01-03', N'Hà Tĩnh'),
('TG09', N'Đặng Thai Mai', '1902-12-25', N'Nghệ An'),
('TG10', N'Phạm Văn Đồng', '1906-03-01', N'Quảng Ngãi'); 

Select * From DocGia 
insert into DocGia values 
('DG01', N'Nguyễn Minh Anh', '2005-03-12', N'Nữ', '0795197740', N'Đống Đa, Hà Nội'),
('DG02', N'Trần Quốc Bảo', '2004-07-20', N'Nam', '0795197744', N'Ba Đình, Hà Nội'),
('DG03', N'Lê Thu Hà', '2006-01-15', N'Nữ', '0834281035', N'Cầu Giấy, Hà Nội'),
('DG04', N'Phạm Đức Long', '2003-11-08', N'Nam', '0795197755', N'Hai Bà Trưng, Hà Nội'),
('DG05', N'Hoàng Ngọc Mai', '2005-09-25', N'Nữ', '09817055588', N'Thanh Xuân, Hà Nội'),
('DG06', N'Vũ Thành Nam', '2004-05-17', N'Nam', '09496007755', N'Hoàng Mai, Hà Nội'),
('DG07', N'Đỗ Phương Linh', '2006-12-11', N'Nữ', '03278845090', N'Long Biên, Hà Nội'),
('DG08', N'Bùi Anh Tuấn', '2003-02-28', N'Nam', '0988888888', N'Tây Hồ, Hà Nội'),
('DG09', N'Nguyễn Khánh Vy', '2005-06-19', N'Nữ', '0999999999', N'Nam Từ Liêm, Hà Nội'),
('DG10', N'Đặng Hoàng Sơn', '2004-10-30', N'Nam', '0901234567', N'Hoàn Kiếm, Hà Nội');

Select * From Sach 
insert into Sach values 
('S01', N'Mắt Biếc', 'TL01', 'TG01', N'Trẻ', 2018, 10, 85000),
('S02', N'Tôi Thấy Hoa Vàng Trên Cỏ Xanh', 'TL01', 'TG01', N'Trẻ', 2015, 12, 110000),
('S03', N'Dế Mèn Phiêu Lưu Ký', 'TL07', 'TG03', N'Kim Đồng', 2020, 15, 65000),
('S04', N'Chí Phèo', 'TL01', 'TG02', N'Văn học', 2019, 8, 55000),
('S05', N'Tắt Đèn', 'TL01', 'TG04', N'Văn học', 2021, 10, 75000),
('S06', N'Truyện Kiều', 'TL01', 'TG08', N'Văn học', 2022, 12, 90000),
('S07', N'Nhật Ký Trong Tù', 'TL01', 'TG06', N'Văn học', 2020, 7, 60000),
('S08', N'Số Đỏ', 'TL01', 'TG07', N'Văn học', 2019, 9, 80000),
('S09', N'Văn Học Việt Nam', 'TL01', 'TG09', N'Giáo dục', 2021, 6, 95000),
('S10', N'Tuổi Thơ Dữ Dội', 'TL07', 'TG03', N'Kim Đồng', 2020, 11, 120000),
('S11', N'Những Nguyên Lý Khoa Học', 'TL02', 'TG10', N'Giáo dục', 2022, 5, 130000),
('S12', N'Khám Phá Thế Giới', 'TL02', 'TG09', N'Kim Đồng', 2021, 8, 100000),
('S13', N'Lịch Sử Việt Nam', 'TL03', 'TG10', N'Giáo dục', 2020, 10, 150000),
('S14', N'Đại Cương Lịch Sử', 'TL03', 'TG09', N'Giáo dục', 2019, 6, 125000),
('S15', N'Tin Học Cơ Bản', 'TL04', 'TG10', N'Giáo dục', 2023, 12, 95000),
('S16', N'Lập Trình Java', 'TL04', 'TG09', N'Giáo dục', 2024, 10, 160000),
('S17', N'Kinh Tế Học Cơ Bản', 'TL05', 'TG10', N'Lao động', 2022, 7, 140000),
('S18', N'Tâm Lý Học Đại Cương', 'TL06', 'TG09', N'Giáo dục', 2021, 9, 115000),
('S19', N'Kỹ Năng Sống', 'TL06', 'TG05', N'Trẻ', 2020, 8, 75000),
('S20', N'Truyện Thiếu Nhi Việt Nam', 'TL07', 'TG01', N'Kim Đồng', 2022, 15, 70000); 

Select * From PhieuMuon 
insert into PhieuMuon values 
('PM01', 'DG01', 'NV01', '2026-12-01', '2026-12-15', N'Đang mượn'),
('PM02', 'DG02', 'NV02', '2026-12-02', '2026-12-16', N'Đã trả'),
('PM03', 'DG03', 'NV01', '2026-12-03', '2026-12-17', N'Đang mượn'),
('PM04', 'DG04', 'NV03', '2026-12-04', '2026-12-18', N'Đã trả'),
('PM05', 'DG05', 'NV04', '2026-12-05', '2026-12-19', N'Đang mượn'),
('PM06', 'DG06', 'NV02', '2026-12-06', '2026-12-20', N'Đã trả'),
('PM07', 'DG07', 'NV03', '2026-12-07', '2026-12-21', N'Đang mượn'),
('PM08', 'DG08', 'NV04', '2026-12-08', '2026-12-22', N'Đã trả'),
('PM09', 'DG09', 'NV01', '2026-12-09', '2026-12-23', N'Đang mượn'),
('PM10', 'DG10', 'NV02', '2026-12-10', '2026-12-24', N'Đã trả'); 

Select * From ChiTietPhieuMuon 
insert into ChiTietPhieuMuon values
('CT01', 'PM01', 'S01', 1, NULL, N'Đang mượn'),
('CT02', 'PM01', 'S03', 1, NULL, N'Đang mượn'),
('CT03', 'PM02', 'S02', 1, '2026-12-10', N'Đã trả'),
('CT04', 'PM02', 'S04', 1, '2026-12-11', N'Đã trả'),
('CT05', 'PM03', 'S05', 1, NULL, N'Đang mượn'),
('CT06', 'PM03', 'S06', 1, NULL, N'Đang mượn'),
('CT07', 'PM04', 'S07', 1, '2026-12-12', N'Đã trả'),
('CT08', 'PM04', 'S08', 1, '2026-12-13', N'Đã trả'),
('CT09', 'PM05', 'S09', 1, NULL, N'Đang mượn'),
('CT10', 'PM05', 'S10', 1, NULL, N'Đang mượn'),
('CT11', 'PM06', 'S11', 1, '2026-12-14', N'Đã trả'),
('CT12', 'PM06', 'S12', 1, '2026-12-15', N'Đã trả'),
('CT13', 'PM07', 'S13', 1, NULL, N'Đang mượn'),
('CT14', 'PM07', 'S14', 1, NULL, N'Đang mượn'),
('CT15', 'PM08', 'S15', 1, '2026-12-16', N'Đã trả'),
('CT16', 'PM08', 'S16', 1, '2026-12-17', N'Đã trả'),
('CT17', 'PM09', 'S17', 1, NULL, N'Đang mượn'),
('CT18', 'PM09', 'S18', 1, NULL, N'Đang mượn'),
('CT19', 'PM10', 'S19', 1, '2026-12-18', N'Đã trả'),
('CT20', 'PM10', 'S20', 1, '2026-12-19', N'Đã trả'); 

Select * From PhieuPhat 
insert into PhieuPhat values
('PP01', 'CT03', '2026-12-12', N'Trả sách muộn', 20000, N'Đã nộp'),
('PP02', 'CT07', '2026-12-14', N'Trả sách muộn', 30000, N'Chưa nộp'),
('PP03', 'CT11', '2026-12-16', N'Làm hỏng sách', 50000, N'Đã nộp'),
('PP04', 'CT15', '2026-12-18', N'Mất sách', 150000, N'Chưa nộp'),
('PP05', 'CT19', '2026-12-20', N'Trả sách muộn', 20000, N'Đã nộp'); 
