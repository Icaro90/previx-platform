CREATE TABLE direct_service_requests (
    item_id BIGINT PRIMARY KEY REFERENCES service_order_items(id),
    customer_id BIGINT NOT NULL REFERENCES customers(id),
    actor VARCHAR(120) NOT NULL,
    request_id UUID NOT NULL,
    CONSTRAINT uq_direct_service_request UNIQUE (customer_id, actor, request_id)
);
