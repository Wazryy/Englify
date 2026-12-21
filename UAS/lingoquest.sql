--
-- PostgreSQL database dump
--

\restrict cmS2NLrjHDYh4DQbfaUBFKzTHfdPwOBLnCxeyg7vOCGDMTsEUCJLw0lprphXZYu

-- Dumped from database version 18.6
-- Dumped by pg_dump version 18.6

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: grammar_tips; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.grammar_tips (
    id integer NOT NULL,
    title character varying(150) NOT NULL,
    content text NOT NULL,
    order_index integer DEFAULT 0 NOT NULL
);


ALTER TABLE public.grammar_tips OWNER TO postgres;

--
-- Name: grammar_tips_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.grammar_tips_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.grammar_tips_id_seq OWNER TO postgres;

--
-- Name: grammar_tips_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.grammar_tips_id_seq OWNED BY public.grammar_tips.id;


--
-- Name: lesson_objectives; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.lesson_objectives (
    id integer NOT NULL,
    lesson_id integer NOT NULL,
    objective text NOT NULL,
    order_index integer DEFAULT 0 NOT NULL
);


ALTER TABLE public.lesson_objectives OWNER TO postgres;

--
-- Name: lesson_objectives_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.lesson_objectives_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.lesson_objectives_id_seq OWNER TO postgres;

--
-- Name: lesson_objectives_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.lesson_objectives_id_seq OWNED BY public.lesson_objectives.id;


--
-- Name: lesson_sentences; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.lesson_sentences (
    id integer NOT NULL,
    lesson_id integer NOT NULL,
    sentence text NOT NULL,
    order_index integer DEFAULT 0 NOT NULL
);


ALTER TABLE public.lesson_sentences OWNER TO postgres;

--
-- Name: lesson_sentences_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.lesson_sentences_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.lesson_sentences_id_seq OWNER TO postgres;

--
-- Name: lesson_sentences_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.lesson_sentences_id_seq OWNED BY public.lesson_sentences.id;


--
-- Name: lesson_vocab; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.lesson_vocab (
    id integer NOT NULL,
    lesson_id integer NOT NULL,
    word character varying(150) NOT NULL,
    meaning character varying(150) NOT NULL
);


ALTER TABLE public.lesson_vocab OWNER TO postgres;

--
-- Name: lesson_vocab_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.lesson_vocab_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.lesson_vocab_id_seq OWNER TO postgres;

--
-- Name: lesson_vocab_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.lesson_vocab_id_seq OWNED BY public.lesson_vocab.id;


--
-- Name: lessons; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.lessons (
    id integer NOT NULL,
    unit_id integer NOT NULL,
    title character varying(150) NOT NULL,
    description text DEFAULT ''::text NOT NULL,
    xp_reward integer DEFAULT 25 NOT NULL,
    order_index integer DEFAULT 0 NOT NULL,
    CONSTRAINT lessons_xp_reward_check CHECK ((xp_reward >= 0))
);


ALTER TABLE public.lessons OWNER TO postgres;

--
-- Name: lessons_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.lessons_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.lessons_id_seq OWNER TO postgres;

--
-- Name: lessons_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.lessons_id_seq OWNED BY public.lessons.id;


--
-- Name: mistake_book; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.mistake_book (
    id integer NOT NULL,
    wrong_sentence text NOT NULL,
    correct_sentence text NOT NULL,
    order_index integer DEFAULT 0 NOT NULL
);


ALTER TABLE public.mistake_book OWNER TO postgres;

--
-- Name: mistake_book_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.mistake_book_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.mistake_book_id_seq OWNER TO postgres;

--
-- Name: mistake_book_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.mistake_book_id_seq OWNED BY public.mistake_book.id;


--
-- Name: questions; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.questions (
    id integer NOT NULL,
    lesson_id integer NOT NULL,
    question_text text NOT NULL,
    option_a text NOT NULL,
    option_b text NOT NULL,
    option_c text NOT NULL,
    option_d text NOT NULL,
    correct_option integer NOT NULL,
    order_index integer DEFAULT 0 NOT NULL,
    CONSTRAINT questions_correct_option_check CHECK (((correct_option >= 0) AND (correct_option <= 3)))
);


