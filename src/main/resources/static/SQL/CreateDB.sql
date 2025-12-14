CREATE DATABASE IF NOT EXISTS BookStoreDB142
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE BookStoreDB142;

CREATE TABLE Category142 (
                          CategoryID INT AUTO_INCREMENT PRIMARY KEY COMMENT '图书类别编号',
                          CategoryName VARCHAR(50) NOT NULL COMMENT '类别名称',
                          Remark VARCHAR(200) NULL COMMENT '类别描述'
) COMMENT='图书类别表';

CREATE TABLE Publisher142 (
                           PublisherID INT AUTO_INCREMENT PRIMARY KEY COMMENT '出版社编号',
                           PublisherName VARCHAR(100) NOT NULL COMMENT '出版社名称',
                           Address VARCHAR(200) NULL COMMENT '地址',
                           Phone VARCHAR(20) NULL COMMENT '联系方式'
) COMMENT='出版社表';

CREATE TABLE Book142 (
                      BookID INT AUTO_INCREMENT PRIMARY KEY COMMENT '图书编号',
                      BookName VARCHAR(100) NOT NULL COMMENT '图书名称',
                      CategoryID INT NOT NULL COMMENT '分类ID',
                      PublisherID INT NOT NULL COMMENT '出版社ID',
                      Author VARCHAR(100) NULL COMMENT '作者',
                      Price DECIMAL(10,2) NOT NULL COMMENT '单价',
                      TotalQuantity INT DEFAULT 0 COMMENT '图书总库存(触发器维护)',
                      FOREIGN KEY (CategoryID) REFERENCES Category142(CategoryID),
                      FOREIGN KEY (PublisherID) REFERENCES Publisher142(PublisherID)
) COMMENT='图书表';

CREATE TABLE Warehouse142 (
                           WarehouseID INT AUTO_INCREMENT PRIMARY KEY COMMENT '仓库编号',
                           WarehouseName VARCHAR(100) NOT NULL COMMENT '仓库名称',
                           Location VARCHAR(200) NULL COMMENT '仓库地址'
) COMMENT='仓库表';

CREATE TABLE BookStock142 (
                           BookID INT NOT NULL COMMENT '图书编号',
                           WarehouseID INT NOT NULL COMMENT '仓库编号',
                           Quantity INT DEFAULT 0 COMMENT '库存数量',
                           PRIMARY KEY(BookID, WarehouseID),
                           FOREIGN KEY (BookID) REFERENCES Book142(BookID),
                           FOREIGN KEY (WarehouseID) REFERENCES Warehouse142(WarehouseID)
) COMMENT='仓库库存表';

CREATE TABLE PurchaseOrder142 (
                               POID INT AUTO_INCREMENT PRIMARY KEY COMMENT '进货单号',
                               PODate DATETIME NOT NULL COMMENT '进货日期',
                               Supplier VARCHAR(100) NULL COMMENT '供应商'
) COMMENT='进货单主表';

CREATE TABLE PurchaseOrderDetail142 (
                                     PODetailID INT AUTO_INCREMENT PRIMARY KEY COMMENT '明细编号',
                                     POID INT NOT NULL COMMENT '进货单号',
                                     BookID INT NOT NULL COMMENT '图书编号',
                                     WarehouseID INT NOT NULL COMMENT '仓库编号',
                                     Quantity INT NOT NULL COMMENT '进货数量',
                                     Price DECIMAL(10,2) NOT NULL COMMENT '进价',
                                     FOREIGN KEY (POID) REFERENCES PurchaseOrder142(POID),
                                     FOREIGN KEY (BookID) REFERENCES Book142(BookID),
                                     FOREIGN KEY (WarehouseID) REFERENCES Warehouse142(WarehouseID)
) COMMENT='进货单明细表';

CREATE TABLE SalesOrder142 (
                            SOID INT AUTO_INCREMENT PRIMARY KEY COMMENT '销售单号',
                            SODate DATETIME NOT NULL COMMENT '销售日期',
                            Customer VARCHAR(100) NULL COMMENT '客户名'
) COMMENT='销售单主表';

