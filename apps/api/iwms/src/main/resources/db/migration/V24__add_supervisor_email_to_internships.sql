-- Migration to add supervisor_email, supervisor_name, and company_name columns to internships table
ALTER TABLE internships ADD COLUMN supervisor_email VARCHAR(255);
ALTER TABLE internships ADD COLUMN supervisor_name VARCHAR(255);
ALTER TABLE internships ADD COLUMN company_name VARCHAR(255);