ALTER TABLE public.questions OWNER TO postgres;

--
-- Name: questions_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.questions_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.questions_id_seq OWNER TO postgres;

--
-- Name: questions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.questions_id_seq OWNED BY public.questions.id;


--
-- Name: speak_listen; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.speak_listen (
    id integer NOT NULL,
    phrase text NOT NULL,
    translation text NOT NULL,
    order_index integer DEFAULT 0 NOT NULL
);


ALTER TABLE public.speak_listen OWNER TO postgres;

--
-- Name: speak_listen_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.speak_listen_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.speak_listen_id_seq OWNER TO postgres;

--
-- Name: speak_listen_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.speak_listen_id_seq OWNED BY public.speak_listen.id;


--
-- Name: units; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.units (
    id integer NOT NULL,
    title character varying(150) NOT NULL,
    description text DEFAULT ''::text NOT NULL,
    level character varying(50) DEFAULT 'Pemula (A1)'::character varying NOT NULL,
    order_index integer DEFAULT 0 NOT NULL
);


ALTER TABLE public.units OWNER TO postgres;

--
-- Name: units_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.units_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.units_id_seq OWNER TO postgres;

--
-- Name: units_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.units_id_seq OWNED BY public.units.id;


--
-- Name: user_progress; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.user_progress (
    id integer NOT NULL,
    user_id integer NOT NULL,
    lesson_id integer NOT NULL,
    score integer NOT NULL,
    total integer NOT NULL,
    completed boolean DEFAULT true NOT NULL,
    completed_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT user_progress_score_check CHECK ((score >= 0)),
    CONSTRAINT user_progress_total_check CHECK ((total >= 0))
);


ALTER TABLE public.user_progress OWNER TO postgres;

--
-- Name: user_progress_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.user_progress_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.user_progress_id_seq OWNER TO postgres;

--
-- Name: user_progress_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.user_progress_id_seq OWNED BY public.user_progress.id;


--
-- Name: users; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.users (
    id integer NOT NULL,
    name character varying(100) NOT NULL,
    email character varying(150) NOT NULL,
    password_hash text NOT NULL,
    xp integer DEFAULT 0 NOT NULL,
    role character varying(20) DEFAULT 'user'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT users_role_check CHECK (((role)::text = ANY ((ARRAY['user'::character varying, 'admin'::character varying])::text[]))),
    CONSTRAINT users_xp_check CHECK ((xp >= 0))
);


ALTER TABLE public.users OWNER TO postgres;

--
-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.users_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.users_id_seq OWNER TO postgres;

--
-- Name: users_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.users_id_seq OWNED BY public.users.id;


--
-- Name: word_bank; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.word_bank (
    id integer NOT NULL,
    word character varying(100) NOT NULL,
    meaning character varying(150) NOT NULL,
    order_index integer DEFAULT 0 NOT NULL
);


ALTER TABLE public.word_bank OWNER TO postgres;

--
-- Name: word_bank_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.word_bank_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.word_bank_id_seq OWNER TO postgres;

--
-- Name: word_bank_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.word_bank_id_seq OWNED BY public.word_bank.id;


--
-- Name: grammar_tips id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.grammar_tips ALTER COLUMN id SET DEFAULT nextval('public.grammar_tips_id_seq'::regclass);


--
-- Name: lesson_objectives id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.lesson_objectives ALTER COLUMN id SET DEFAULT nextval('public.lesson_objectives_id_seq'::regclass);


--
-- Name: lesson_sentences id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.lesson_sentences ALTER COLUMN id SET DEFAULT nextval('public.lesson_sentences_id_seq'::regclass);


--
-- Name: lesson_vocab id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.lesson_vocab ALTER COLUMN id SET DEFAULT nextval('public.lesson_vocab_id_seq'::regclass);


--
-- Name: lessons id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.lessons ALTER COLUMN id SET DEFAULT nextval('public.lessons_id_seq'::regclass);


