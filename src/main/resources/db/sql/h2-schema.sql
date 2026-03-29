-- 사용자
create table users
(
    id                 bigint primary key      not null auto_increment,
    username           varchar(50)             not null unique,
    email              varchar(100)            not null unique,
    password           varchar(255)            not null,
    role               varchar(20)             not null,
    enabled            boolean                 not null default false,
    created_date       timestamp default now() not null
);

-- 이메일 인증번호
create table email_verifications
(
    id          bigint primary key      not null auto_increment,
    email       varchar(100)            not null,
    code        varchar(10)             not null,
    expires_at  timestamp               not null,
    verified    boolean                 not null default false,
    created_at  timestamp default now() not null
);

-- 콘텐츠
create table contents
(
    id                 bigint primary key      not null auto_increment,
    title              varchar(100)            not null,
    description        text,
    view_count         bigint                  not null default 0,
    created_date       timestamp default now() not null,
    created_by         varchar(50)             not null,
    last_modified_date timestamp,
    last_modified_by   varchar(50)
);
