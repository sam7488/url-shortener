CREATE TABLE url_clicks (
    id BIGSERIAL PRIMARY KEY,

    url_id BIGINT NOT NULL,
    clicked_at TIMESTAMP NOT NULL,
    ip_address VARCHAR(45),

    user_id BIGINT,

    CONSTRAINT fk_url_clicks_url
        FOREIGN KEY (url_id)
            REFERENCES urls(id)
            ON DELETE CASCADE,

    CONSTRAINT fk_url_clicks_user
        FOREIGN KEY (user_id)
            REFERENCES users(id)
);