package com.ra.base_spring_boot.dto.req;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class BookingFilterDTO {
    private String method;
    @Pattern(regexp = "^\\d+$", message = "Start must be a valid number")
    private String start;
    @Pattern(regexp = "^\\d+$", message = "End must be a valid number")
    private String end;
}