--
-- Name: mistake_book id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.mistake_book ALTER COLUMN id SET DEFAULT nextval('public.mistake_book_id_seq'::regclass);


--
-- Name: questions id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.questions ALTER COLUMN id SET DEFAULT nextval('public.questions_id_seq'::regclass);


--
-- Name: speak_listen id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.speak_listen ALTER COLUMN id SET DEFAULT nextval('public.speak_listen_id_seq'::regclass);


--
-- Name: units id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.units ALTER COLUMN id SET DEFAULT nextval('public.units_id_seq'::regclass);


--
-- Name: user_progress id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_progress ALTER COLUMN id SET DEFAULT nextval('public.user_progress_id_seq'::regclass);


--
-- Name: users id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users ALTER COLUMN id SET DEFAULT nextval('public.users_id_seq'::regclass);


--
-- Name: word_bank id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.word_bank ALTER COLUMN id SET DEFAULT nextval('public.word_bank_id_seq'::regclass);


--
-- Data for Name: grammar_tips; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.grammar_tips (id, title, content, order_index) FROM stdin;
1	Grammar Tips — To Be (am / is / are)	• Gunakan 'am' untuk subjek I.\n  → I am a student.\n• Gunakan 'is' untuk subjek tunggal (he/she/it/Budi).\n  → She is my teacher.  Budi is my friend.\n• Gunakan 'are' untuk subjek jamak (you/we/they) dan 'you'.\n  → They are friends.  You are smart.	0
2	Greetings Berdasarkan Waktu	• Good morning (sebelum 12.00 siang)\n• Good afternoon (12.00–18.00)\n• Good evening (setelah 18.00)	1
\.


--
-- Data for Name: lesson_objectives; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.lesson_objectives (id, lesson_id, objective, order_index) FROM stdin;
1	1	Mengenal sapaan dasar bahasa Inggris	0
2	1	Membedakan waktu penggunaan salam	1
3	1	Mempraktikkan dialog sapaan	2
4	2	Memperkenalkan diri dengan benar	0
5	2	Menyebut asal & umur	1
6	2	Bertanya tentang identitas orang lain	2
7	3	Menyebut nama makanan & minuman	0
8	3	Menggunakan kata kerja 'eat' dan 'drink'	1
9	3	Mendeskripsikan rasa makanan	2
10	4	Menyebut aktivitas harian	0
11	4	Menggunakan simple present tense	1
12	4	Menceritakan rutinitas pagi	2
13	5	Menyebut nama hobi	0
14	5	Menggunakan ungkapan 'I like...'	1
15	5	Bercerita tentang hobi masing-masing	2
16	6	Menyebut tempat umum saat berpergian	0
17	6	Bertanya arah & lokasi	1
18	6	Menggunakan ungkapan di bandara & hotel	2
\.


--
-- Data for Name: lesson_sentences; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.lesson_sentences (id, lesson_id, sentence, order_index) FROM stdin;
1	1	Good morning, how are you today?	0
2	1	I am fine, thank you.	1
3	2	My name is Budi. I am from Indonesia.	0
4	2	I am twelve years old.	1
5	3	I eat rice every morning.	0
6	3	She drinks a glass of milk.	1
7	4	I wake up at six o'clock.	0
8	4	We go to school by bus.	1
9	5	My hobby is reading books.	0
10	5	She likes singing very much.	1
11	6	Where is the airport?	0
12	6	I have a plane ticket.	1
\.


--
-- Data for Name: lesson_vocab; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.lesson_vocab (id, lesson_id, word, meaning) FROM stdin;
1	1	Good morning	Selamat pagi
2	1	Good afternoon	Selamat siang
3	1	Good evening	Selamat malam
4	1	How are you?	Apa kabarmu?
5	1	Nice to meet you	Senang bertemu
6	2	My name is	Nama saya
7	2	I am from	Saya dari
8	2	Years old	Berumur
9	2	Where are you from?	Dari mana asalmu?
10	2	Nice to meet you	Senang bertemu
11	3	Rice	Nasi
12	3	Bread	Roti
13	3	Water	Air
14	3	Milk	Susu
15	3	Spicy	Pedas
16	4	Wake up	Bangun tidur
17	4	Take a bath	Mandi
18	4	Go to school	Berangkat sekolah
19	4	Study	Belajar
20	4	Sleep	Tidur
21	5	Reading	Membaca
22	5	Singing	Bernyanyi
23	5	Drawing	Menggambar
24	5	Swimming	Berenang
25	5	Playing	Bermain
26	6	Ticket	Tiket
27	6	Airport	Bandara
28	6	Hotel	Hotel
29	6	Map	Peta
30	6	Luggage	Koper
\.