CREATE TABLE SalesOrderDetail142 (
                                  SODetailID INT AUTO_INCREMENT PRIMARY KEY COMMENT '明细编号',
                                  SOID INT NOT NULL COMMENT '销售单号',
                                  BookID INT NOT NULL COMMENT '图书编号',
                                  WarehouseID INT NOT NULL COMMENT '出库仓库',
                                  Quantity INT NOT NULL COMMENT '销售数量',
                                  Price DECIMAL(10,2) NOT NULL COMMENT '售价',
                                  FOREIGN KEY (SOID) REFERENCES SalesOrder142(SOID),
                                  FOREIGN KEY (BookID) REFERENCES Book142(BookID),
                                  FOREIGN KEY (WarehouseID) REFERENCES Warehouse142(WarehouseID)
) COMMENT='销售单明细表';

CREATE VIEW View_CategoryStock142 AS
SELECT
    c.CategoryID,
    c.CategoryName,
    SUM(b.TotalQuantity) AS TotalStock
FROM Category142 c
         LEFT JOIN Book142 b ON c.CategoryID = b.CategoryID
GROUP BY c.CategoryID, c.CategoryName;

CREATE VIEW View_BookWarehouseStock142 AS
SELECT
    b.BookID,
    b.BookName,
    w.WarehouseName,
    bs.Quantity
FROM BookStock142 bs
         JOIN Book142 b ON bs.BookID = b.BookID
         JOIN Warehouse142 w ON bs.WarehouseID = w.WarehouseID;

-- 图书表按名称查询
CREATE INDEX idx_book_name ON Book142(BookName);

-- 出版社名称索引
CREATE INDEX idx_publisher_name ON Publisher142(PublisherName);

-- 仓库库存根据仓库查询
CREATE INDEX idx_stock_warehouse ON BookStock142(WarehouseID);

-- 进货记录查询
CREATE INDEX idx_podetail_poid ON PurchaseOrderDetail142(POID);

-- 销售记录查询
CREATE INDEX idx_sodetail_soid ON SalesOrderDetail142(SOID);

-- 图书销售统计
CREATE INDEX idx_sodetail_book ON SalesOrderDetail142(BookID);

DELIMITER $$

CREATE TRIGGER trg_after_insert_purchase
    AFTER INSERT ON PurchaseOrderDetail142
    FOR EACH ROW
BEGIN
    -- 更新图书总库存
    UPDATE Book142
    SET TotalQuantity = TotalQuantity + NEW.Quantity
    WHERE BookID = NEW.BookID;

    -- 更新仓库库存
    INSERT INTO BookStock142(BookID, WarehouseID, Quantity)
    VALUES (NEW.BookID, NEW.WarehouseID, NEW.Quantity)
        ON DUPLICATE KEY UPDATE Quantity = Quantity + NEW.Quantity;
    END$$

    DELIMITER ;

DELIMITER $$

    CREATE TRIGGER trg_after_insert_sales
        AFTER INSERT ON SalesOrderDetail142
        FOR EACH ROW
    BEGIN
        -- 1. 检查库存是否足够
        IF (
        SELECT Quantity FROM BookStock142
        WHERE BookID = NEW.BookID
          AND WarehouseID = NEW.WarehouseID
            ) < NEW.Quantity THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '库存不足，无法销售';
    END IF;

    -- 2. 扣减总库存
    UPDATE Book142
    SET TotalQuantity = TotalQuantity - NEW.Quantity
    WHERE BookID = NEW.BookID;

    -- 3. 扣减仓库库存
    UPDATE BookStock142
    SET Quantity = Quantity - NEW.Quantity
    WHERE BookID = NEW.BookID AND WarehouseID = NEW.WarehouseID;
    END$$

    DELIMITER ;

ALTER DATABASE bookstoredb142
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

ALTER TABLE Category142 CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE Publisher142 CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE Book142 CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE Warehouse142 CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

ALTER TABLE PurchaseOrder142 CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE PurchaseOrderDetail142 CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

ALTER TABLE SalesOrder142 CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE SalesOrderDetail142 CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

ALTER TABLE BookStock142 CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
