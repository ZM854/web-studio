BEGIN;
SET LOCAL search_path TO web_studio, pg_catalog;

INSERT INTO customers (name, contact)
VALUES ('Сеть сервисных центров', 'manager@service-centers.example')
RETURNING customer_id
\gset

INSERT INTO site_orders (customer_id, title)
VALUES (:customer_id, 'Сайт сети сервисных центров')
RETURNING order_id
\gset

INSERT INTO site_briefs (order_id, site_type, goal, audience, form_required, form_recipient)
VALUES (:order_id, 'corporate',
        'Помочь посетителю найти филиал, узнать его график и оставить заявку на обслуживание',
        'Клиенты сети сервисных центров', true, 'Администратор выбранного филиала');

INSERT INTO work_types (work_code, name, minutes_per_unit)
VALUES ('structure', 'Проектирование структуры сайта', 120),
       ('branch_template', 'Подготовка шаблона страницы филиала', 180),
       ('branch_content', 'Наполнение страницы филиала', 45),
       ('request_form', 'Настройка формы заявки', 90);

INSERT INTO estimates (order_id, version_no)
VALUES (:order_id, 1)
RETURNING estimate_id
\gset

INSERT INTO estimate_items (estimate_id, position_no, work_code, quantity, minutes_per_unit)
SELECT :estimate_id, items.position_no, items.work_code, items.quantity, types.minutes_per_unit
FROM (VALUES (1, 'structure', 1),
             (2, 'branch_template', 1),
             (3, 'branch_content', 3),
             (4, 'request_form', 1)) AS items (position_no, work_code, quantity)
JOIN work_types AS types USING (work_code);

COMMIT;
