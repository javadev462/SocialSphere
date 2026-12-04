CREATE TABLE user_follows (
    id UUID PRIMARY KEY,
    follower_id UUID NOT NULL,
    following_id UUID NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,

    CONSTRAINT fk_user_follow_follower
        FOREIGN KEY (follower_id) REFERENCES users(id),

    CONSTRAINT fk_user_follow_following
        FOREIGN KEY (following_id) REFERENCES users(id),

    CONSTRAINT uk_user_follow
        UNIQUE (follower_id, following_id),

    CONSTRAINT chk_user_follow_not_self
        CHECK (follower_id <> following_id)
);

CREATE INDEX idx_user_follows_follower
    ON user_follows(follower_id);

CREATE INDEX idx_user_follows_following
    ON user_follows(following_id);