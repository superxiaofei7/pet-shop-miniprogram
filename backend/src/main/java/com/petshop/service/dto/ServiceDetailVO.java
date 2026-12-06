package com.petshop.service.dto;

import com.petshop.service.entity.ServiceItem;
import com.petshop.service.entity.Staff;
import com.petshop.service.entity.Store;
import lombok.Data;

import java.util.List;

@Data
public class ServiceDetailVO {

    private ServiceItem service;
    private Store store;
    private List<Staff> staff;
    private List<String> timeSlots;
}
