package com.fitclub.module.resource;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.resource.entity.Equipment;
import com.fitclub.module.resource.entity.FitnessItem;
import com.fitclub.module.resource.entity.Venue;
import com.fitclub.module.resource.mapper.EquipmentMapper;
import com.fitclub.module.resource.mapper.FitnessItemMapper;
import com.fitclub.module.resource.mapper.VenueMapper;
import com.fitclub.module.resource.service.impl.ResourceServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResourceServiceImplTest {
    @Mock VenueMapper venueMapper;
    @Mock FitnessItemMapper itemMapper;
    @Mock EquipmentMapper equipmentMapper;
    @InjectMocks ResourceServiceImpl service;

    @Test
    void saveVenueInsertAndUpdate() {
        Venue v = new Venue();
        v.setCapacity(20);
        service.saveVenue(v);
        verify(venueMapper).insert(v);
        v.setVenueId(1L);
        service.saveVenue(v);
        verify(venueMapper).updateById(v);
    }

    @Test
    void saveVenueInvalidCapacityRejected() {
        Venue v = new Venue();
        v.setCapacity(0);
        assertEquals(ErrorCode.VALIDATION_ERROR,
                assertThrows(BusinessException.class, () -> service.saveVenue(v)).getErrorCode());
        v.setCapacity(null);
        assertThrows(BusinessException.class, () -> service.saveVenue(v));
    }

    @Test
    void deleteVenueWithItemsRejected() {
        when(itemMapper.countByVenueId(1L)).thenReturn(1);
        assertEquals(ErrorCode.RESOURCE_IN_USE,
                assertThrows(BusinessException.class, () -> service.deleteVenue(1L)).getErrorCode());
        verify(venueMapper, never()).deleteById(anyLong());
    }

    @Test
    void deleteVenueWithEquipmentRejected() {
        when(itemMapper.countByVenueId(1L)).thenReturn(0);
        when(equipmentMapper.countByVenueId(1L)).thenReturn(2);
        assertEquals(ErrorCode.RESOURCE_IN_USE,
                assertThrows(BusinessException.class, () -> service.deleteVenue(1L)).getErrorCode());
    }

    @Test
    void deleteVenueSuccess() {
        when(itemMapper.countByVenueId(1L)).thenReturn(0);
        when(equipmentMapper.countByVenueId(1L)).thenReturn(0);
        service.deleteVenue(1L);
        verify(venueMapper).deleteById(1L);
    }

    @Test
    void saveItemInsertAndUpdate() {
        FitnessItem i = new FitnessItem();
        i.setCapacity(10); i.setDurationMin(45);
        service.saveItem(i);
        verify(itemMapper).insert(i);
        i.setItemId(2L);
        service.saveItem(i);
        verify(itemMapper).updateById(i);
    }

    @Test
    void saveItemInvalidCapacityOrDurationRejected() {
        FitnessItem i = new FitnessItem();
        i.setCapacity(0); i.setDurationMin(45);
        assertThrows(BusinessException.class, () -> service.saveItem(i));
        i.setCapacity(10); i.setDurationMin(null);
        assertThrows(BusinessException.class, () -> service.saveItem(i));
        i.setDurationMin(0);
        assertThrows(BusinessException.class, () -> service.saveItem(i));
    }

    @Test
    void deleteItemDelegates() {
        service.deleteItem(5L);
        verify(itemMapper).deleteById(5L);
    }

    @Test
    void saveEquipmentInsertAndUpdate() {
        Equipment e = new Equipment();
        e.setQuantity(3);
        service.saveEquipment(e);
        verify(equipmentMapper).insert(e);
        e.setEquipmentId(4L);
        service.saveEquipment(e);
        verify(equipmentMapper).updateById(e);
    }

    @Test
    void saveEquipmentInvalidQuantityRejected() {
        Equipment e = new Equipment();
        e.setQuantity(null);
        assertThrows(BusinessException.class, () -> service.saveEquipment(e));
        e.setQuantity(0);
        assertThrows(BusinessException.class, () -> service.saveEquipment(e));
    }

    @Test
    void deleteEquipmentDelegates() {
        service.deleteEquipment(7L);
        verify(equipmentMapper).deleteById(7L);
    }

    @Test
    void pageMethodsDelegate() {
        IPage<Venue> vp = new Page<>(1, 10);
        IPage<FitnessItem> ip = new Page<>(1, 10);
        IPage<Equipment> ep = new Page<>(1, 10);
        when(venueMapper.selectPage(any(), isNull())).thenReturn(vp);
        when(itemMapper.selectPage(any(), isNull())).thenReturn(ip);
        when(equipmentMapper.selectPage(any(), isNull())).thenReturn(ep);
        assertSame(vp, service.venues(1, 10));
        assertSame(ip, service.items(1, 10));
        assertSame(ep, service.equipments(1, 10));
    }
}
