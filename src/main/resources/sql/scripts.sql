create table users(username varchar(50) not null primary key,password varchar(500) not null,enabled boolean not null);
create table authorities (username varchar(50) not null,authority varchar(50) not null,constraint fk_authorities_users foreign key(username) references users(username));
create unique index ix_auth_username on authorities (username,authority);

INSERT INTO users VALUES ('user', '{noop}Appeal@12345', true);
INSERT INTO authorities VALUES ('user', 'read');

INSERT INTO users VALUES ('admin', '{bcrypt}$2a$12$xAJDmA6DCb9MaNMgmB81/.vK8FoMwP9AqeaconA8j4F95wx4pdBui', true);
INSERT INTO authorities VALUES ('admin', 'all');

create table customers(id serial primary key,email varchar(100) not null, pwd varchar(500) not null, role varchar(50) not null);

INSERT  INTO customers(email, pwd, role) VALUES  ('happy@example.com', '{noop}Appeal@12345', 'read');
INSERT  INTO customers(email, pwd, role) VALUES ('admin@example.com', '{bcrypt}$2a$12$xAJDmA6DCb9MaNMgmB81/.vK8FoMwP9AqeaconA8j4F95wx4pdBui', 'all');