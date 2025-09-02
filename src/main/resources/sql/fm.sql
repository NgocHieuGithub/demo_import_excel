CREATE TABLE cms.fault
(

    `ne_id` UInt32,

    `site_id` Nullable(UInt32),

    `type_id` UInt32,

    `event_code` String,

    `severity` Nullable(String),

    `sequence` UInt32 DEFAULT 1,

    `interface` String,

    `specific_problem` Nullable(String),

    `isolated` Nullable(UInt8) DEFAULT NULL,

    `isolation_history` Nullable(String) DEFAULT NULL,

    `acked_by` Nullable(String) DEFAULT NULL,

    `ack_instant` Nullable(DateTime) DEFAULT NULL,

    `cleared_by` Nullable(String),

    `clear_instant` Nullable(DateTime),

    `initial_instant` DateTime DEFAULT now(),

    `trigger_instant` DateTime DEFAULT now(),

    `insert_instant` DateTime DEFAULT now(),

    `update_instant` DateTime DEFAULT now(),

    `reporting_entity_id` Nullable(String),

    `reporting_entity_name` Nullable(String),

    `additional_info` Nullable(String),

    `event_category` Nullable(String),

    `notification_type` Nullable(String),

    `managed_object_instance` Nullable(String)
)
ENGINE = ReplacingMergeTree(trigger_instant)
PARTITION BY toYYYYMM(initial_instant)
PRIMARY KEY (ne_id,
 initial_instant)
ORDER BY (ne_id,
 initial_instant,
 interface,
 event_code)
SETTINGS index_granularity = 8192;

CREATE TABLE cms.fault_queue
(
    `ne_id` UInt32,
    `site_id` UInt32,
    `type_id` UInt32,
    `event_code` String,
    `severity` String,
    `interface` String,
    `specific_problem` Nullable(String),
    `cleared_by` Nullable(String),
    `clear_instant` UInt64,
    `initial_instant` UInt64 ,
    `trigger_instant` UInt64 ,
    `reporting_entity_id` Nullable(String),
    `reporting_entity_name` Nullable(String),
    `additional_info` Nullable(String),
    `event_category` Nullable(String),
    `notification_type` Nullable(String),
    `managed_object_instance` Nullable(String)
)
ENGINE = Kafka
SETTINGS kafka_broker_list = 'kafka:9093', kafka_topic_list = 'fault',
 kafka_group_name = 'fault_consumer', kafka_format = 'AvroConfluent', format_avro_schema_registry_url = 'http://schema-registry:8081'

CREATE MATERIALIZED VIEW cms.fault_mv
TO cms.fault
AS
SELECT
    ne_id,
    site_id,
    type_id,
    event_code,
    severity,
    interface,
    specific_problem,
    cleared_by,
    toDateTime(nullIf(clear_instant, 0) / 1000) AS clear_instant,
    toDateTime(initial_instant / 1000) AS initial_instant,
    toDateTime(trigger_instant / 1000) AS trigger_instant,
    reporting_entity_id,
    reporting_entity_name,
    additional_info,
    event_category,
    notification_type,
    managed_object_instance
FROM cms.fault_queue