USE BookStoreDB142;

SELECT *
FROM (
         SELECT
             bs.BookID,
             bs.WarehouseID,
             IFNULL((SELECT SUM(pod.Quantity)
                     FROM PurchaseOrderDetail142 pod
                     WHERE pod.BookID = bs.BookID
                       AND pod.WarehouseID = bs.WarehouseID), 0) AS TotalIn,
             IFNULL((SELECT SUM(sod.Quantity)
                     FROM SalesOrderDetail142 sod
                     WHERE sod.BookID = bs.BookID
                       AND sod.WarehouseID = bs.WarehouseID), 0) AS TotalOut,
             bs.Quantity AS CurrentStock,
             (IFNULL((SELECT SUM(pod.Quantity)
                      FROM PurchaseOrderDetail142 pod
                      WHERE pod.BookID = bs.BookID
                        AND pod.WarehouseID = bs.WarehouseID), 0)
                 -
              IFNULL((SELECT SUM(sod.Quantity)
                      FROM SalesOrderDetail142 sod
                      WHERE sod.BookID = bs.BookID
                        AND sod.WarehouseID = bs.WarehouseID), 0)
                 ) AS ShouldStock,
             (
                     (
                             IFNULL((SELECT SUM(pod.Quantity)
                                     FROM PurchaseOrderDetail142 pod
                                     WHERE pod.BookID = bs.BookID
                                       AND pod.WarehouseID = bs.WarehouseID), 0)
                             -
                             IFNULL((SELECT SUM(sod.Quantity)
                                     FROM SalesOrderDetail142 sod
                                     WHERE sod.BookID = bs.BookID
                                       AND sod.WarehouseID = bs.WarehouseID), 0)
                         ) - bs.Quantity
                 ) AS Difference
         FROM BookStock142 bs
     ) t
WHERE t.Difference <> 0;

UPDATE BookStock142 bs
    LEFT JOIN (
        SELECT
            pod.BookID,
            pod.WarehouseID,
            SUM(pod.Quantity) AS TotalIn
        FROM PurchaseOrderDetail142 pod
        GROUP BY pod.BookID, pod.WarehouseID
    ) AS incoming
    ON bs.BookID = incoming.BookID AND bs.WarehouseID = incoming.WarehouseID

    LEFT JOIN (
        SELECT
            sod.BookID,
            sod.WarehouseID,
            SUM(sod.Quantity) AS TotalOut
        FROM SalesOrderDetail142 sod
        GROUP BY sod.BookID, sod.WarehouseID
    ) AS outgoing
    ON bs.BookID = outgoing.BookID AND bs.WarehouseID = outgoing.WarehouseID

SET
    bs.Quantity = IFNULL(incoming.TotalIn, 0) - IFNULL(outgoing.TotalOut, 0);
