CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    email           VARCHAR(255)    NOT NULL UNIQUE,
    password_hash   VARCHAR(255)    NOT NULL,
    name            VARCHAR(255)    NOT NULL,
    phone           VARCHAR(20),
    role            VARCHAR(20)     NOT NULL,
    avatar_url      VARCHAR(500),
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE TABLE businesses (
    id                  BIGSERIAL PRIMARY KEY,
    owner_id            BIGINT          NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name                VARCHAR(255)    NOT NULL,
    type                VARCHAR(30)     NOT NULL,
    description         TEXT,
    address             VARCHAR(500),
    city                VARCHAR(100),
    latitude            DOUBLE PRECISION,
    longitude           DOUBLE PRECISION,
    phone               VARCHAR(20),
    operating_hours     JSONB,
    is_active           BOOLEAN         NOT NULL DEFAULT TRUE,
    image_url           VARCHAR(500),
    average_rating      DOUBLE PRECISION DEFAULT 0.0,
    total_reviews       INTEGER         DEFAULT 0,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_businesses_city    ON businesses(city);
CREATE INDEX idx_businesses_type    ON businesses(type);
CREATE INDEX idx_businesses_owner   ON businesses(owner_id);

CREATE TABLE counters (
    id                          BIGSERIAL PRIMARY KEY,
    business_id                 BIGINT          NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
    name                        VARCHAR(100)    NOT NULL,
    is_active                   BOOLEAN         NOT NULL DEFAULT TRUE,
    avg_service_time_minutes    INTEGER         DEFAULT 10,
    max_capacity                INTEGER         DEFAULT 50
);

CREATE INDEX idx_counters_business ON counters(business_id);

CREATE TABLE staff_assignments (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    business_id     BIGINT      NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
    counter_id      BIGINT      REFERENCES counters(id) ON DELETE SET NULL,
    role            VARCHAR(20) NOT NULL,
    assigned_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE(user_id, business_id)
);

CREATE TABLE queue_entries (
    id                      BIGSERIAL PRIMARY KEY,
    business_id             BIGINT      NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
    counter_id              BIGINT      NOT NULL REFERENCES counters(id) ON DELETE CASCADE,
    customer_id             BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_number            VARCHAR(20) NOT NULL,
    status                  VARCHAR(20) NOT NULL DEFAULT 'WAITING',
    joined_at               TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    called_at               TIMESTAMPTZ,
    served_at               TIMESTAMPTZ,
    position_when_joined    INTEGER,
    estimated_wait_minutes  INTEGER
);

CREATE INDEX idx_qe_business_status     ON queue_entries(business_id, status);
CREATE INDEX idx_qe_counter_status      ON queue_entries(counter_id, status);
CREATE INDEX idx_qe_customer            ON queue_entries(customer_id);
CREATE INDEX idx_qe_joined_at           ON queue_entries(joined_at);

CREATE TABLE reviews (
    id              BIGSERIAL PRIMARY KEY,
    customer_id     BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    business_id     BIGINT      NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
    queue_entry_id  BIGINT      NOT NULL REFERENCES queue_entries(id) ON DELETE CASCADE,
    rating          INTEGER     NOT NULL CHECK (rating >= 1 AND rating <= 5),
    comment         TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE(customer_id, queue_entry_id)
);

CREATE INDEX idx_reviews_business ON reviews(business_id);

CREATE TABLE daily_analytics (
    id              BIGSERIAL PRIMARY KEY,
    business_id     BIGINT  NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
    counter_id      BIGINT  REFERENCES counters(id) ON DELETE CASCADE,
    date            DATE    NOT NULL,
    total_joined    INTEGER DEFAULT 0,
    total_served    INTEGER DEFAULT 0,
    total_no_shows  INTEGER DEFAULT 0,
    avg_wait_seconds INTEGER DEFAULT 0,
    peak_hour       INTEGER DEFAULT 0,
    UNIQUE(business_id, counter_id, date)
);

CREATE INDEX idx_analytics_biz_date ON daily_analytics(business_id, date);
