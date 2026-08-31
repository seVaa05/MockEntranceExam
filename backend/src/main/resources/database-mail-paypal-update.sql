ALTER TABLE payment
    MODIFY administrator_id bigint(20) unsigned DEFAULT NULL,
    ADD COLUMN currency varchar(3) DEFAULT NULL AFTER amount,
    ADD COLUMN payment_status varchar(30) NOT NULL DEFAULT 'COMPLETED' AFTER currency,
    ADD COLUMN payment_provider varchar(30) NOT NULL DEFAULT 'ADMINISTRATIVE' AFTER payment_status,
    ADD COLUMN paypal_order_id varchar(100) DEFAULT NULL AFTER payment_provider,
    ADD COLUMN paypal_capture_id varchar(100) DEFAULT NULL AFTER paypal_order_id,
    ADD COLUMN completed_at datetime DEFAULT NULL AFTER recorded_at,
    ADD UNIQUE KEY paypal_order_id (paypal_order_id),
    ADD UNIQUE KEY paypal_capture_id (paypal_capture_id);

CREATE TABLE mail (
    id bigint(20) unsigned NOT NULL AUTO_INCREMENT,
    sender varchar(100) NOT NULL,
    recipient varchar(100) NOT NULL,
    type varchar(50) NOT NULL,
    status varchar(30) NOT NULL,
    created_at datetime NOT NULL,
    sent_at datetime DEFAULT NULL,
    registration_id bigint(20) unsigned DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY registration_type (registration_id, type),
    KEY registration_id (registration_id),
    KEY status_created_at (status, created_at),
    CONSTRAINT mail_ibfk_1 FOREIGN KEY (registration_id) REFERENCES registration (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
