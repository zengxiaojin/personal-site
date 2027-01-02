-- 正文的日文和英文翻译：每张内容表配一张翻译表，中文仍然放在原来的表里。
-- language 是 ja 或 en（程序里的 SiteLanguage）。
-- 没有翻译的项目是 NULL，页面上会显示中文。
-- ON DELETE CASCADE：删除中文内容时，它的翻译也一起删除。

-- 个人信息
CREATE TABLE profile_translations (
    profile_id INTEGER     NOT NULL REFERENCES profile (id) ON DELETE CASCADE,
    language   VARCHAR(10) NOT NULL,
    name       VARCHAR(50),
    intro      TEXT,
    about_md   TEXT,
    PRIMARY KEY (profile_id, language)
);

-- 文章
CREATE TABLE post_translations (
    post_id  BIGINT      NOT NULL REFERENCES posts (id) ON DELETE CASCADE,
    language VARCHAR(10) NOT NULL,
    title    VARCHAR(200),
    summary  VARCHAR(500),
    body_md  TEXT,
    PRIMARY KEY (post_id, language)
);

-- 近况
CREATE TABLE now_entry_translations (
    now_entry_id BIGINT      NOT NULL REFERENCES now_entries (id) ON DELETE CASCADE,
    language     VARCHAR(10) NOT NULL,
    body_md      TEXT,
    PRIMARY KEY (now_entry_id, language)
);

-- 作品
CREATE TABLE work_translations (
    work_id  BIGINT      NOT NULL REFERENCES works (id) ON DELETE CASCADE,
    language VARCHAR(10) NOT NULL,
    title    VARCHAR(200),
    summary  VARCHAR(300),
    body_md  TEXT,
    PRIMARY KEY (work_id, language)
);

-- 历程
CREATE TABLE journey_entry_translations (
    journey_entry_id BIGINT      NOT NULL REFERENCES journey_entries (id) ON DELETE CASCADE,
    language         VARCHAR(10) NOT NULL,
    title            VARCHAR(200),
    description      TEXT,
    PRIMARY KEY (journey_entry_id, language)
);

-- 喜欢的东西
CREATE TABLE like_item_translations (
    like_item_id BIGINT      NOT NULL REFERENCES like_items (id) ON DELETE CASCADE,
    language     VARCHAR(10) NOT NULL,
    category     VARCHAR(50),
    title        VARCHAR(200),
    note         VARCHAR(500),
    PRIMARY KEY (like_item_id, language)
);