--
-- Data for Name: lessons; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.lessons (id, unit_id, title, description, xp_reward, order_index) FROM stdin;
1	1	Salam & Sapaan	Greetings, Perkenalan & Percakapan Dasar	25	0
2	1	Perkenalan Diri	Greetings, Perkenalan & Percakapan Dasar	25	1
3	1	Makanan & Minuman	Greetings, Perkenalan & Percakapan Dasar	25	2
4	1	Aktivitas Harian	Greetings, Perkenalan & Percakapan Dasar	25	3
5	1	Hobi & Waktu Luang	Greetings, Perkenalan & Percakapan Dasar	25	4
6	1	Liburan & Perjalanan	Greetings, Perkenalan & Percakapan Dasar	25	5
\.


--
-- Data for Name: mistake_book; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.mistake_book (id, wrong_sentence, correct_sentence, order_index) FROM stdin;
1	I is happy	I am happy	0
2	She drink water	She drinks water	1
3	What your name?	What is your name?	2
4	My name Budi	My name is Budi	3
5	They is friends	They are friends	4
\.


--
-- Data for Name: questions; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.questions (id, lesson_id, question_text, option_a, option_b, option_c, option_d, correct_option, order_index) FROM stdin;
1	1	Apa arti 'Good morning'?	Selamat pagi	Selamat siang	Selamat malam	Selamat tinggal	0	0
2	1	Apa bahasa Inggris dari 'Selamat malam'?	Good morning	Good afternoon	Good evening	Good night	2	1
3	1	Kalimat 'How are you?' berarti...	Siapa namamu?	Apa kabarmu?	Di mana rumahmu?	Kapan kamu datang?	1	2
4	1	Ungkapan saat bertemu pertama kali...	Goodbye	See you later	Nice to meet you	Good night	2	3
5	1	Apa arti 'Good afternoon'?	Selamat pagi	Selamat siang	Selamat sore	Selamat malam	1	4
6	2	Bahasa Inggris 'Nama saya Budi' adalah...	My name Budi	My name is Budi	I am name Budi	Name is me Budi	1	0
7	2	Lengkapi: I ___ from Indonesia.	is	am	are	be	1	1
8	2	Apa arti 'Where are you from?'	Berapa umurmu?	Dari mana asalmu?	Siapa namamu?	Apa kabarmu?	1	2
9	2	Bahasa Inggris 'Saya berumur 12 tahun'...	I am 12 years	I have 12 years	I am 12 years old	I 12 years old	2	3
10	2	Kalimat untuk bertanya nama seseorang...	How old are you?	What is your name?	Where do you live?	Who are you?	1	4
11	3	Bahasa Inggris dari 'Nasi' adalah...	Rice	Bread	Water	Milk	0	0
12	3	Apa arti 'Water'?	Roti	Air	Susu	Nasi	1	1
13	3	Lengkapi: I ___ a glass of milk.	eat	drink	sleep	read	1	2
14	3	Apa arti kata 'Spicy'?	Manis	Asin	Pedas	Asam	2	3
15	3	Bahasa Inggris 'Roti' adalah...	Rice	Bread	Butter	Cheese	1	4
16	4	Bahasa Inggris 'Bangun tidur' adalah...	Wake up	Wake down	Get up	Sit up	0	0
17	4	Apa arti 'Take a bath'?	Makan	Mandi	Tidur	Belajar	1	1
18	4	Lengkapi: She ___ to school by bus.	go	goes	going	went	1	2
19	4	Bahasa Inggris 'Tidur' adalah...	Sleep	Eat	Study	Play	0	3
20	4	Apa arti 'I study every night'?	Saya tidur setiap malam	Saya belajar setiap malam	Saya makan setiap malam	Saya bermain setiap malam	1	4
21	5	Bahasa Inggris 'Membaca' adalah...	Singing	Reading	Drawing	Swimming	1	0
22	5	Apa arti 'Swimming'?	Berenang	Berlari	Melompat	Memanjat	0	1
23	5	Lengkapi: I like ___ books.	read	reading	reads	to read	1	2
24	5	Bahasa Inggris 'Menggambar'...	Drawing	Reading	Singing	Dancing	0	3
25	5	Apa arti 'My hobby is singing'?	Hobi saya bernyanyi	Hobi saya menari	Hobi saya bermain	Hobi saya melukis	0	4
26	6	Bahasa Inggris 'Tiket' adalah...	Ticket	Map	Hotel	Luggage	0	0
27	6	Apa arti 'Airport'?	Stasiun	Bandara	Pelabuhan	Terminal	1	1
28	6	Bahasa Inggris 'Koper' adalah...	Bag	Backpack	Luggage	Box	2	2
29	6	Kalimat untuk bertanya arah...	Where is the hotel?	What is your name?	How are you?	How old are you?	0	3
30	6	Apa arti 'Where is the airport?'	Di mana bandara?	Di mana hotel?	Di mana terminal?	Di mana stasiun?	0	4
\.


