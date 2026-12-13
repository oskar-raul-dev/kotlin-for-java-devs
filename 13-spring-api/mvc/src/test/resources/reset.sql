DELETE FROM journal_entry;
UPDATE account SET balance = 1000.00, version = 0 WHERE id = 'ACC-00001234-82';
UPDATE account SET balance = 250.00, version = 0 WHERE id = 'ACC-00005678-39';
UPDATE account SET balance = 500.00, version = 0 WHERE id = 'ACC-00009012-28';
