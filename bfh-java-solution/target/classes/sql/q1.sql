WITH filtered AS (
    SELECT p.emp_id, SUM(p.amount) AS total_salary
    FROM payments p
    WHERE EXTRACT(DAY FROM p.payment_time) <> 1
    GROUP BY p.emp_id
), ranked AS (
    SELECT
      d.department_name AS department_name,
      f.total_salary     AS salary,
      (e.first_name || ' ' || e.last_name) AS employee_name,
      DATE_PART('year', AGE(CURRENT_DATE, e.dob)) AS age,
      ROW_NUMBER() OVER (PARTITION BY e.department ORDER BY f.total_salary DESC, e.emp_id) AS rn
    FROM filtered f
    JOIN employee  e ON e.emp_id = f.emp_id
    JOIN department d ON d.department_id = e.department
)
SELECT department_name, salary, employee_name, age
FROM ranked
WHERE rn = 1
ORDER BY department_name;