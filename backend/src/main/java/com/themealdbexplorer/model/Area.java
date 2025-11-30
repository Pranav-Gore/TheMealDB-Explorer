package com.themealdbexplorer.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class Area {
    @JsonProperty("strArea")
    private String strArea;
}
