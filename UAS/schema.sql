-- ============================================================
-- LingoQuest - Skema Database PostgreSQL & Seed Data
-- ============================================================

-- 1. Tabel Users
CREATE TABLE IF NOT EXISTS users (
    id            SERIAL PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password_hash TEXT         NOT NULL,
    xp            INT          NOT NULL DEFAULT 0 CHECK (xp >= 0),
    role          VARCHAR(20)  NOT NULL DEFAULT 'user' CHECK (role IN ('user', 'admin')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- 2. Tabel Units
CREATE TABLE IF NOT EXISTS units (
    id          SERIAL PRIMARY KEY,
    title       VARCHAR(150) NOT NULL,
    description TEXT         NOT NULL DEFAULT '',
    level       VARCHAR(50)  NOT NULL DEFAULT 'Pemula (A1)',
    order_index INT          NOT NULL DEFAULT 0
);

-- 3. Tabel Lessons
CREATE TABLE IF NOT EXISTS lessons (
    id          SERIAL PRIMARY KEY,
    unit_id     INT          NOT NULL REFERENCES units(id) ON DELETE CASCADE,
    title       VARCHAR(150) NOT NULL,
    description TEXT         NOT NULL DEFAULT '',
    xp_reward   INT          NOT NULL DEFAULT 25 CHECK (xp_reward >= 0),
    order_index INT          NOT NULL DEFAULT 0
);

-- 4. Tabel Lesson Vocab
CREATE TABLE IF NOT EXISTS lesson_vocab (
    id        SERIAL PRIMARY KEY,
    lesson_id INT          NOT NULL REFERENCES lessons(id) ON DELETE CASCADE,
    word      VARCHAR(150) NOT NULL,
    meaning   VARCHAR(150) NOT NULL
);

-- 5. Tabel Lesson Objectives
CREATE TABLE IF NOT EXISTS lesson_objectives (
    id          SERIAL PRIMARY KEY,
    lesson_id   INT  NOT NULL REFERENCES lessons(id) ON DELETE CASCADE,
    objective   TEXT NOT NULL,
    order_index INT  NOT NULL DEFAULT 0
);

-- 6. Tabel Lesson Sentences
CREATE TABLE IF NOT EXISTS lesson_sentences (
    id          SERIAL PRIMARY KEY,
    lesson_id   INT  NOT NULL REFERENCES lessons(id) ON DELETE CASCADE,
    sentence    TEXT NOT NULL,
    order_index INT  NOT NULL DEFAULT 0
);

-- 7. Tabel Questions
CREATE TABLE IF NOT EXISTS questions (
    id             SERIAL PRIMARY KEY,
    lesson_id      INT  NOT NULL REFERENCES lessons(id) ON DELETE CASCADE,
    question_text  TEXT NOT NULL,
    option_a       TEXT NOT NULL,
    option_b       TEXT NOT NULL,
    option_c       TEXT NOT NULL,
    option_d       TEXT NOT NULL,
    correct_option INT  NOT NULL CHECK (correct_option BETWEEN 0 AND 3),
    order_index    INT  NOT NULL DEFAULT 0
);

-- 8. Tabel User Progress
CREATE TABLE IF NOT EXISTS user_progress (
    id           SERIAL PRIMARY KEY,
    user_id      INT         NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    lesson_id    INT         NOT NULL REFERENCES lessons(id) ON DELETE CASCADE,
    score        INT         NOT NULL CHECK (score >= 0),
    total        INT         NOT NULL CHECK (total >= 0),
    completed    BOOLEAN     NOT NULL DEFAULT TRUE,
    completed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, lesson_id)
);

-- 9. Tabel Study Tools
CREATE TABLE IF NOT EXISTS grammar_tips (
    id          SERIAL PRIMARY KEY,
    title       VARCHAR(150) NOT NULL,
    content     TEXT         NOT NULL,
    order_index INT          NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS mistake_book (
    id               SERIAL PRIMARY KEY,
    wrong_sentence   TEXT NOT NULL,
    correct_sentence TEXT NOT NULL,
    order_index      INT  NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS word_bank (
    id          SERIAL PRIMARY KEY,
    word        VARCHAR(100) NOT NULL,
    meaning     VARCHAR(150) NOT NULL,
    order_index INT          NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS speak_listen (
    id          SERIAL PRIMARY KEY,
    phrase      TEXT NOT NULL,
    translation TEXT NOT NULL,
    order_index INT  NOT NULL DEFAULT 0
);

-- ============================================================
-- SEED DATA
-- ============================================================

-- Akun Admin Default
-- Email   : admin@lingoquest.com
-- Password: Admin123!  (di-hash dengan PBKDF2WithHmacSHA256)
INSERT INTO users (name, email, password_hash, xp, role)
VALUES (
    'Administrator',
    'admin@lingoquest.com',
    '65536:Z9U1tk5OwHVN3a8eRZotSw==:r7a6b3tyc6t+y51/unyIeD3nMCjGyj1UxV96T3FCv0o=',
    0,
    'admin'
)
ON CONFLICT (email) DO NOTHING;

-- Seed Unit, Lessons, Vocab, Objectives, Sentences, Questions (hanya jika units masih kosong)
DO $$
DECLARE
    v_unit_id INT;
    v_l1 INT; v_l2 INT; v_l3 INT; v_l4 INT; v_l5 INT; v_l6 INT;
BEGIN
    IF NOT EXISTS (SELECT 1 FROM units) THEN
        INSERT INTO units (title, description, level, order_index)
        VALUES (
            'Greetings, Perkenalan & Percakapan Dasar',
            'Unit ini berisi 6 pelajaran dasar yang akan membawa kamu lancar berbicara sehari-hari.',
            'Pemula (A1)',
            0
        )
        RETURNING id INTO v_unit_id;

        -- 6 Lessons
        INSERT INTO lessons (unit_id, title, description, xp_reward, order_index)
        VALUES (v_unit_id, 'Salam & Sapaan', 'Greetings, Perkenalan & Percakapan Dasar', 25, 0)
        RETURNING id INTO v_l1;

        INSERT INTO lessons (unit_id, title, description, xp_reward, order_index)
        VALUES (v_unit_id, 'Perkenalan Diri', 'Greetings, Perkenalan & Percakapan Dasar', 25, 1)
        RETURNING id INTO v_l2;

        INSERT INTO lessons (unit_id, title, description, xp_reward, order_index)
        VALUES (v_unit_id, 'Makanan & Minuman', 'Greetings, Perkenalan & Percakapan Dasar', 25, 2)
        RETURNING id INTO v_l3;

        INSERT INTO lessons (unit_id, title, description, xp_reward, order_index)
        VALUES (v_unit_id, 'Aktivitas Harian', 'Greetings, Perkenalan & Percakapan Dasar', 25, 3)
        RETURNING id INTO v_l4;

        INSERT INTO lessons (unit_id, title, description, xp_reward, order_index)
        VALUES (v_unit_id, 'Hobi & Waktu Luang', 'Greetings, Perkenalan & Percakapan Dasar', 25, 4)
        RETURNING id INTO v_l5;

        INSERT INTO lessons (unit_id, title, description, xp_reward, order_index)
        VALUES (v_unit_id, 'Liburan & Perjalanan', 'Greetings, Perkenalan & Percakapan Dasar', 25, 5)
        RETURNING id INTO v_l6;

        -- Lesson Vocab
        INSERT INTO lesson_vocab (lesson_id, word, meaning) VALUES
            (v_l1, 'Good morning', 'Selamat pagi'),
            (v_l1, 'Good afternoon', 'Selamat siang'),
            (v_l1, 'Good evening', 'Selamat malam'),
            (v_l1, 'How are you?', 'Apa kabarmu?'),
            (v_l1, 'Nice to meet you', 'Senang bertemu'),
            (v_l2, 'My name is', 'Nama saya'),
            (v_l2, 'I am from', 'Saya dari'),
            (v_l2, 'Years old', 'Berumur'),
            (v_l2, 'Where are you from?', 'Dari mana asalmu?'),
            (v_l2, 'Nice to meet you', 'Senang bertemu'),
            (v_l3, 'Rice', 'Nasi'),
            (v_l3, 'Bread', 'Roti'),
            (v_l3, 'Water', 'Air'),
            (v_l3, 'Milk', 'Susu'),
            (v_l3, 'Spicy', 'Pedas'),
            (v_l4, 'Wake up', 'Bangun tidur'),
            (v_l4, 'Take a bath', 'Mandi'),
            (v_l4, 'Go to school', 'Berangkat sekolah'),
            (v_l4, 'Study', 'Belajar'),
            (v_l4, 'Sleep', 'Tidur'),
            (v_l5, 'Reading', 'Membaca'),
            (v_l5, 'Singing', 'Bernyanyi'),
            (v_l5, 'Drawing', 'Menggambar'),
            (v_l5, 'Swimming', 'Berenang'),
            (v_l5, 'Playing', 'Bermain'),
            (v_l6, 'Ticket', 'Tiket'),
            (v_l6, 'Airport', 'Bandara'),
            (v_l6, 'Hotel', 'Hotel'),
            (v_l6, 'Map', 'Peta'),
            (v_l6, 'Luggage', 'Koper');

        -- Lesson Objectives
        INSERT INTO lesson_objectives (lesson_id, objective, order_index) VALUES
            (v_l1, 'Mengenal sapaan dasar bahasa Inggris', 0),
            (v_l1, 'Membedakan waktu penggunaan salam', 1),
            (v_l1, 'Mempraktikkan dialog sapaan', 2),
            (v_l2, 'Memperkenalkan diri dengan benar', 0),
            (v_l2, 'Menyebut asal & umur', 1),
            (v_l2, 'Bertanya tentang identitas orang lain', 2),
            (v_l3, 'Menyebut nama makanan & minuman', 0),
            (v_l3, 'Menggunakan kata kerja ''eat'' dan ''drink''', 1),
            (v_l3, 'Mendeskripsikan rasa makanan', 2),
            (v_l4, 'Menyebut aktivitas harian', 0),
            (v_l4, 'Menggunakan simple present tense', 1),
            (v_l4, 'Menceritakan rutinitas pagi', 2),
            (v_l5, 'Menyebut nama hobi', 0),
            (v_l5, 'Menggunakan ungkapan ''I like...''', 1),
            (v_l5, 'Bercerita tentang hobi masing-masing', 2),
            (v_l6, 'Menyebut tempat umum saat berpergian', 0),
            (v_l6, 'Bertanya arah & lokasi', 1),
            (v_l6, 'Menggunakan ungkapan di bandara & hotel', 2);

        -- Lesson Sentences
        INSERT INTO lesson_sentences (lesson_id, sentence, order_index) VALUES
            (v_l1, 'Good morning, how are you today?', 0),
            (v_l1, 'I am fine, thank you.', 1),
            (v_l2, 'My name is Budi. I am from Indonesia.', 0),
            (v_l2, 'I am twelve years old.', 1),
            (v_l3, 'I eat rice every morning.', 0),
            (v_l3, 'She drinks a glass of milk.', 1),
            (v_l4, 'I wake up at six o''clock.', 0),
            (v_l4, 'We go to school by bus.', 1),
            (v_l5, 'My hobby is reading books.', 0),
            (v_l5, 'She likes singing very much.', 1),
            (v_l6, 'Where is the airport?', 0),
            (v_l6, 'I have a plane ticket.', 1);

        -- Questions (correct_option: 0=A, 1=B, 2=C, 3=D)
        INSERT INTO questions (lesson_id, question_text, option_a, option_b, option_c, option_d, correct_option, order_index) VALUES
            -- Lesson 1: Salam & Sapaan
            (v_l1, 'Apa arti ''Good morning''?', 'Selamat pagi', 'Selamat siang', 'Selamat malam', 'Selamat tinggal', 0, 0),
            (v_l1, 'Apa bahasa Inggris dari ''Selamat malam''?', 'Good morning', 'Good afternoon', 'Good evening', 'Good night', 2, 1),
            (v_l1, 'Kalimat ''How are you?'' berarti...', 'Siapa namamu?', 'Apa kabarmu?', 'Di mana rumahmu?', 'Kapan kamu datang?', 1, 2),
            (v_l1, 'Ungkapan saat bertemu pertama kali...', 'Goodbye', 'See you later', 'Nice to meet you', 'Good night', 2, 3),
            (v_l1, 'Apa arti ''Good afternoon''?', 'Selamat pagi', 'Selamat siang', 'Selamat sore', 'Selamat malam', 1, 4),
            -- Lesson 2: Perkenalan Diri
            (v_l2, 'Bahasa Inggris ''Nama saya Budi'' adalah...', 'My name Budi', 'My name is Budi', 'I am name Budi', 'Name is me Budi', 1, 0),
            (v_l2, 'Lengkapi: I ___ from Indonesia.', 'is', 'am', 'are', 'be', 1, 1),
            (v_l2, 'Apa arti ''Where are you from?''', 'Berapa umurmu?', 'Dari mana asalmu?', 'Siapa namamu?', 'Apa kabarmu?', 1, 2),
            (v_l2, 'Bahasa Inggris ''Saya berumur 12 tahun''...', 'I am 12 years', 'I have 12 years', 'I am 12 years old', 'I 12 years old', 2, 3),
            (v_l2, 'Kalimat untuk bertanya nama seseorang...', 'How old are you?', 'What is your name?', 'Where do you live?', 'Who are you?', 1, 4),
            -- Lesson 3: Makanan & Minuman
            (v_l3, 'Bahasa Inggris dari ''Nasi'' adalah...', 'Rice', 'Bread', 'Water', 'Milk', 0, 0),
            (v_l3, 'Apa arti ''Water''?', 'Roti', 'Air', 'Susu', 'Nasi', 1, 1),
            (v_l3, 'Lengkapi: I ___ a glass of milk.', 'eat', 'drink', 'sleep', 'read', 1, 2),
            (v_l3, 'Apa arti kata ''Spicy''?', 'Manis', 'Asin', 'Pedas', 'Asam', 2, 3),
            (v_l3, 'Bahasa Inggris ''Roti'' adalah...', 'Rice', 'Bread', 'Butter', 'Cheese', 1, 4),
            -- Lesson 4: Aktivitas Harian
            (v_l4, 'Bahasa Inggris ''Bangun tidur'' adalah...', 'Wake up', 'Wake down', 'Get up', 'Sit up', 0, 0),
            (v_l4, 'Apa arti ''Take a bath''?', 'Makan', 'Mandi', 'Tidur', 'Belajar', 1, 1),
            (v_l4, 'Lengkapi: She ___ to school by bus.', 'go', 'goes', 'going', 'went', 1, 2),
            (v_l4, 'Bahasa Inggris ''Tidur'' adalah...', 'Sleep', 'Eat', 'Study', 'Play', 0, 3),
            (v_l4, 'Apa arti ''I study every night''?', 'Saya tidur setiap malam', 'Saya belajar setiap malam', 'Saya makan setiap malam', 'Saya bermain setiap malam', 1, 4),
            -- Lesson 5: Hobi & Waktu Luang
            (v_l5, 'Bahasa Inggris ''Membaca'' adalah...', 'Singing', 'Reading', 'Drawing', 'Swimming', 1, 0),
            (v_l5, 'Apa arti ''Swimming''?', 'Berenang', 'Berlari', 'Melompat', 'Memanjat', 0, 1),
            (v_l5, 'Lengkapi: I like ___ books.', 'read', 'reading', 'reads', 'to read', 1, 2),
            (v_l5, 'Bahasa Inggris ''Menggambar''...', 'Drawing', 'Reading', 'Singing', 'Dancing', 0, 3),
            (v_l5, 'Apa arti ''My hobby is singing''?', 'Hobi saya bernyanyi', 'Hobi saya menari', 'Hobi saya bermain', 'Hobi saya melukis', 0, 4),
            -- Lesson 6: Liburan & Perjalanan
            (v_l6, 'Bahasa Inggris ''Tiket'' adalah...', 'Ticket', 'Map', 'Hotel', 'Luggage', 0, 0),
            (v_l6, 'Apa arti ''Airport''?', 'Stasiun', 'Bandara', 'Pelabuhan', 'Terminal', 1, 1),
            (v_l6, 'Bahasa Inggris ''Koper'' adalah...', 'Bag', 'Backpack', 'Luggage', 'Box', 2, 2),
            (v_l6, 'Kalimat untuk bertanya arah...', 'Where is the hotel?', 'What is your name?', 'How are you?', 'How old are you?', 0, 3),
            (v_l6, 'Apa arti ''Where is the airport?''', 'Di mana bandara?', 'Di mana hotel?', 'Di mana terminal?', 'Di mana stasiun?', 0, 4);
    END IF;
END $$;

-- Seed Grammar Tips
INSERT INTO grammar_tips (title, content, order_index)
SELECT * FROM (VALUES
    (
        'Grammar Tips — To Be (am / is / are)',
        E'• Gunakan ''am'' untuk subjek I.\n  → I am a student.\n• Gunakan ''is'' untuk subjek tunggal (he/she/it/Budi).\n  → She is my teacher.  Budi is my friend.\n• Gunakan ''are'' untuk subjek jamak (you/we/they) dan ''you''.\n  → They are friends.  You are smart.',
        0
    ),
    (
        'Greetings Berdasarkan Waktu',
        E'• Good morning (sebelum 12.00 siang)\n• Good afternoon (12.00–18.00)\n• Good evening (setelah 18.00)',
        1
    )
) AS v(title, content, order_index)
WHERE NOT EXISTS (SELECT 1 FROM grammar_tips);

-- Seed Mistake Book
INSERT INTO mistake_book (wrong_sentence, correct_sentence, order_index)
SELECT * FROM (VALUES
    ('I is happy', 'I am happy', 0),
    ('She drink water', 'She drinks water', 1),
    ('What your name?', 'What is your name?', 2),
    ('My name Budi', 'My name is Budi', 3),
    ('They is friends', 'They are friends', 4)
) AS v(wrong_sentence, correct_sentence, order_index)
WHERE NOT EXISTS (SELECT 1 FROM mistake_book);

-- Seed Word Bank
INSERT INTO word_bank (word, meaning, order_index)
SELECT * FROM (VALUES
    ('Greet', 'menyapa', 0),
    ('Introduce', 'memperkenalkan', 1),
    ('Delicious', 'lezat', 2),
    ('Morning', 'pagi', 3),
    ('Friend', 'teman', 4),
    ('Drink', 'minum', 5),
    ('Eat', 'makan', 6),
    ('Rice', 'nasi', 7),
    ('Hobby', 'hobi', 8),
    ('Travel', 'bepergian', 9)
) AS v(word, meaning, order_index)
WHERE NOT EXISTS (SELECT 1 FROM word_bank);

-- Seed Speak & Listen
INSERT INTO speak_listen (phrase, translation, order_index)
SELECT * FROM (VALUES
    ('Good morning, how are you today?', 'Selamat pagi, apa kabarmu hari ini?', 0),
    ('My name is Budi, nice to meet you.', 'Nama saya Budi, senang bertemu.', 1),
    ('I would like a glass of water.', 'Saya ingin segelas air.', 2),
    ('Where is the airport, please?', 'Di mana bandara, tolong?', 3)
) AS v(phrase, translation, order_index)
WHERE NOT EXISTS (SELECT 1 FROM speak_listen);
