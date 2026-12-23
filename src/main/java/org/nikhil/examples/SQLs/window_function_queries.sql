select * from employees order by id asc;

select dept_id, max(salary) as max_salary
from employees
group by dept_id;

select e.*,
	max(salary) over(partition by dept_id) as max_salary
from employees e;

select e.*,
	min(salary) over(partition by dept_id) as max_salary
from employees e;

select e.*,
	avg(salary) over(partition by dept_id) as max_salary
from employees e;

select e.*,
	ROW_NUMBER() over() as rn
from employees e
order by id asc;

select e.*,
	ROW_NUMBER() over(partition by dept_id) as rn
from employees e;

-- fetch first 2 employees from each dept to join the company
select *
from (select e.*,
	ROW_NUMBER() over(partition by dept_id order by id asc) as rn
    from employees e) as rankings
where rn <= 2;

-- fetch top 2 employees in each dept having highest salary
select *
from (select e.*,
	RANK() over (partition by dept_id order by salary desc) as rnk
    from employees e) as rankings
where rn < 3;

select *
from (select e.*,
	DENSE_RANK() over (partition by dept_id order by salary desc) as dense_rnk
    from employees e) as rankings
where dense_rnk < 3;

-- RANK() skips value on duplications
-- DENSE_RANK() doesn't skips value on duplications
-- over() clause is mandatory with window functions it can be blank

-- fetch a query to display if the salary of an employee is higher, lower or equal to the previous employee
select e.*,
	LAG(salary) over (partition by dept_id order by id) as prev_emp_salary
from   employees e;

-- LAG(salary, 2, 0) checks previous 2 records and default to 0 if no records found
-- LEAD(salary, 2, 0) checks following/next 2 records and default to 0 if no records found
select e.*,
	LAG(salary, 2, 0) over (partition by dept_id order by id) as prev_emp_salary,
	LEAD(salary, 2, 0) over (partition by dept_id order by id) as next_emp_salary
from   employees e;

select e.*,
	LAG(salary, 1, 0) over (partition by dept_id order by id) as prev_emp_salary,
	CASE WHEN salary > LAG(salary, 1, 0) over (partition by dept_id order by id) then 'Higher than previous employee'
		 WHEN salary < LAG(salary, 1, 0) over (partition by dept_id order by id) then 'Lower than previous employee'
	 END salary_range
from   employees e;

select e.*,
	LEAD(salary, 1, 0) over (partition by dept_id order by id) as next_emp_salary,
	CASE WHEN salary > LEAD(salary, 1, 0) over (partition by dept_id order by id) then 'Higher than next employee'
		 WHEN salary < LEAD(salary, 1, 0) over (partition by dept_id order by id) then 'Lower than next employee'
	 END salary_range
from   employees e;

 -- first_value()
select e.*,
	first_value(salary) over (partition by dept_id order by salary desc) as most_expensive_emp
from   employees e;

select e.*,
	first_value(salary) over (partition by dept_id order by salary desc) as most_expensive_emp,
	last_value(salary) over (partition by dept_id order by salary desc
	                         range between 2 preceding and 2 following) as least_expensive_emp,
from   employees e;

select e.*,
	first_value(salary) over (partition by dept_id order by salary desc) as most_expensive_emp,
	last_value(salary) over (partition by dept_id order by salary desc
	                         range between unbounded preceding and unbounded following) as least_expensive_emp
from   employees e;

select e.*,
	first_value(salary) over (partition by dept_id order by salary desc) as most_expensive_emp,
	last_value(salary) over (partition by dept_id order by salary desc
	                         rows between unbounded preceding and unbounded following) as least_expensive_emp
from   employees e;

-- NTH_VALUE
-- Write a query to display the 2nd most expensive employee under each dept
select e.*,
	first_value(salary) over w as most_expensive_emp,
	last_value(salary) over w as least_expensive_emp,
	nth_value(salary, 2) over w as second_most_expensive_emp
from employees e
window w as (partition by dept_id order by salary desc
		 range between unbounded preceding and unbounded following);  -- frame clause
-- default is => range between unbouned preceding and current row

-- NTILE() function to group together few records in one bucket
select *,
   case when buckets = 1 then 'Expensive Employee'
   		when buckets = 2 then 'Mid Range Employee'
		when buckets = 3 then 'Low Range Employee' end emp_cat
from ( select e.*,
	ntile(3) over (order by salary desc) as buckets
	from employees e ) as emp_category


--emp_id   emp_name         position       salary   start_date     manager_id   dept_id
-- 1	 "Alice Smith"	    "Engineer"      8500	"2021-06-01"	2	         30
-- 2	 "Bob Johnson"	    "Manager"       11000	"2020-05-15"		         10
-- 3	 "Charlie Brown"    "Analyst"	    6000	"2022-03-01"	6	         20
-- 4	 "Max"	            "Mechanic"	    7500	"2021-07-01"	1	         30
-- 5	 "Mark"	            "Accountant"	7000	"2020-03-15"	6	         10
-- 6	 "Sam"	            "Sr Analyst"	8000	"2020-02-01"	2	         20
