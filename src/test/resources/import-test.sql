-- Seed data for tests: one equipment and one student with id 1, which the
-- loan tests use as the "existing" side of each not-found case.
INSERT INTO equipment (code, name, stock) VALUES ('EQ-001', 'Portátil Lenovo ThinkPad', 5);
INSERT INTO student (name, email, program) VALUES ('Ana Gómez', 'ana.gomez@example.com', 'Ingeniería de Sistemas');
