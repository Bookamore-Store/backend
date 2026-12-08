-- liquibase formatted sql

-- changeset Professional:010-pg-trgm dbms:postgresql
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- changeset Professional:010-fn-title-author dbms:postgresql splitStatements:false
CREATE OR REPLACE FUNCTION book_search_title_author(p_title text, p_author text)
RETURNS text
LANGUAGE sql
IMMUTABLE
PARALLEL SAFE
AS $$
    SELECT lower(p_title) || ' ' || lower(COALESCE(p_author, ''))
$$;

-- changeset Professional:010-fn-author-title dbms:postgresql splitStatements:false
CREATE OR REPLACE FUNCTION book_search_author_title(p_title text, p_author text)
RETURNS text
LANGUAGE sql
IMMUTABLE
PARALLEL SAFE
AS $$
    SELECT lower(COALESCE(p_author, '')) || ' ' || lower(p_title)
$$;

-- changeset Professional:010-search-indexes dbms:postgresql
CREATE INDEX books_search_title_author_trgm_idx
    ON books USING gin (book_search_title_author(title, author_name) gin_trgm_ops);

CREATE INDEX books_search_author_title_trgm_idx
    ON books USING gin (book_search_author_title(title, author_name) gin_trgm_ops);
