-- V2__Seed_Data.sql
-- Seed initial data for Fleet Management System

-- Vehicle Categories
INSERT INTO vehicle_categories (name, description, icon) VALUES
('Sedan', 'Standard passenger sedan', 'car'),
('SUV', 'Sport utility vehicle', 'truck'),
('Van', 'Cargo/passenger van', 'bus'),
('Truck', 'Heavy duty truck', 'truck'),
('Motorcycle', 'Motorcycle/scooter', 'bike'),
('Bus', 'Passenger bus', 'bus');

-- Admin User (password: Admin@123)
INSERT INTO users (username, email, password, full_name, phone, role, status) VALUES
('admin', 'admin@fleet.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4oZ3eW8g3S', 'System Administrator', '+1-555-0100', 'ADMIN', 'ACTIVE'),
('dispatcher1', 'dispatcher@fleet.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4oZ3eW8g3S', 'John Dispatcher', '+1-555-0101', 'DISPATCHER', 'ACTIVE'),
('manager1', 'manager@fleet.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4oZ3eW8g3S', 'Sarah Manager', '+1-555-0102', 'MANAGER', 'ACTIVE'),
('driver_user1', 'driver1@fleet.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4oZ3eW8g3S', 'Michael Chen', '+1-555-0201', 'DRIVER', 'ACTIVE'),
('driver_user2', 'driver2@fleet.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4oZ3eW8g3S', 'Emily Rodriguez', '+1-555-0202', 'DRIVER', 'ACTIVE'),
('driver_user3', 'driver3@fleet.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4oZ3eW8g3S', 'David Park', '+1-555-0203', 'DRIVER', 'ACTIVE'),
('driver_user4', 'driver4@fleet.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4oZ3eW8g3S', 'Aisha Johnson', '+1-555-0204', 'DRIVER', 'ACTIVE'),
('driver_user5', 'driver5@fleet.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4oZ3eW8g3S', 'Robert Kim', '+1-555-0205', 'DRIVER', 'ACTIVE');

-- Drivers
INSERT INTO drivers (user_id, employee_id, license_number, license_expiry, license_class, rating, total_trips, total_distance, status, current_location_lat, current_location_lng, hire_date) VALUES
(4, 'DRV-001', 'LIC-MC-001', '2026-12-31', 'B', 4.92, 1247, 18450.50, 'ON_TRIP', 40.7128, -74.0060, '2021-03-15'),
(5, 'DRV-002', 'LIC-ER-002', '2025-08-15', 'B', 4.85, 987, 14200.75, 'AVAILABLE', 40.7580, -73.9855, '2022-01-10'),
(6, 'DRV-003', 'LIC-DP-003', '2027-03-22', 'C', 4.78, 743, 10890.25, 'AVAILABLE', 40.6892, -74.0445, '2022-06-20'),
(7, 'DRV-004', 'LIC-AJ-004', '2026-07-08', 'B', 4.95, 1532, 22670.00, 'OFF_DUTY', 40.7282, -73.7949, '2020-09-01'),
(8, 'DRV-005', 'LIC-RK-005', '2025-11-30', 'B', 4.71, 621, 9320.80, 'ON_TRIP', 40.7489, -73.9680, '2023-02-14');

-- Vehicles
INSERT INTO vehicles (plate_number, vin, make, model, year, color, category_id, capacity, fuel_type, fuel_capacity, current_fuel, odometer, status, current_driver_id, current_location_lat, current_location_lng, insurance_expiry, registration_expiry, last_maintenance, next_maintenance_due, purchase_date, purchase_price) VALUES
('NYC-FL-001', 'VIN-TY-CAM-001', 'Toyota', 'Camry', 2022, 'White', 1, 5, 'GASOLINE', 60.0, 45.5, 18450.50, 'IN_USE', 1, 40.7128, -74.0060, '2024-12-31', '2024-11-30', '2024-01-15', '2024-07-15', '2022-01-01', 28000.00),
('NYC-FL-002', 'VIN-HN-CR5-002', 'Honda', 'CR-V', 2023, 'Silver', 2, 7, 'HYBRID', 57.7, 38.2, 14200.75, 'AVAILABLE', NULL, 40.7580, -73.9855, '2024-12-31', '2024-10-31', '2024-02-10', '2024-08-10', '2023-01-15', 35000.00),
('NYC-FL-003', 'VIN-FD-TR-003', 'Ford', 'Transit', 2021, 'Blue', 3, 15, 'DIESEL', 80.0, 62.0, 10890.25, 'AVAILABLE', NULL, 40.6892, -74.0445, '2025-03-31', '2025-02-28', '2024-01-20', '2024-07-20', '2021-03-01', 45000.00),
('NYC-FL-004', 'VIN-CH-SUB-004', 'Chevrolet', 'Suburban', 2022, 'Black', 2, 9, 'GASOLINE', 98.0, 75.5, 22670.00, 'MAINTENANCE', NULL, 40.7282, -73.7949, '2024-09-30', '2024-08-31', '2023-12-05', '2024-06-05', '2022-06-01', 58000.00),
('NYC-FL-005', 'VIN-TY-HLX-005', 'Toyota', 'Hilux', 2023, 'Red', 4, 2, 'DIESEL', 80.0, 55.0, 9320.80, 'IN_USE', 5, 40.7489, -73.9680, '2025-01-31', '2025-01-31', '2024-03-01', '2024-09-01', '2023-03-15', 42000.00),
('NYC-FL-006', 'VIN-NI-LF-006', 'Nissan', 'Leaf', 2023, 'Green', 1, 5, 'ELECTRIC', 40.0, 32.0, 5420.30, 'AVAILABLE', NULL, 40.7308, -73.9973, '2025-06-30', '2025-06-30', '2024-03-10', '2024-09-10', '2023-06-01', 38000.00),
('NYC-FL-007', 'VIN-MB-SPR-007', 'Mercedes-Benz', 'Sprinter', 2021, 'White', 3, 20, 'DIESEL', 95.0, 48.0, 31250.00, 'AVAILABLE', NULL, 40.7614, -73.9776, '2024-12-31', '2024-12-31', '2024-02-20', '2024-08-20', '2021-08-01', 65000.00),
('NYC-FL-008', 'VIN-TY-PUS-008', 'Toyota', 'Prius', 2022, 'Gray', 1, 5, 'HYBRID', 43.0, 30.5, 12680.40, 'AVAILABLE', NULL, 40.7421, -73.9911, '2025-02-28', '2025-02-28', '2024-01-05', '2024-07-05', '2022-02-01', 30000.00);