--
-- Data for Name: speak_listen; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.speak_listen (id, phrase, translation, order_index) FROM stdin;
1	Good morning, how are you today?	Selamat pagi, apa kabarmu hari ini?	0
2	My name is Budi, nice to meet you.	Nama saya Budi, senang bertemu.	1
3	I would like a glass of water.	Saya ingin segelas air.	2
4	Where is the airport, please?	Di mana bandara, tolong?	3
\.


--
-- Data for Name: units; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.units (id, title, description, level, order_index) FROM stdin;
1	Greetings, Perkenalan & Percakapan Dasar	Unit ini berisi 6 pelajaran dasar yang akan membawa kamu lancar berbicara sehari-hari.	Pemula (A1)	0
\.


--
-- Data for Name: user_progress; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.user_progress (id, user_id, lesson_id, score, total, completed, completed_at) FROM stdin;
1	2	1	4	5	t	2026-12-19 23:11:05.575448+07
\.


--
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.users (id, name, email, password_hash, xp, role, created_at, updated_at) FROM stdin;
1	Administrator	admin@lingoquest.com	65536:Z9U1tk5OwHVN3a8eRZotSw==:r7a6b3tyc6t+y51/unyIeD3nMCjGyj1UxV96T3FCv0o=	0	admin	2026-12-19 23:01:21.364639+07	2026-12-19 23:01:21.364639+07
2	Muhammad Fawwaz Abqory	sayafawwaz@gmail.com	65536:6W4hjgV8cx4mMwsvhYBLPg==:jVE3w6J0hv8B1RhCyIJJ+Ir19r9rLBHYJKyE2/7Wgq8=	25	user	2026-12-19 23:10:11.377855+07	2026-12-19 23:11:05.560539+07
\.


--
-- Data for Name: word_bank; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.word_bank (id, word, meaning, order_index) FROM stdin;
1	Greet	menyapa	0
2	Introduce	memperkenalkan	1
3	Delicious	lezat	2
4	Morning	pagi	3
5	Friend	teman	4
6	Drink	minum	5
7	Eat	makan	6
8	Rice	nasi	7
9	Hobby	hobi	8
10	Travel	bepergian	9
\.


--
-- Name: grammar_tips_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.grammar_tips_id_seq', 2, true);


--
-- Name: lesson_objectives_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.lesson_objectives_id_seq', 18, true);


--
-- Name: lesson_sentences_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.lesson_sentences_id_seq', 12, true);


--
-- Name: lesson_vocab_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.lesson_vocab_id_seq', 30, true);


--
-- Name: lessons_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.lessons_id_seq', 6, true);


