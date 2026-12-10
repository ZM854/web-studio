SELECT item.position_no,
       work.name,
       item.quantity,
       item.minutes_per_unit,
       item.quantity::bigint * item.minutes_per_unit AS line_minutes,
       sum(item.quantity::bigint * item.minutes_per_unit) OVER () AS total_minutes
FROM web_studio.estimates AS estimate
JOIN web_studio.estimate_items AS item USING (estimate_id)
JOIN web_studio.work_types AS work USING (work_code)
WHERE estimate.order_id = :order_id AND estimate.version_no = :version_no
ORDER BY item.position_no;
