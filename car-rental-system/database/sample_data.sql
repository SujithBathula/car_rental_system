-- =====================================================================
-- Car Rental System - Sample Data (optional)
-- Run after schema.sql if you'd like some vehicles/customers/bookings
-- to explore right away.
-- =====================================================================

USE car_rental_system;

INSERT INTO vehicles (vehicle_type, brand, model, registration_number, daily_rate, status) VALUES
('HATCHBACK', 'Maruti Suzuki', 'Swift',        'TS09AB1234', 1500.00, 'AVAILABLE'),
('HATCHBACK', 'Hyundai',       'i20',          'TS09AB1235', 1600.00, 'AVAILABLE'),
('SEDAN',     'Honda',         'City',         'TS09CD2001', 2200.00, 'AVAILABLE'),
('SEDAN',     'Toyota',        'Camry',        'TS09CD2002', 3500.00, 'AVAILABLE'),
('SUV',       'Toyota',        'Fortuner',     'TS09EF3001', 4500.00, 'AVAILABLE'),
('SUV',       'Mahindra',      'XUV700',       'TS09EF3002', 4000.00, 'AVAILABLE'),
('LUXURY',    'BMW',           '5 Series',     'TS09GH4001', 9000.00, 'AVAILABLE'),
('VAN',       'Toyota',        'Innova Crysta','TS09IJ5001', 3200.00, 'AVAILABLE'),
('TRUCK',     'Tata',          'Ace',          'TS09KL6001', 2800.00, 'MAINTENANCE');

INSERT INTO customers (full_name, email, phone, license_number, address) VALUES
('Aarav Sharma',  'aarav.sharma@example.com',  '9876543210', 'DL-TS-0012345', 'Hyderabad, Telangana'),
('Priya Reddy',   'priya.reddy@example.com',   '9876501234', 'DL-TS-0023456', 'Secunderabad, Telangana'),
('Rohan Mehta',   'rohan.mehta@example.com',   '9876512345', 'DL-MH-0034567', 'Mumbai, Maharashtra');

-- A sample existing booking, useful for testing the conflict-detection logic:
-- try booking vehicle_id 1 for any date range that overlaps 2026-07-05 to 2026-07-09.
INSERT INTO bookings (customer_id, vehicle_id, start_date, end_date, total_amount, status) VALUES
(1, 1, '2026-07-05', '2026-07-09', 6000.00, 'CONFIRMED');