--
-- Name: mistake_book_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.mistake_book_id_seq', 5, true);


--
-- Name: questions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.questions_id_seq', 30, true);


--
-- Name: speak_listen_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.speak_listen_id_seq', 4, true);


--
-- Name: units_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.units_id_seq', 1, true);


--
-- Name: user_progress_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.user_progress_id_seq', 1, true);


--
-- Name: users_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.users_id_seq', 2, true);


--
-- Name: word_bank_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.word_bank_id_seq', 10, true);


--
-- Name: grammar_tips grammar_tips_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.grammar_tips
    ADD CONSTRAINT grammar_tips_pkey PRIMARY KEY (id);


--
-- Name: lesson_objectives lesson_objectives_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.lesson_objectives
    ADD CONSTRAINT lesson_objectives_pkey PRIMARY KEY (id);


--
-- Name: lesson_sentences lesson_sentences_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.lesson_sentences
    ADD CONSTRAINT lesson_sentences_pkey PRIMARY KEY (id);


--
-- Name: lesson_vocab lesson_vocab_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.lesson_vocab
    ADD CONSTRAINT lesson_vocab_pkey PRIMARY KEY (id);


--
-- Name: lessons lessons_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT lessons_pkey PRIMARY KEY (id);


--
-- Name: mistake_book mistake_book_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.mistake_book
    ADD CONSTRAINT mistake_book_pkey PRIMARY KEY (id);


--
-- Name: questions questions_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.questions
    ADD CONSTRAINT questions_pkey PRIMARY KEY (id);


--
-- Name: speak_listen speak_listen_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.speak_listen
    ADD CONSTRAINT speak_listen_pkey PRIMARY KEY (id);


--
-- Name: units units_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.units
    ADD CONSTRAINT units_pkey PRIMARY KEY (id);


--
-- Name: user_progress user_progress_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_progress
    ADD CONSTRAINT user_progress_pkey PRIMARY KEY (id);


--
-- Name: user_progress user_progress_user_id_lesson_id_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_progress
    ADD CONSTRAINT user_progress_user_id_lesson_id_key UNIQUE (user_id, lesson_id);


--
-- Name: users users_email_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_email_key UNIQUE (email);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- Name: word_bank word_bank_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.word_bank
    ADD CONSTRAINT word_bank_pkey PRIMARY KEY (id);


--
-- Name: lesson_objectives lesson_objectives_lesson_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.lesson_objectives
    ADD CONSTRAINT lesson_objectives_lesson_id_fkey FOREIGN KEY (lesson_id) REFERENCES public.lessons(id) ON DELETE CASCADE;


--
-- Name: lesson_sentences lesson_sentences_lesson_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.lesson_sentences
    ADD CONSTRAINT lesson_sentences_lesson_id_fkey FOREIGN KEY (lesson_id) REFERENCES public.lessons(id) ON DELETE CASCADE;


--
-- Name: lesson_vocab lesson_vocab_lesson_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.lesson_vocab
    ADD CONSTRAINT lesson_vocab_lesson_id_fkey FOREIGN KEY (lesson_id) REFERENCES public.lessons(id) ON DELETE CASCADE;


--
-- Name: lessons lessons_unit_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT lessons_unit_id_fkey FOREIGN KEY (unit_id) REFERENCES public.units(id) ON DELETE CASCADE;


--
-- Name: questions questions_lesson_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.questions
    ADD CONSTRAINT questions_lesson_id_fkey FOREIGN KEY (lesson_id) REFERENCES public.lessons(id) ON DELETE CASCADE;


--
-- Name: user_progress user_progress_lesson_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_progress
    ADD CONSTRAINT user_progress_lesson_id_fkey FOREIGN KEY (lesson_id) REFERENCES public.lessons(id) ON DELETE CASCADE;


--
-- Name: user_progress user_progress_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_progress
    ADD CONSTRAINT user_progress_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--

\unrestrict cmS2NLrjHDYh4DQbfaUBFKzTHfdPwOBLnCxeyg7vOCGDMTsEUCJLw0lprphXZYu

