-- Create separate databases for each microservice
CREATE DATABASE tickets_db;
CREATE DATABASE classification_db;
CREATE DATABASE routing_db;
CREATE DATABASE query_db;

-- Grant permissions (if needed for different users in the future)
GRANT ALL PRIVILEGES ON DATABASE tickets_db TO sentinel;
GRANT ALL PRIVILEGES ON DATABASE classification_db TO sentinel;
GRANT ALL PRIVILEGES ON DATABASE routing_db TO sentinel;
GRANT ALL PRIVILEGES ON DATABASE query_db TO sentinel;

-- PostgreSQL 15+ REQUIRES explicit schema permissions for non-owners
\c tickets_db
GRANT ALL ON SCHEMA public TO sentinel;

\c classification_db
GRANT ALL ON SCHEMA public TO sentinel;

\c routing_db
GRANT ALL ON SCHEMA public TO sentinel;

\c query_db
GRANT ALL ON SCHEMA public TO sentinel;
