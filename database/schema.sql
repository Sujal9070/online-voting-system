-- Optional schema reference. Use after setup.sql, or let Hibernate generate tables.
USE online_voting;
CREATE TABLE IF NOT EXISTS user_accounts (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(254) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  role VARCHAR(12) NOT NULL,
  CONSTRAINT uk_user_email UNIQUE(email)
);
CREATE TABLE IF NOT EXISTS elections (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(150) NOT NULL,
  description VARCHAR(1000) NOT NULL,
  status VARCHAR(12) NOT NULL
);
CREATE TABLE IF NOT EXISTS candidates (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  election_id BIGINT NOT NULL,
  name VARCHAR(100) NOT NULL,
  group_name VARCHAR(100) NOT NULL,
  FOREIGN KEY (election_id) REFERENCES elections(id)
);
CREATE TABLE IF NOT EXISTS votes (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  election_id BIGINT NOT NULL,
  voter_id BIGINT NOT NULL,
  candidate_id BIGINT NOT NULL,
  CONSTRAINT uk_vote_once UNIQUE(election_id,voter_id),
  FOREIGN KEY (election_id) REFERENCES elections(id),
  FOREIGN KEY (voter_id) REFERENCES user_accounts(id),
  FOREIGN KEY (candidate_id) REFERENCES candidates(id)
);