-- Trips
INSERT INTO trips (trip_number, vehicle_id, driver_id, dispatcher_id, trip_type, status, priority, origin_address, origin_lat, origin_lng, destination_address, destination_lat, destination_lng, scheduled_start, actual_start, estimated_arrival, distance_km, passenger_count, passenger_name, passenger_phone) VALUES
('TRP-2024-001', 1, 1, 2, 'STANDARD', 'IN_PROGRESS', 'HIGH', '350 5th Ave, New York, NY', 40.7484, -73.9967, 'JFK International Airport, Queens, NY', 40.6413, -73.7781, CURRENT_TIMESTAMP - INTERVAL '30' MINUTE, CURRENT_TIMESTAMP - INTERVAL '25' MINUTE, CURRENT_TIMESTAMP + INTERVAL '20' MINUTE, 22.5, 2, 'James Wilson', '+1-555-9001'),
('TRP-2024-002', 5, 5, 2, 'CARGO', 'IN_PROGRESS', 'NORMAL', '11 Wall St, New York, NY', 40.7074, -74.0113, '200 Vesey St, New York, NY', 40.7135, -74.0140, CURRENT_TIMESTAMP - INTERVAL '45' MINUTE, CURRENT_TIMESTAMP - INTERVAL '40' MINUTE, CURRENT_TIMESTAMP + INTERVAL '5' MINUTE, 5.2, 0, NULL, NULL),
('TRP-2024-003', 2, 2, 2, 'STANDARD', 'PENDING', 'NORMAL', '30 Rockefeller Plaza, New York, NY', 40.7587, -73.9787, 'LaGuardia Airport, Queens, NY', 40.7769, -73.8740, CURRENT_TIMESTAMP + INTERVAL '30' MINUTE, NULL, CURRENT_TIMESTAMP + INTERVAL '75' MINUTE, 18.3, 1, 'Patricia Lee', '+1-555-9002'),
('TRP-2024-004', 3, 3, 2, 'SHUTTLE', 'PENDING', 'LOW', 'Grand Central Terminal, New York, NY', 40.7527, -73.9772, 'Newark Penn Station, Newark, NJ', 40.7348, -74.1728, CURRENT_TIMESTAMP + INTERVAL '60' MINUTE, NULL, CURRENT_TIMESTAMP + INTERVAL '120' MINUTE, 25.8, 8, NULL, NULL),
('TRP-2024-005', 6, 2, 2, 'VIP', 'COMPLETED', 'URGENT', 'Plaza Hotel, New York, NY', 40.7644, -73.9745, 'Brooklyn Bridge, New York, NY', 40.7061, -73.9969, CURRENT_TIMESTAMP - INTERVAL '3' HOUR, CURRENT_TIMESTAMP - INTERVAL '2' HOUR '55' MINUTE, CURRENT_TIMESTAMP - INTERVAL '2' HOUR, 12.4, 3, 'Ambassador Chen', '+1-555-9003'),
('TRP-2024-006', 8, 3, 2, 'STANDARD', 'COMPLETED', 'NORMAL', 'Central Park, New York, NY', 40.7829, -73.9654, 'Times Square, New York, NY', 40.7580, -73.9855, CURRENT_TIMESTAMP - INTERVAL '5' HOUR, CURRENT_TIMESTAMP - INTERVAL '4' HOUR '58' MINUTE, CURRENT_TIMESTAMP - INTERVAL '4' HOUR '30' MINUTE, 4.8, 2, 'Tom Bradley', '+1-555-9004');

