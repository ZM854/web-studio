BEGIN;

CREATE SCHEMA web_studio;
SET LOCAL search_path TO web_studio, pg_catalog;

CREATE TABLE customers (
    customer_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name text NOT NULL CHECK (btrim(name) <> ''),
    contact text CHECK (btrim(contact) <> '')
);

CREATE TABLE site_orders (
    order_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id bigint NOT NULL REFERENCES customers (customer_id),
    title text NOT NULL CHECK (btrim(title) <> '')
);

CREATE TABLE site_briefs (
    order_id bigint PRIMARY KEY REFERENCES site_orders (order_id),
    site_type text CHECK (site_type IN ('landing', 'corporate', 'store')),
    goal text,
    audience text,
    form_required boolean,
    form_recipient text
);

CREATE TABLE work_types (
    work_code text PRIMARY KEY CHECK (work_code <> '' AND work_code = btrim(work_code)),
    name text NOT NULL CHECK (btrim(name) <> ''),
    minutes_per_unit integer NOT NULL CHECK (minutes_per_unit > 0)
);

CREATE TABLE estimates (
    estimate_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id bigint NOT NULL REFERENCES site_orders (order_id),
    version_no integer NOT NULL CHECK (version_no > 0),
    CONSTRAINT estimates_order_version_key UNIQUE (order_id, version_no)
);

CREATE TABLE estimate_items (
    estimate_id bigint NOT NULL REFERENCES estimates (estimate_id),
    position_no integer NOT NULL CHECK (position_no > 0),
    work_code text NOT NULL REFERENCES work_types (work_code),
    quantity integer NOT NULL CONSTRAINT estimate_items_positive_quantity CHECK (quantity > 0),
    minutes_per_unit integer NOT NULL CHECK (minutes_per_unit > 0),
    PRIMARY KEY (estimate_id, position_no)
);

COMMIT;
