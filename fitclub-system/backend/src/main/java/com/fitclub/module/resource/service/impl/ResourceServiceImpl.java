package com.fitclub.module.resource.service.impl;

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
import com.fitclub.module.resource.service.ResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 对应《系统实现及部署报告》代码 4-3：引用校验与数量校验 */
@Service
@RequiredArgsConstructor
public class ResourceServiceImpl implements ResourceService {
    private final VenueMapper venueMapper;
    private final FitnessItemMapper itemMapper;
    private final EquipmentMapper equipmentMapper;

    @Override public IPage<Venue> venues(long page, long size) { return venueMapper.selectPage(new Page<>(page, size), null); }
    @Override public Venue saveVenue(Venue v) {
        if (v.getCapacity() == null || v.getCapacity() <= 0) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "场地容量必须大于 0");
        }
        if (v.getVenueId() == null) venueMapper.insert(v); else venueMapper.updateById(v);
        return v;
    }
    @Override @Transactional(rollbackFor = Exception.class)
    public void deleteVenue(Long venueId) {
        if (itemMapper.countByVenueId(venueId) > 0 || equipmentMapper.countByVenueId(venueId) > 0) {
            throw new BusinessException(ErrorCode.RESOURCE_IN_USE);
        }
        venueMapper.deleteById(venueId);
    }

    @Override public IPage<FitnessItem> items(long page, long size) { return itemMapper.selectPage(new Page<>(page, size), null); }
    @Override public FitnessItem saveItem(FitnessItem item) {
        if (item.getCapacity() == null || item.getCapacity() <= 0 || item.getDurationMin() == null || item.getDurationMin() <= 0) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "项目容量与时长必须大于 0");
        }
        if (item.getItemId() == null) itemMapper.insert(item); else itemMapper.updateById(item);
        return item;
    }
    @Override public void deleteItem(Long itemId) { itemMapper.deleteById(itemId); }

    @Override public IPage<Equipment> equipments(long page, long size) { return equipmentMapper.selectPage(new Page<>(page, size), null); }
    @Override public Equipment saveEquipment(Equipment e) {
        if (e.getQuantity() == null || e.getQuantity() <= 0) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "器械数量必须大于 0");
        }
        if (e.getEquipmentId() == null) equipmentMapper.insert(e); else equipmentMapper.updateById(e);
        return e;
    }
    @Override public void deleteEquipment(Long equipmentId) { equipmentMapper.deleteById(equipmentId); }
}
