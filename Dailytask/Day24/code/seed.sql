USE day24_assessment;

INSERT INTO departments VALUES
(1, 'Engineering'), (2, 'Sales'), (3, 'Human Resources');

INSERT INTO employees VALUES
(101, 'Anu', 'anu@example.com', 45000, 1),
(102, 'Arun', 'arun@example.com', 52000, 2),
(103, 'Bala', 'bala@example.com', 38000, 1),
(104, 'Divya', 'divya@example.com', 61000, 2),
(105, 'Kavin', 'kavin@example.com', 42000, 3),
(106, 'Meena', 'meena@example.com', 57000, 1);

INSERT INTO orders VALUES
(1, 101, 1200, '2026-12-01', 'COMPLETED'),
(2, 102, 2500, '2026-12-02', 'PENDING'),
(3, 103, 900, '2026-12-03', 'COMPLETED'),
(4, 104, 3200, '2026-12-04', 'COMPLETED'),
(5, 105, 700, '2026-12-05', 'CANCELLED'),
(6, 106, 1800, '2026-12-06', 'COMPLETED');
