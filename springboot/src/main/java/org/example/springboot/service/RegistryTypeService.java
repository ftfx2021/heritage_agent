package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.RegistryTypeCreateDTO;
import org.example.springboot.dto.command.RegistryTypeUpdateDTO;
import org.example.springboot.dto.response.RegistryTypeResponseDTO;
import org.example.springboot.entity.RegistryType;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.RegistryTypeMapper;
import org.example.springboot.service.convert.RegistryTypeConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 名册目录类型服务类
 * @author system
 */
@Slf4j
@Service
public class RegistryTypeService extends ServiceImpl<RegistryTypeMapper, RegistryType> {

    /**
     * 获取所有类型列表
     */
    public List<RegistryTypeResponseDTO> getAllTypes() {
        log.info("获取所有名册目录类型列表");
        List<RegistryType> list = list(new LambdaQueryWrapper<RegistryType>()
                .orderByAsc(RegistryType::getSort)
                .orderByAsc(RegistryType::getId));
        return RegistryTypeConvert.toResponseDTOList(list);
    }

    /**
     * 获取所有启用的类型列表
     */
    public List<RegistryTypeResponseDTO> getEnabledTypes() {
        log.info("获取所有启用的名册目录类型列表");
        List<RegistryType> list = list(new LambdaQueryWrapper<RegistryType>()
                .eq(RegistryType::getStatus, 1)
                .orderByAsc(RegistryType::getSort)
                .orderByAsc(RegistryType::getId));
        return RegistryTypeConvert.toResponseDTOList(list);
    }

    /**
     * 创建类型
     */
    @Transactional(rollbackFor = Exception.class)
    public void create(RegistryTypeCreateDTO dto) {
        log.info("创建名册目录类型，名称: {}", dto.getName());
        validateNameUnique(dto.getName(), null);
        RegistryType entity = RegistryTypeConvert.toEntity(dto);
        save(entity);
        log.info("创建名册目录类型成功，ID: {}", entity.getId());
    }

    /**
     * 更新类型
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(RegistryTypeUpdateDTO dto) {
        log.info("更新名册目录类型，ID: {}", dto.getId());
        RegistryType existing = getById(dto.getId());
        if (existing == null) {
            throw new BusinessException("名册目录类型不存在");
        }
        validateNameUnique(dto.getName(), dto.getId());
        RegistryType entity = RegistryTypeConvert.toEntity(dto);
        updateById(entity);
        log.info("更新名册目录类型成功");
    }

    /**
     * 删除类型
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        log.info("删除名册目录类型，ID: {}", id);
        RegistryType entity = getById(id);
        if (entity == null) {
            throw new BusinessException("名册目录类型不存在");
        }
        removeById(id);
        log.info("删除名册目录类型成功");
    }

    /**
     * 更新状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        log.info("更新名册目录类型状态，ID: {}, 状态: {}", id, status);
        RegistryType entity = getById(id);
        if (entity == null) {
            throw new BusinessException("名册目录类型不存在");
        }
        entity.setStatus(status);
        updateById(entity);
    }

    private void validateNameUnique(String name, Long excludeId) {
        LambdaQueryWrapper<RegistryType> wrapper = new LambdaQueryWrapper<RegistryType>()
                .eq(RegistryType::getName, name);
        if (excludeId != null) {
            wrapper.ne(RegistryType::getId, excludeId);
        }
        if (count(wrapper) > 0) {
            throw new BusinessException("类型名称已存在");
        }
    }
}
