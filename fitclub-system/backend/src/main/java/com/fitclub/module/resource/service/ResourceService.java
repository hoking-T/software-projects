package com.fitclub.module.resource.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fitclub.module.resource.entity.Equipment;
import com.fitclub.module.resource.entity.FitnessItem;
import com.fitclub.module.resource.entity.Venue;

public interface ResourceService {
    IPage<Venue> venues(long page, long size);
    Venue saveVenue(Venue venue);
    void deleteVenue(Long venueId);
    IPage<FitnessItem> items(long page, long size);
    FitnessItem saveItem(FitnessItem item);
    void deleteItem(Long itemId);
    IPage<Equipment> equipments(long page, long size);
    Equipment saveEquipment(Equipment equipment);
    void deleteEquipment(Long equipmentId);
}
