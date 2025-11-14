CREATE TABLE IF NOT EXISTS commands (
    id_cmd UUID primary key,
    cmd_type text,
    status text,
    timestamp text,
    details text
);