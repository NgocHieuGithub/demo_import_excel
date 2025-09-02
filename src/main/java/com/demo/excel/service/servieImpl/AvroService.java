package com.demo.excel.service.servieImpl;

import com.demo.excel.model.Fault;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.Schema;
import org.springframework.stereotype.Service;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@Service
@Slf4j
public class AvroService {
    private final Schema alarmSchema;

    public AvroService() {
        String alarmSchemaFile = "avro-schema/alarm.avsc";
        try {
            alarmSchema = loadSchema(alarmSchemaFile);
        } catch (IOException e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private Schema loadSchema(String alarmSchemaFile) throws IOException {
        ClassLoader classLoader = AvroService.class.getClassLoader();
        try (InputStream inputStream = classLoader.getResourceAsStream(alarmSchemaFile)) {
            if (inputStream == null) {
                throw new FileNotFoundException(alarmSchemaFile);
            }
            String schemaStr = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            return new Schema.Parser().parse(schemaStr);
        }
    }

    public GenericRecord convertAlarm(Fault fault) {
        return new GRecord(alarmSchema)
                .putParam("ne_id", fault.getNeId())
                .putParam("site_id", fault.getSiteId())
                .putParam("type_id", fault.getTypeId())
                .putParam("event_code", fault.getEventCode())
                .putParam("severity", fault.getSeverity())
                .putParam("interface", fault.getLocation())
                .putParam("specific_problem", fault.getSpecificProblem())
                .putParamIgnoreNull("cleared_by", fault.getClearedBy())
                .putParamIgnoreNull("clear_instant", fault.getClearInstant())
                .putParam("initial_instant", fault.getInitialInstant())
                .putParam("trigger_instant", fault.getTriggerInstant())
                .putParam("reporting_entity_id", fault.getReportingEntityId())
                .putParam("reporting_entity_name", fault.getReportingEntityName())
                .putParam("additional_info", fault.getAdditionalInfo())
                .putParam("event_category", fault.getEventCategory())
                .putParam("notification_type", fault.getNotificationType())
                .putParam("managed_object_instance", fault.getManagedObjectInstance());
    }


    public GenericRecord convertEvent(Fault fault) {
        return new GRecord(alarmSchema)
                .putParam("ne_id", fault.getNeId())
                .putParam("site_id", fault.getSiteId())
                .putParam("type_id", fault.getTypeId())
                .putParam("event_code", fault.getEventCode())
                .putParam("severity", fault.getSeverity())
                .putParam("interface", fault.getLocation())
                .putParam("specific_problem", fault.getSpecificProblem())
                .putParamIgnoreNull("cleared_by", fault.getClearedBy())
                .putParamIgnoreNull("clear_instant", fault.getClearInstant())
                .putParam("initial_instant", fault.getInitialInstant())
                .putParam("trigger_instant", fault.getTriggerInstant())
                .putParam("reporting_entity_id", fault.getReportingEntityId())
                .putParam("reporting_entity_name", fault.getReportingEntityName())
                .putParam("additional_info", fault.getAdditionalInfo())
                .putParam("event_category", fault.getEventCategory())
                .putParam("notification_type", fault.getNotificationType())
                .putParam("managed_object_instance", fault.getManagedObjectInstance());
    }

    private static class GRecord extends GenericData.Record {
        public GRecord(Schema schema) {
            super(schema);
        }

        public GRecord putParam(String key, Object value) {
            this.put(key, value);
            return this;
        }

        public GRecord putParamIgnoreNull(String key, Object value) {
            if (!Objects.equals(null, value))
                this.put(key, value);
            return this;
        }
    }
}
