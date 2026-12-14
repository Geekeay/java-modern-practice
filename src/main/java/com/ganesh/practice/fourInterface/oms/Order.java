package com.ganesh.practice.fourInterface.oms;

import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@ToString
public class Order {
    private int id;
    private String pId;
    private double price;
    private String custId;

}
