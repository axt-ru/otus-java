create sequence client_seq start with 1 increment by 1;
create sequence address_seq start with 1 increment by 1;
create sequence phone_seq start with 1 increment by 1;

create table client
(
    id   bigint not null primary key,
    name varchar(50)
);

create table address
(
    id        bigint not null primary key,
    street    varchar(50),
    client_id bigint references client (id)
);

create table phone
(
    id           bigint not null primary key,
    phone_number varchar(50),
    client_id    bigint references client (id)
);
