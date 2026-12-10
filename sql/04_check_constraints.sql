BEGIN;
SET LOCAL search_path TO web_studio, pg_catalog;

DO $$
DECLARE
    demo_estimate estimates%ROWTYPE;
    recorded_total numeric;
BEGIN
    SELECT estimate.* INTO STRICT demo_estimate
    FROM estimates AS estimate
    JOIN site_orders AS site_order USING (order_id)
    WHERE site_order.title = 'Сайт сети сервисных центров' AND estimate.version_no = 1;

    BEGIN
        INSERT INTO estimates (order_id, version_no) VALUES (-1, 1);
        RAISE EXCEPTION 'Отсутствующий заказ принят';
    EXCEPTION WHEN foreign_key_violation THEN
        RAISE NOTICE '23503: оценка для отсутствующего заказа отклонена';
    END;

    BEGIN
        INSERT INTO estimate_items (estimate_id, position_no, work_code, quantity, minutes_per_unit)
        VALUES (-1, 1, 'structure', 1, 120);
        RAISE EXCEPTION 'Позиция для отсутствующей оценки принята';
    EXCEPTION WHEN foreign_key_violation THEN
        RAISE NOTICE '23503: позиция для отсутствующей оценки отклонена';
    END;

    BEGIN
        INSERT INTO estimate_items (estimate_id, position_no, work_code, quantity, minutes_per_unit)
        VALUES (demo_estimate.estimate_id, 5, 'structure', 0, 120);
        RAISE EXCEPTION 'Нулевое количество принято';
    EXCEPTION WHEN check_violation THEN
        RAISE NOTICE '23514: нулевое количество отклонено';
    END;

    BEGIN
        INSERT INTO estimates (order_id, version_no)
        VALUES (demo_estimate.order_id, demo_estimate.version_no);
        RAISE EXCEPTION 'Повторный номер версии принят';
    EXCEPTION WHEN unique_violation THEN
        RAISE NOTICE '23505: повторная версия оценки отклонена';
    END;

    UPDATE work_types SET minutes_per_unit = 60 WHERE work_code = 'branch_content';
    SELECT sum(quantity::bigint * minutes_per_unit) INTO recorded_total
    FROM estimate_items
    WHERE estimate_id = demo_estimate.estimate_id;
    IF recorded_total IS DISTINCT FROM 525 THEN
        RAISE EXCEPTION 'В сохранённой оценке ожидалось 525 минут, получено %', recorded_total;
    END IF;
    RAISE NOTICE 'После изменения каталога сохранённая оценка составляет % минут', recorded_total;
END;
$$;

ROLLBACK;