-- Maintenance Records
INSERT INTO maintenance_records (vehicle_id, maintenance_type, description, performed_by, vendor, cost, odometer_at_service, parts_replaced, performed_date, next_due_date, next_due_km, status) VALUES
(1, 'OIL_CHANGE', 'Routine oil change and filter replacement', 'Fleet Garage', 'QuickLube NYC', 89.99, 18000.00, 'Oil Filter, Engine Oil 5W-30', '2024-01-15', '2024-07-15', 23000.00, 'COMPLETED'),
(2, 'TIRE_ROTATION', 'Full tire rotation and pressure check', 'Fleet Garage', 'Tire Kingdom', 49.99, 14000.00, NULL, '2024-02-10', '2024-08-10', 19000.00, 'COMPLETED'),
(4, 'BRAKE_SERVICE', 'Front brake pad replacement and rotor inspection', 'Fleet Garage', 'AutoZone Service', 320.00, 22500.00, 'Front Brake Pads, Brake Fluid', '2023-12-05', '2024-06-05', 27500.00, 'COMPLETED'),
(4, 'GENERAL_SERVICE', 'Comprehensive vehicle inspection - In progress', 'Fleet Garage', 'Dealer Service', 580.00, 22670.00, 'Air Filter, Spark Plugs', '2024-03-20', '2024-09-20', 27670.00, 'IN_PROGRESS'),
(5, 'OIL_CHANGE', 'Diesel oil change and fuel filter', 'Fleet Garage', 'QuickLube NYC', 120.00, 9200.00, 'Oil Filter, Fuel Filter', '2024-03-01', '2024-09-01', 14200.00, 'COMPLETED');

-- Fuel Records
INSERT INTO fuel_records (vehicle_id, driver_id, fuel_type, quantity, unit_price, total_cost, odometer, station_name, station_location, refueled_at) VALUES
(1, 1, 'GASOLINE', 35.5, 3.89, 138.10, 18200.00, 'Shell Station', '125 W 34th St, New York, NY', CURRENT_TIMESTAMP - INTERVAL '2' DAY),
(2, 2, 'HYBRID', 28.0, 3.89, 108.92, 13900.00, 'Exxon', '500 8th Ave, New York, NY', CURRENT_TIMESTAMP - INTERVAL '3' DAY),
(3, 3, 'DIESEL', 45.0, 4.15, 186.75, 10500.00, 'BP Station', '89 Canal St, New York, NY', CURRENT_TIMESTAMP - INTERVAL '1' DAY),
(5, 5, 'DIESEL', 38.0, 4.15, 157.70, 9100.00, 'Mobil', '350 W 57th St, New York, NY', CURRENT_TIMESTAMP - INTERVAL '4' DAY),
(6, 2, 'ELECTRIC', 35.0, 0.18, 6.30, 5300.00, 'ChargePoint NYC', '200 Central Park W, New York, NY', CURRENT_TIMESTAMP - INTERVAL '5' DAY);

-- Alerts
INSERT INTO alerts (alert_type, severity, title, message, vehicle_id, driver_id, is_read, is_resolved) VALUES
('MAINTENANCE_DUE', 'WARNING', 'Vehicle Maintenance Due', 'Vehicle NYC-FL-004 (Chevrolet Suburban) is overdue for scheduled maintenance. Last service was on December 5, 2023.', 4, NULL, FALSE, FALSE),
('LICENSE_EXPIRY', 'WARNING', 'Driver License Expiring Soon', 'Driver Emily Rodriguez (DRV-002) license LIC-ER-002 expires on August 15, 2025. Please schedule renewal.', NULL, 2, FALSE, FALSE),
('INSURANCE_EXPIRY', 'CRITICAL', 'Vehicle Insurance Expiring', 'Vehicle NYC-FL-004 (Chevrolet Suburban) insurance expires on September 30, 2024. Renew immediately.', 4, NULL, FALSE, FALSE),
('SPEEDING', 'INFO', 'Speed Limit Exceeded', 'Driver Robert Kim exceeded speed limit by 15 mph on trip TRP-2024-002 at 2:45 PM today.', 5, 5, TRUE, TRUE),
('LOW_FUEL', 'INFO', 'Low Fuel Alert', 'Vehicle NYC-FL-007 (Mercedes-Benz Sprinter) fuel level at 50.5% - consider refueling before next long trip.', 7, NULL, FALSE, FALSE);

-- Zones
INSERT INTO zones (name, description, zone_type, polygon_points, center_lat, center_lng, radius, is_active) VALUES
('Manhattan Operations', 'Primary Manhattan operational zone', 'OPERATIONAL', '40.7831,-73.9712|40.7831,-74.0197|40.7005,-74.0197|40.7005,-73.9712', 40.7418, -73.9955, 8000, TRUE),
('Airport Restricted Zone', 'JFK Airport perimeter - restricted vehicles only', 'RESTRICTED', '40.6398,-73.7789|40.6398,-73.7581|40.6428,-73.7581|40.6428,-73.7789', 40.6413, -73.7685, 2000, TRUE),
('Queens Depot', 'Vehicle depot and maintenance facility', 'DEPOT', '40.7282,-73.8049|40.7282,-73.7949|40.7182,-73.7949|40.7182,-73.8049', 40.7232, -73.7999, 500, TRUE);
