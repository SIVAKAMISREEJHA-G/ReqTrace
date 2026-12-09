-- ReqTrace Sample Seed Data
-- Default Credentials:
--   admin   / Admin@123
--   analyst / Analyst@123
--   tester  / Tester@123

INSERT INTO users (id, username, email, password_hash, full_name, role, active) VALUES
(1, 'admin',   'admin@reqtrace.io',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Elena Vance',   'ADMIN',   TRUE),
(2, 'analyst', 'analyst@reqtrace.io', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Marcus Chen',   'ANALYST', TRUE),
(3, 'tester',  'tester@reqtrace.io',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Priya Nair',    'TESTER',  TRUE);

INSERT INTO projects (id, project_key, name, description, created_by) VALUES
(1, 'ECOM', 'E-Commerce Checkout Platform', 'Core cart, promo engine, shipping calculation, and one-page checkout flows.', 1),
(2, 'PAY',  'Payment Gateway & Settlement', 'Multi-currency payment orchestration, 3DS2 authentication, refunds, and ledger reconciliation.', 2);

INSERT INTO requirements (id, req_code, project_id, title, description, priority, status, current_version, created_by, updated_by) VALUES
(1,  'REQ-001', 1, 'Persistent Shopping Cart Sync',        'Authenticated shoppers must retain cart items across devices and browser sessions for up to 30 days.', 'HIGH',   'VERIFIED',     2, 2, 2),
(2,  'REQ-002', 1, 'Promo Code Stack & Validation',        'Checkout must validate coupon expiry, minimum basket threshold, and disallow stacking incompatible promotions.', 'HIGH',   'VERIFIED',     1, 2, 2),
(3,  'REQ-003', 1, 'Real-Time Inventory Reservation',      'Reserve SKU stock for 15 minutes once user enters checkout payment step; release automatically on timeout.', 'HIGH',   'IMPLEMENTED',  2, 2, 2),
(4,  'REQ-004', 1, 'Tiered Shipping Rate Calculator',      'Compute standard, express, and next-day shipping fees dynamically by postal code and total parcel weight.', 'MEDIUM', 'VERIFIED',     1, 2, 2),
(5,  'REQ-005', 1, 'Guest Checkout Email Receipt',         'Guest buyers must receive an itemized PDF order confirmation email within 60 seconds of order placement.', 'MEDIUM', 'IMPLEMENTED',  1, 2, 2),
(6,  'REQ-006', 1, 'Tax Exemption Certificate Upload',     'B2B customers can upload a PDF tax certificate during checkout and receive immediate tax recalculation.', 'HIGH',   'IMPLEMENTED',  1, 2, 2),
(7,  'REQ-007', 1, 'Wishlist to Cart Bulk Transfer',       'Logged-in users can select multiple wishlist items and move them into the active shopping cart in one click.', 'LOW',    'APPROVED',     1, 2, 2),
(8,  'REQ-008', 1, 'Abandoned Cart Recovery Webhook',      'Emit an asynchronous webhook event when a cart with subtotal > $50 remains idle for 2 hours.', 'MEDIUM', 'UNDER_REVIEW', 1, 2, 2),
(9,  'REQ-009', 2, '3D Secure 2 Challenge Flow',           'Trigger EMV 3DS2 challenge flow for high-risk card transactions exceeding $250 or flagged by fraud score.', 'HIGH',   'VERIFIED',     2, 2, 2),
(10, 'REQ-010', 2, 'Idempotent Payment Authorization',     'Payment capture requests must enforce idempotency keys for 24 hours to prevent duplicate card charges.', 'HIGH',   'IMPLEMENTED',  1, 2, 2),
(11, 'REQ-011', 2, 'Partial & Full Refund Processing',     'Support up to 5 partial refunds per settled transaction within 90 days of original capture date.', 'HIGH',   'IMPLEMENTED',  1, 2, 2),
(12, 'REQ-012', 2, 'Multi-Currency FX Rate Locking',       'Lock quoted foreign exchange conversion rate for 10 minutes during checkout confirmation.', 'MEDIUM', 'APPROVED',     1, 2, 2),
(13, 'REQ-013', 2, 'Daily Settlement CSV Reconciliation',  'Generate daily settlement reconciliation summary grouped by card network and settlement currency.', 'LOW',    'IMPLEMENTED',  1, 2, 2),
(14, 'REQ-014', 2, 'Chargeback Evidence Auto-Attachment',  'Automatically attach delivery tracking and 3DS2 ECI proof when a chargeback dispute is opened.', 'MEDIUM', 'UNDER_REVIEW', 1, 2, 2),
(15, 'REQ-015', 2, 'Apple Pay & Google Pay Tokenization',  'Accept encrypted wallet payment tokens from Apple Pay and Google Pay via unified gateway adapter.', 'LOW',    'DRAFT',        1, 2, 2);

INSERT INTO requirement_versions (requirement_id, version_number, title, description, priority, status, change_summary, changed_by) VALUES
(1,  1, 'Persistent Shopping Cart Sync',        'Authenticated shoppers retain cart items across sessions for 7 days.', 'HIGH', 'DRAFT', 'Initial draft', 2),
(1,  2, 'Persistent Shopping Cart Sync',        'Authenticated shoppers must retain cart items across devices and browser sessions for up to 30 days.', 'HIGH', 'VERIFIED', 'Extended retention window to 30 days and verified', 2),
(2,  1, 'Promo Code Stack & Validation',        'Checkout must validate coupon expiry, minimum basket threshold, and disallow stacking incompatible promotions.', 'HIGH', 'VERIFIED', 'Initial baseline', 2),
(3,  1, 'Real-Time Inventory Reservation',      'Reserve SKU stock for 10 minutes once user enters checkout.', 'HIGH', 'APPROVED', 'Initial approved spec', 2),
(3,  2, 'Real-Time Inventory Reservation',      'Reserve SKU stock for 15 minutes once user enters checkout payment step; release automatically on timeout.', 'HIGH', 'IMPLEMENTED', 'Updated TTL to 15 minutes', 2),
(4,  1, 'Tiered Shipping Rate Calculator',      'Compute standard, express, and next-day shipping fees dynamically by postal code and total parcel weight.', 'MEDIUM', 'VERIFIED', 'Initial baseline', 2),
(5,  1, 'Guest Checkout Email Receipt',         'Guest buyers must receive an itemized PDF order confirmation email within 60 seconds of order placement.', 'MEDIUM', 'IMPLEMENTED', 'Initial baseline', 2),
(6,  1, 'Tax Exemption Certificate Upload',     'B2B customers can upload a PDF tax certificate during checkout and receive immediate tax recalculation.', 'HIGH', 'IMPLEMENTED', 'Initial baseline', 2),
(7,  1, 'Wishlist to Cart Bulk Transfer',       'Logged-in users can select multiple wishlist items and move them into the active shopping cart in one click.', 'LOW', 'APPROVED', 'Initial baseline', 2),
(8,  1, 'Abandoned Cart Recovery Webhook',      'Emit an asynchronous webhook event when a cart with subtotal > $50 remains idle for 2 hours.', 'MEDIUM', 'UNDER_REVIEW', 'Initial baseline', 2),
(9,  1, '3D Secure 2 Challenge Flow',           'Trigger EMV 3DS2 challenge flow for high-risk transactions.', 'HIGH', 'APPROVED', 'Initial spec', 2),
(9,  2, '3D Secure 2 Challenge Flow',           'Trigger EMV 3DS2 challenge flow for high-risk card transactions exceeding $250 or flagged by fraud score.', 'HIGH', 'VERIFIED', 'Added $250 threshold and fraud score trigger', 2),
(10, 1, 'Idempotent Payment Authorization',     'Payment capture requests must enforce idempotency keys for 24 hours to prevent duplicate card charges.', 'HIGH', 'IMPLEMENTED', 'Initial baseline', 2),
(11, 1, 'Partial & Full Refund Processing',     'Support up to 5 partial refunds per settled transaction within 90 days of original capture date.', 'HIGH', 'IMPLEMENTED', 'Initial baseline', 2),
(12, 1, 'Multi-Currency FX Rate Locking',       'Lock quoted foreign exchange conversion rate for 10 minutes during checkout confirmation.', 'MEDIUM', 'APPROVED', 'Initial baseline', 2),
(13, 1, 'Daily Settlement CSV Reconciliation',  'Generate daily settlement reconciliation summary grouped by card network and settlement currency.', 'LOW', 'IMPLEMENTED', 'Initial baseline', 2),
(14, 1, 'Chargeback Evidence Auto-Attachment',  'Automatically attach delivery tracking and 3DS2 ECI proof when a chargeback dispute is opened.', 'MEDIUM', 'UNDER_REVIEW', 'Initial baseline', 2),
(15, 1, 'Apple Pay & Google Pay Tokenization',  'Accept encrypted wallet payment tokens from Apple Pay and Google Pay via unified gateway adapter.', 'LOW', 'DRAFT', 'Initial baseline', 2);

INSERT INTO clarifications (id, requirement_id, question, answer, status, asked_by, answered_by) VALUES
(1, 3,  'Should inventory reservation lock stock across all regional warehouses or only the fulfillment center closest to the shipping ZIP?', 'Lock stock at the assigned fulfillment warehouse first; fall back to secondary hub only if primary stock hits zero.', 'ANSWERED', 3, 2),
(2, 6,  'What is the maximum allowed PDF file size for tax exemption certificates?', 'Max file size is 5 MB and only PDF/A or standard PDF MIME types are permitted.', 'CLOSED', 3, 2),
(3, 8,  'Should the abandoned cart webhook fire again if the user modifies the cart after the first 2-hour window?', NULL, 'OPEN', 3, NULL),
(4, 10, 'Does the 24-hour idempotency key apply per merchant account or globally across all merchants?', 'Scoped per merchant_id + idempotency_key composite pair.', 'ANSWERED', 3, 2),
(5, 14, 'Which courier tracking APIs need to be supported in Phase 1 for chargeback evidence?', NULL, 'OPEN', 2, NULL);

INSERT INTO test_cases (id, tc_code, project_id, title, steps, expected_result, result_status, created_by, updated_by) VALUES
(1,  'TC-001', 1, 'Cart Sync Across Desktop and Mobile',     '1. Add 2 items on desktop\n2. Log in on mobile browser\n3. Open cart', 'Both items and quantities match on mobile', 'PASS', 3, 3),
(2,  'TC-002', 1, 'Cart Retention After 30-Day Boundary',    '1. Create cart\n2. Advance clock 29 days\n3. Verify cart exists', 'Cart remains intact until day 30', 'PASS', 3, 3),
(3,  'TC-003', 1, 'Reject Incompatible Promo Stacking',      '1. Apply SAVE20 promo\n2. Attempt to apply VIP10\n3. Check totals', 'System rejects VIP10 with clear validation message', 'PASS', 3, 3),
(4,  'TC-004', 1, 'Inventory Reservation Timeout Release',   '1. Enter payment step with 1 unit left\n2. Wait 15m without paying\n3. Query available stock', 'Reserved unit is released back to inventory', 'FAIL', 3, 3),
(5,  'TC-005', 1, 'Expired Coupon Code Rejection',           '1. Enter expired promo code\n2. Click Apply', 'HTTP 400 and error banner shown', 'PASS', 3, 3),
(6,  'TC-006', 1, 'Express Shipping Weight Tier Calculation','1. Add 12kg item\n2. Enter ZIP 94105\n3. Select Express shipping', 'Shipping fee matches weight tier rate card', 'PASS', 3, 3),
(7,  'TC-007', 1, 'Guest Order Confirmation PDF Email',      '1. Complete guest checkout\n2. Check mail sink within 60s', 'Email arrives with valid PDF invoice attached', 'PASS', 3, 3),
(8,  'TC-008', 1, 'B2B Tax Exemption Zero-Tax Recalculation','1. Upload valid PDF certificate\n2. Proceed to order review', 'Sales tax drops to $0.00 immediately', 'FAIL', 3, 3),
(9,  'TC-009', 1, 'Guest Email Retry on Transient SMTP Drop','1. Simulate SMTP timeout\n2. Place guest order\n3. Restore SMTP', 'Background job retries and delivers receipt', 'NOT_RUN', 3, 3),
(10, 'TC-010', 1, 'Bulk Move Wishlist Items to Cart',        '1. Select 3 wishlist items\n2. Click Move to Cart', 'All 3 items appear in cart with stock check', 'PASS', 3, 3),
(11, 'TC-011', 1, 'Abandoned Cart Webhook Payload Schema',   '1. Leave $75 cart idle for 2h\n2. Inspect webhook listener', 'Webhook payload contains cartId, subtotal, items', 'NOT_RUN', 3, 3),
(12, 'TC-012', 2, '3DS2 Challenge Triggered Above $250',     '1. Initiate $320 card payment\n2. Observe gateway response', 'ACS challenge URL returned and modal rendered', 'PASS', 3, 3),
(13, 'TC-013', 2, 'Duplicate Payment Idempotency Replay',    '1. POST /authorize with Key-ABC\n2. Retry same request with Key-ABC', 'Returns cached original response without double charge', 'PASS', 3, 3),
(14, 'TC-014', 2, 'Frictionless 3DS2 Under Threshold',       '1. Initiate $45 low-risk payment\n2. Verify ECI flow', 'Payment completes without interactive challenge', 'PASS', 3, 3),
(15, 'TC-015', 2, 'Fifth Partial Refund Limit Enforcement',  '1. Issue 5 partial refunds\n2. Attempt 6th partial refund', '6th partial refund is blocked with validation error', 'FAIL', 3, 3),
(16, 'TC-016', 2, 'Full Refund Within 90-Day Window',        '1. Select settled charge from 30 days ago\n2. Issue full refund', 'Refund settles and ledger balance updates', 'PASS', 3, 3),
(17, 'TC-017', 2, 'FX Rate Lock Honored During 10m Window',  '1. Quote EUR checkout\n2. Wait 8m\n3. Complete capture', 'Captured at locked FX rate', 'PASS', 3, 3),
(18, 'TC-018', 2, 'FX Rate Re-Quote After 10m Expiry',       '1. Quote GBP checkout\n2. Wait 11m\n3. Attempt capture', 'Prompted to accept refreshed FX rate', 'PASS', 3, 3),
(19, 'TC-019', 2, 'Daily Settlement CSV Network Grouping',   '1. Run EOD settlement job\n2. Download CSV report', 'Totals grouped accurately by VISA/MC/AMEX', 'PASS', 3, 3),
(20, 'TC-020', 2, 'Settlement CSV Multi-Currency Rounding',  '1. Include JPY and USD transactions\n2. Verify CSV subtotals', 'JPY zero-decimal rounding matches bank statement', 'FAIL', 3, 3);

INSERT INTO requirement_test_map (requirement_id, test_case_id) VALUES
(1,  1),
(1,  2),
(2,  3),
(2,  5),
(3,  3),
(3,  4),
(4,  6),
(5,  7),
(5,  9),
(6,  8),
(7,  10),
(8,  11),
(9,  12),
(9,  14),
(10, 12),
(10, 13),
(11, 15),
(11, 16),
(12, 17),
(12, 18),
(13, 19),
(13, 20);

INSERT INTO bugs (id, bug_code, title, description, severity, status, requirement_id, test_case_id, reported_by) VALUES
(1, 'BUG-001', 'Stock lock not released after 15m TTL expiry',          'Redis expiration listener drops key without decrementing reserved_qty in SQL.', 'CRITICAL', 'OPEN',   3,  4,  3),
(2, 'BUG-002', 'Tax remains non-zero after uploading PDF certificate',  'Checkout summary cache does not invalidate tax line item on certificate upload.', 'HIGH',     'OPEN',   6,  8,  3),
(3, 'BUG-003', 'Idempotency check fails when merchant header lowercase','Header lookup is case-sensitive on X-Idempotency-Key in edge proxy.', 'MEDIUM',   'OPEN',   10, 13, 3),
(4, 'BUG-004', '6th partial refund accepted when amount equals $0.01',  'Boundary check uses > 5 instead of >= 5 when counting prior refunds.', 'HIGH',     'OPEN',   11, 15, 3),
(5, 'BUG-005', 'Guest PDF receipt font missing Euro symbol glyph',      'Updated PDF template font to NotoSans to render EUR currency symbols.', 'LOW',      'FIXED',  5,  7,  3),
(6, 'BUG-006', 'Stale cart quantity overwritten on concurrent tab save','Added optimistic locking version check on cart merge endpoint.', 'MEDIUM',   'CLOSED', 1,  1,  3);

INSERT INTO audit_log (entity_type, entity_id, entity_code, action, details, performed_by) VALUES
('PROJECT',     1, 'ECOM',    'CREATED',        'Created project E-Commerce Checkout Platform', 'admin'),
('PROJECT',     2, 'PAY',     'CREATED',        'Created project Payment Gateway & Settlement', 'analyst'),
('REQUIREMENT', 1, 'REQ-001', 'CREATED',        'Created requirement REQ-001: Persistent Shopping Cart Sync', 'analyst'),
('REQUIREMENT', 1, 'REQ-001', 'STATUS_CHANGED', 'Transitioned REQ-001 from IMPLEMENTED to VERIFIED', 'analyst'),
('REQUIREMENT', 3, 'REQ-003', 'UPDATED',        'Updated REQ-003 to v2 (Extended reservation TTL to 15 minutes)', 'analyst'),
('TEST_CASE',   4, 'TC-004',  'UPDATED',        'Executed TC-004 with result FAIL', 'tester'),
('BUG',         1, 'BUG-001', 'CREATED',        'Reported CRITICAL bug BUG-001 linked to REQ-003 / TC-004', 'tester'),
('BUG',         2, 'BUG-002', 'CREATED',        'Reported HIGH bug BUG-002 linked to REQ-006 / TC-008', 'tester'),
('BUG',         5, 'BUG-005', 'STATUS_CHANGED', 'Updated BUG-005 status from OPEN to FIXED', 'tester'),
('BUG',         6, 'BUG-006', 'STATUS_CHANGED', 'Closed BUG-006 after regression verification on TC-001', 'tester');
