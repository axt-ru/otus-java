create table client
(
    id   bigserial not null primary key,
    name varchar(50) not null
);

create table address
(
    id        bigserial not null primary key,
    client_id bigint not null references client (id),
    street    varchar(50)
);

create table phone
(
    id           bigserial not null primary key,
    client_id    bigint not null references client (id),
    phone_number varchar(50)
);
