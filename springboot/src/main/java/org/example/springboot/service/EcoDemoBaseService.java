package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.EcoDemoBaseCreateDTO;
import org.example.springboot.dto.command.EcoDemoBaseUpdateDTO;
import org.example.springboot.dto.response.EcoDemoBaseResponseDTO;
import org.example.springboot.entity.EcoDemoBase;
import org.example.springboot.entity.HeritageItem;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.EcoDemoBaseMapper;
import org.example.springboot.mapper.HeritageItemMapper;
import org.example.springboot.service.convert.EcoDemoBaseConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 保护示范基地服务类
 * @author system
 */
@Slf4j
@Service
public class EcoDemoBaseService extends ServiceImpl<EcoDemoBaseMapper, EcoDemoBase> {

    @Resource
    private HeritageItemMapper heritageItemMapper;

    /**
     * 分页查询列表
     */
    public Page<EcoDemoBaseResponseDTO> getPage(Long current, Long size, String baseName, String province, Integer status) {
        log.info("分页查询保护示范基地列表，页码: {}, 大小: {}", current, size);

        Page<EcoDemoBase> page = new Page<>(current, size);
        LambdaQueryWrapper<EcoDemoBase> wrapper = new LambdaQueryWrapper<>();

        if (baseName != null && !baseName.trim().isEmpty()) {
            wrapper.like(EcoDemoBase::getBaseName, baseName.trim());
        }
        if (province != null && !province.trim().isEmpty()) {
            wrapper.like(EcoDemoBase::getProvince, province.trim());
        }
        if (status != null) {
            wrapper.eq(EcoDemoBase::getStatus, status);
        }
        wrapper.orderByDesc(EcoDemoBase::getCreateTime);

        Page<EcoDemoBase> entityPage = page(page, wrapper);
        List<EcoDemoBaseResponseDTO> dtoList = EcoDemoBaseConvert.toResponseDTOList(entityPage.getRecords());
        fillHeritageItemName(dtoList);

        Page<EcoDemoBaseResponseDTO> result = new Page<>();
        result.setCurrent(entityPage.getCurrent());
        result.setSize(entityPage.getSize());
        result.setTotal(entityPage.getTotal());
        result.setRecords(dtoList);
        return result;
    }

    /**
     * 获取所有启用的列表（前台使用）
     */
    public List<EcoDemoBaseResponseDTO> getEnabledList() {
        log.info("获取所有启用的保护示范基地列表");
        List<EcoDemoBase> list = list(new LambdaQueryWrapper<EcoDemoBase>()
                .eq(EcoDemoBase::getStatus, 1)
                .orderByAsc(EcoDemoBase::getId));
        List<EcoDemoBaseResponseDTO> dtoList = EcoDemoBaseConvert.toResponseDTOList(list);
        fillHeritageItemName(dtoList);
        return dtoList;
    }

    /**
     * 创建
     */
    @Transactional(rollbackFor = Exception.class)
    public void create(EcoDemoBaseCreateDTO dto) {
        log.info("创建保护示范基地，名称: {}", dto.getBaseName());
        EcoDemoBase entity = EcoDemoBaseConvert.toEntity(dto);
        save(entity);
        log.info("创建保护示范基地成功，ID: {}", entity.getId());
    }

    /**
     * 更新
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(EcoDemoBaseUpdateDTO dto) {
        log.info("更新保护示范基地，ID: {}", dto.getId());
        EcoDemoBase existing = getById(dto.getId());
        if (existing == null) {
            throw new BusinessException("保护示范基地不存在");
        }
        EcoDemoBase entity = EcoDemoBaseConvert.toEntity(dto);
        updateById(entity);
        log.info("更新保护示范基地成功");
    }

    /**
     * 删除
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        log.info("删除保护示范基地，ID: {}", id);
        EcoDemoBase entity = getById(id);
        if (entity == null) {
            throw new BusinessException("保护示范基地不存在");
        }
        removeById(id);
        log.info("删除保护示范基地成功");
    }

    /**
     * 更新状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        log.info("更新保护示范基地状态，ID: {}, 状态: {}", id, status);
        EcoDemoBase entity = getById(id);
        if (entity == null) {
            throw new BusinessException("保护示范基地不存在");
        }
        entity.setStatus(status);
        updateById(entity);
    }

    /**
     * 填充关联的非遗项目名称
     */
    private void fillHeritageItemName(List<EcoDemoBaseResponseDTO> dtoList) {
        if (dtoList == null || dtoList.isEmpty()) return;

        List<String> itemIds = dtoList.stream()
                .map(EcoDemoBaseResponseDTO::getHeritageItemId)
                .filter(id -> id != null && !id.isEmpty())
                .distinct()
                .collect(Collectors.toList());

        if (itemIds.isEmpty()) return;

        List<HeritageItem> items = heritageItemMapper.selectBatchIds(itemIds);
        Map<String, String> itemMap = items.stream()
                .collect(Collectors.toMap(HeritageItem::getId, HeritageItem::getTitle));

        dtoList.forEach(dto -> {
            if (dto.getHeritageItemId() != null) {
                dto.setHeritageItemName(itemMap.getOrDefault(dto.getHeritageItemId(), ""));
            }
        });
    }
}
