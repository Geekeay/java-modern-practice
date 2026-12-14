package com.ganesh.practice.fourInterface.oms;
import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;
import java.beans.ConstructorProperties;

@Getter
@Setter
@AllArgsConstructor
public class Customer {
    private String custId;
    private String custName;
    private String custCountryCode;

}
