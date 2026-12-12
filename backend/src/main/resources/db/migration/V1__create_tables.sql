CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    provider    VARCHAR(50)  NOT NULL,
    provider_id VARCHAR(255) NOT NULL,
    name        VARCHAR(255),
    email       VARCHAR(255),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_users_provider UNIQUE (provider, provider_id)
);

CREATE TABLE polls (
    id          BIGSERIAL PRIMARY KEY,
    creator_id  BIGINT       NOT NULL REFERENCES users (id),
    question    VARCHAR(500) NOT NULL,
    closes_at   TIMESTAMPTZ,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE options (
    id        BIGSERIAL PRIMARY KEY,
    poll_id   BIGINT       NOT NULL REFERENCES polls (id) ON DELETE CASCADE,
    text      VARCHAR(200) NOT NULL
);

CREATE TABLE votes (
    id          BIGSERIAL PRIMARY KEY,
    poll_id     BIGINT      NOT NULL REFERENCES polls (id) ON DELETE CASCADE,
    option_id   BIGINT      NOT NULL REFERENCES options (id) ON DELETE CASCADE,
    user_id     BIGINT      NOT NULL REFERENCES users (id),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_votes_poll_user UNIQUE (poll_id, user_id)
);