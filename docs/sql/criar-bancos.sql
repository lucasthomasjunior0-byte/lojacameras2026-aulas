-- Rode no pgAdmin (Query Tool) conectado ao banco postgres, como superusuário.

CREATE ROLE lojacameras_app LOGIN PASSWORD 'postdba';

CREATE DATABASE lojacameras2026_dev OWNER lojacameras_app;
CREATE DATABASE lojacameras2026_test OWNER lojacameras_app;
CREATE DATABASE lojacameras2026_diff OWNER lojacameras_app;
CREATE DATABASE lojacameras2026_reference OWNER lojacameras_app;
