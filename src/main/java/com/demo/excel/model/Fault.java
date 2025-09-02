package com.demo.excel.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Data
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Fault {

    Long neId;

    Long siteId;

    Long typeId;

    String additionalInfo;

    String clearedBy;

    Long clearInstant;

    Long initialInstant;

    Long triggerInstant;

    @JsonProperty("event_code")
    String eventCode;
    @JsonProperty("severity")
    String severity;
    @JsonProperty("location")
    String location;
    @JsonProperty("specific_problem")
    String specificProblem;
    @JsonProperty("initial_instant")
    String initTime;
    @JsonProperty("trigger_instant")
    String triggerTime;
    @JsonProperty("reporting_entity_id")
    String reportingEntityId;
    @JsonProperty("reporting_entity_name")
    String reportingEntityName;
    @JsonProperty("additional_info")
    String textAdditionInfo;
    @JsonProperty("event_category")
    String eventCategory;
    @JsonProperty("notification_type")
    String notificationType;
    @JsonProperty("managed_object_instance")
    String managedObjectInstance;
    @JsonProperty("is_changed")
    String isChanged;

    public void addInfo() {
        this.neId = 123L;
        this.siteId = 456L;
        this.typeId = 789L;
        this.initialInstant = Long.valueOf(initTime + "000");
        this.triggerInstant = Long.valueOf(triggerTime + "000");
        this.additionalInfo = createAdditionInfo();
        if ("CLEARED".equals(severity)) {
            this.clearedBy = "EMS";
            this.clearInstant = triggerInstant;
        }
    }

    private String createAdditionInfo() {
        if ("0".equals(isChanged)) {
            return "";
        }
        return textAdditionInfo;
    }

    public void validate() {
        log.info("Validate alarm start ...............");
//      validate in here


        log.info("Validate alarm end ...............");
    }
}
