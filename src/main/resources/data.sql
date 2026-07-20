-- Seed Users
-- 'password' is BCrypt hashed as $2a$10$DGP68H4A3pS920vFEXV4E.0V3uVn/T1G98.tDk6gZ.x6uO0xPbe4q
INSERT INTO users (id, username, password, role) VALUES 
(1, 'admin', '$2a$10$DGP68H4A3pS920vFEXV4E.0V3uVn/T1G98.tDk6gZ.x6uO0xPbe4q', 'ROLE_ADMIN'),
(2, 'developer', '$2a$10$DGP68H4A3pS920vFEXV4E.0V3uVn/T1G98.tDk6gZ.x6uO0xPbe4q', 'ROLE_DEVELOPER');

-- Seed System Profiles
INSERT INTO system_profiles (id, name, description, category, version, endpoint_url, status, owner_id, created_at, updated_at) VALUES 
(1, 'PaymentGateway', 'Handles credit card and online banking transactions', 'Payment', '1.0.0', 'http://localhost:8081', 'ACTIVE', 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'NotificationService', 'Sends email, SMS, and push updates', 'Communication', '1.2.0', 'http://localhost:8082', 'ACTIVE', 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'InventoryManager', 'Tracks item stock levels across warehouses', 'Inventory', '0.9.5', 'http://localhost:8083', 'INACTIVE', 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Seed Capabilities
INSERT INTO capabilities (id, name, type, protocol, data_format, endpoint_path, request_method, schema_definition, security_type, system_profile_id) VALUES 
(1, 'Process Payment', 'REST', 'HTTPS', 'JSON', '/api/v1/payments', 'POST', '{"input":{"amount":"number","currency":"string"},"output":{"transactionId":"string","status":"string"}}', 'API_KEY', 1),
(2, 'Refund Payment', 'REST', 'HTTPS', 'JSON', '/api/v1/refunds', 'POST', '{"input":{"transactionId":"string","amount":"number"},"output":{"refundId":"string","status":"string"}}', 'API_KEY', 1),
(3, 'Send Email', 'REST', 'HTTP', 'JSON', '/api/v1/emails', 'POST', '{"input":{"recipient":"string","subject":"string","body":"string"},"output":{"messageId":"string","status":"string"}}', 'NONE', 2),
(4, 'Check Stock', 'REST', 'HTTP', 'JSON', '/api/v1/inventory', 'GET', '{"input":{"sku":"string"},"output":{"sku":"string","quantity":"integer"}}', 'JWT', 3);

-- Synchronize auto-increment sequences for identity columns
ALTER TABLE users ALTER COLUMN id RESTART WITH 3;
ALTER TABLE system_profiles ALTER COLUMN id RESTART WITH 4;
ALTER TABLE capabilities ALTER COLUMN id RESTART WITH 5;
