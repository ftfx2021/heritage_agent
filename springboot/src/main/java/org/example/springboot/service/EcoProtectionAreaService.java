package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.EcoProtectionAreaCreateDTO;
import org.example.springboot.dto.command.EcoProtectionAreaUpdateDTO;
import org.example.springboot.dto.response.EcoProtectionAreaResponseDTO;
import org.example.springboot.entity.EcoProtectionArea;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.EcoProtectionAreaMapper;
import org.example.springboot.service.convert.EcoProtectionAreaConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 国家级文化生态保护区服务类
 * @author system
 */
@Slf4j
@Service
public class EcoProtectionAreaService extends ServiceImpl<EcoProtectionAreaMapper, EcoProtectionArea> {

    /**
     * 分页查询列表
     */
    public Page<EcoProtectionAreaResponseDTO> getPage(Long current, Long size, String name, String region, Integer status) {
        log.info("分页查询国家级文化生态保护区列表，页码: {}, 大小: {}", current, size);

        Page<EcoProtectionArea> page = new Page<>(current, size);
        LambdaQueryWrapper<EcoProtectionArea> wrapper = new LambdaQueryWrapper<>();

        if (name != null && !name.trim().isEmpty()) {
            wrapper.like(EcoProtectionArea::getName, name.trim());
        }
        if (region != null && !region.trim().isEmpty()) {
            wrapper.like(EcoProtectionArea::getRegion, region.trim());
        }
        if (status != null) {
            wrapper.eq(EcoProtectionArea::getStatus, status);
        }
        wrapper.orderByDesc(EcoProtectionArea::getCreateTime);

        Page<EcoProtectionArea> entityPage = page(page, wrapper);
        List<EcoProtectionAreaResponseDTO> dtoList = EcoProtectionAreaConvert.toResponseDTOList(entityPage.getRecords());

        Page<EcoProtectionAreaResponseDTO> result = new Page<>();
        result.setCurrent(entityPage.getCurrent());
        result.setSize(entityPage.getSize());
        result.setTotal(entityPage.getTotal());
        result.setRecords(dtoList);
        return result;
    }

    /**
     * 根据ID获取详情
     */
    public EcoProtectionAreaResponseDTO getDetailById(Long id) {
        log.info("获取国家级文化生态保护区详情，ID: {}", id);
        EcoProtectionArea entity = getById(id);
        if (entity == null) {
            throw new BusinessException("国家级文化生态保护区不存在");
        }
        return EcoProtectionAreaConvert.toResponseDTO(entity);
    }

    /**
     * 创建
     */
    @Transactional(rollbackFor = Exception.class)
    public void create(EcoProtectionAreaCreateDTO dto) {
        log.info("创建国家级文化生态保护区，名称: {}", dto.getName());
        validateNameUnique(dto.getName(), null);
        EcoProtectionArea entity = EcoProtectionAreaConvert.toEntity(dto);
        save(entity);
        log.info("创建国家级文化生态保护区成功，ID: {}", entity.getId());
    }

    /**
     * 更新
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(EcoProtectionAreaUpdateDTO dto) {
        log.info("更新国家级文化生态保护区，ID: {}", dto.getId());
        EcoProtectionArea existing = getById(dto.getId());
        if (existing == null) {
            throw new BusinessException("国家级文化生态保护区不存在");
        }
        validateNameUnique(dto.getName(), dto.getId());
        EcoProtectionArea entity = EcoProtectionAreaConvert.toEntity(dto);
        updateById(entity);
        log.info("更新国家级文化生态保护区成功");
    }

    /**
     * 删除
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        log.info("删除国家级文化生态保护区，ID: {}", id);
        EcoProtectionArea entity = getById(id);
        if (entity == null) {
            throw new BusinessException("国家级文化生态保护区不存在");
        }
        removeById(id);
        log.info("删除国家级文化生态保护区成功");
    }

    /**
     * 获取所有启用的列表（前台使用）
     */
    public List<EcoProtectionAreaResponseDTO> getEnabledList() {
        log.info("获取所有启用的国家级文化生态保护区列表");
        List<EcoProtectionArea> list = list(new LambdaQueryWrapper<EcoProtectionArea>()
                .eq(EcoProtectionArea::getStatus, 1)
                .orderByAsc(EcoProtectionArea::getId));
        return EcoProtectionAreaConvert.toResponseDTOList(list);
    }

    /**
     * 更新状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        log.info("更新国家级文化生态保护区状态，ID: {}, 状态: {}", id, status);
        EcoProtectionArea entity = getById(id);
        if (entity == null) {
            throw new BusinessException("国家级文化生态保护区不存在");
        }
        entity.setStatus(status);
        updateById(entity);
        log.info("更新状态成功");
    }

    /**
     * 校验名称唯一
     */
    private void validateNameUnique(String name, Long excludeId) {
        LambdaQueryWrapper<EcoProtectionArea> wrapper = new LambdaQueryWrapper<EcoProtectionArea>()
                .eq(EcoProtectionArea::getName, name);
        if (excludeId != null) {
            wrapper.ne(EcoProtectionArea::getId, excludeId);
        }
        if (count(wrapper) > 0) {
            throw new BusinessException("名称已存在");
        }
    }
}
