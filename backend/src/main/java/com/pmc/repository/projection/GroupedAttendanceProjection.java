package com.pmc.repository.projection;

public interface GroupedAttendanceProjection
        extends AttendanceProjection {

    Long getGroupId();

    String getGroupName();
}