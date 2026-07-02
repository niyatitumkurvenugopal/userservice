create TABLE authorization
(
    id                            VARCHAR(255) NOT NULL,
    access_token_expires_at       datetime     NULL,
    access_token_issued_at        datetime     NULL,
    access_token_metadata         LONGTEXT     NULL,
    access_token_scopes           LONGTEXT     NULL,
    access_token_type             VARCHAR(255) NULL,
    access_token_value            LONGTEXT     NULL,
    attributes                    LONGTEXT     NULL,
    authorization_code_expires_at datetime     NULL,
    authorization_code_issued_at  datetime     NULL,
    authorization_code_metadata   VARCHAR(255) NULL,
    authorization_code_value      LONGTEXT     NULL,
    authorization_grant_type      VARCHAR(255) NULL,
    authorized_scopes             LONGTEXT     NULL,
    device_code_expires_at        datetime     NULL,
    device_code_issued_at         datetime     NULL,
    device_code_metadata          LONGTEXT     NULL,
    device_code_value             LONGTEXT     NULL,
    oidc_id_token_claims          LONGTEXT     NULL,
    oidc_id_token_expires_at      datetime     NULL,
    oidc_id_token_issued_at       datetime     NULL,
    oidc_id_token_metadata        LONGTEXT     NULL,
    oidc_id_token_value           LONGTEXT     NULL,
    principal_name                VARCHAR(255) NULL,
    refresh_token_expires_at      datetime     NULL,
    refresh_token_issued_at       datetime     NULL,
    refresh_token_metadata        LONGTEXT     NULL,
    refresh_token_value           LONGTEXT     NULL,
    registered_client_id          VARCHAR(255) NULL,
    state                         LONGTEXT     NULL,
    user_code_expires_at          datetime     NULL,
    user_code_issued_at           datetime     NULL,
    user_code_metadata            LONGTEXT     NULL,
    user_code_value               LONGTEXT     NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

create TABLE authorizationConsent
(
    principal_name       VARCHAR(255)  NOT NULL,
    registered_client_id VARCHAR(255)  NOT NULL,
    authorities          VARCHAR(1000) NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (principal_name, registered_client_id)
);

create TABLE client
(
    id                            VARCHAR(255)  NOT NULL,
    authorization_grant_types     VARCHAR(1000) NULL,
    client_authentication_methods VARCHAR(1000) NULL,
    client_id                     VARCHAR(255)  NULL,
    client_id_issued_at           datetime      NULL,
    client_name                   VARCHAR(255)  NULL,
    client_secret                 VARCHAR(255)  NULL,
    client_secret_expires_at      datetime      NULL,
    client_settings               VARCHAR(2000) NULL,
    post_logout_redirect_uris     VARCHAR(1000) NULL,
    redirect_uris                 VARCHAR(1000) NULL,
    scopes                        VARCHAR(1000) NULL,
    token_settings                VARCHAR(2000) NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

create TABLE `role`
(
    id      BIGINT AUTO_INCREMENT NOT NULL,
    `role`  VARCHAR(255)          NULL,
    deleted BIT(1)                NULL,
    name    VARCHAR(255)          NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

create TABLE token
(
    id          BIGINT AUTO_INCREMENT NOT NULL,
    expiring_at datetime              NULL,
    value       VARCHAR(255)          NULL,
    user_id     BIGINT                NULL,
    deleted     BIT(1)                NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

create TABLE user
(
    id             BIGINT AUTO_INCREMENT NOT NULL,
    email          VARCHAR(255)          NULL,
    email_verified BIT(1)                NULL,
    hash_password  VARCHAR(255)          NULL,
    name           VARCHAR(255)          NULL,
    deleted        BIT(1)                NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (id)
);

create TABLE user_role
(
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    CONSTRAINT `PRIMARY` PRIMARY KEY (user_id, role_id)
);

alter table user_role
    add CONSTRAINT FK859n2jvi8ivhui0rl0esws6o FOREIGN KEY (user_id) REFERENCES user (id) ON delete NO ACTION;

alter table user_role
    add CONSTRAINT FKa68196081fvovjhkek5m97n3y FOREIGN KEY (role_id) REFERENCES `role` (id) ON delete NO ACTION;

create index FKa68196081fvovjhkek5m97n3y on user_role (role_id);

alter table token
    add CONSTRAINT FKe32ek7ixanakfqsdaokm4q9y2 FOREIGN KEY (user_id) REFERENCES user (id) ON delete NO ACTION;

create index FKe32ek7ixanakfqsdaokm4q9y2 on token (user_id);